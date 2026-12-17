// port-lint: tests tests/normal.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.toUsize
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal fun numDiffBits(
    s1: ByteArray,
    s2: ByteArray,
): Int {
    assertEquals(s1.size, s2.size)
    var total = 0
    for (idx in s1.indices) {
        total += ((s1[idx].toInt() xor s2[idx].toInt()) and 0xFF).countOneBits()
    }
    return total
}

class NormalTest {
    @Test
    fun testZero() {
        val empty = ByteArray(0)
        val result = getrandom(empty)
        assertTrue(result.isOk, "expected Ok for an empty buffer; got $result")
        assertNull(result.errorMessage)

        val uninitRes = getrandomUninit(empty)
        assertTrue(uninitRes.isOk, "expected Ok for an empty uninit buffer; got $uninitRes")
    }

    @Test
    fun testDiff() {
        val v1 = ByteArray(1000)
        val r1 = getrandom(v1)
        assertTrue(r1.isOk, "first getrandom failed: $r1")

        val v2 = ByteArray(1000)
        val r2 = getrandom(v2)
        assertTrue(r2.isOk, "second getrandom failed: $r2")

        val d = numDiffBits(v1, v2)
        assertTrue(d > 3500, "expected diffBits > 3500, got $d")
        assertTrue(d < 4500, "expected diffBits < 4500, got $d")
    }

    @Test
    fun testSmall() {
        for (size in 1..64) {
            var numBytes = 0
            var diffBits = 0
            while (numBytes < 256) {
                val s1 = ByteArray(size)
                val r1 = getrandom(s1)
                assertTrue(r1.isOk, "small getrandom s1 failed for size=$size: $r1")

                val s2 = ByteArray(size)
                val r2 = getrandom(s2)
                assertTrue(r2.isOk, "small getrandom s2 failed for size=$size: $r2")

                numBytes += size
                diffBits += numDiffBits(s1, s2)
            }
            assertTrue(diffBits > 3 * numBytes, "expected diffBits > ${3 * numBytes}, got $diffBits")
            assertTrue(diffBits < 5 * numBytes, "expected diffBits < ${5 * numBytes}, got $diffBits")
        }
    }

    @Test
    fun testHuge() {
        val huge1 = ByteArray(100_000)
        val r1 = getrandom(huge1)
        assertTrue(r1.isOk, "huge getrandom failed: $r1")
        assertTrue(huge1.any { it != 0.toByte() }, "huge buffer returned all zero bytes")

        val huge2 = ByteArray(100_000)
        val r2 = getrandomUninit(huge2)
        assertTrue(r2.isOk, "huge getrandomUninit failed: $r2")

        val d = numDiffBits(huge1, huge2)
        assertTrue(d > 350_000, "expected huge diffBits > 350000, got $d")
        assertTrue(d < 450_000, "expected huge diffBits < 450000, got $d")
    }

    // Multi-threaded stress test from upstream common suite runs in JvmMultithreadingTest on threaded JVM targets
    // because single-threaded JS and Wasm runtimes do not support OS thread spawning.
    @Test
    fun testHostBackendsAndHelpers() {
        val hostKind = getrandomSysHostKind()
        if (hostKind == 2) {
            val ge1 = ByteArray(600)
            val ge2 = ByteArray(600)
            assertTrue(Getentropy.getrandomInner(ge1).isOk)
            assertTrue(Getentropy.getrandomInner(ge2).isOk)
            assertFalse(ge1.contentEquals(ge2))
        }
        if (hostKind == 2 || hostKind == 3) {
            val cc1 = ByteArray(64)
            val cc2 = ByteArray(64)
            assertTrue(AppleOther.getrandomInner(cc1).isOk)
            assertTrue(AppleOther.getrandomInner(cc2).isOk)
            assertFalse(cc1.contentEquals(cc2))
        }
        if (hostKind in 2..10) {
            val uf1 = ByteArray(64)
            val uf2 = ByteArray(64)
            assertTrue(UseFile.getrandomInner(uf1).isOk)
            assertTrue(UseFile.getrandomInner(uf2).isOk)
            assertFalse(uf1.contentEquals(uf2))
        }

        var boolInitCalls = 0
        val lazyBool = LazyBool.new()
        assertTrue(
            lazyBool.unsyncInit {
                boolInitCalls += 1
                true
            },
        )
        assertTrue(
            lazyBool.unsyncInit {
                boolInitCalls += 1
                false
            },
        )
        assertEquals(1, boolInitCalls)

        var usizeInitCalls = 0
        val lazyUsize = LazyUsize.new()
        assertEquals(
            42u.toUsize(),
            lazyUsize.unsyncInit {
                usizeInitCalls += 1
                42u.toUsize()
            },
        )
        assertEquals(
            42u.toUsize(),
            lazyUsize.unsyncInit {
                usizeInitCalls += 1
                99u.toUsize()
            },
        )
        assertEquals(1, usizeInitCalls)

        val zeroTarget = byteArrayOf(7, 8, 9)
        Util.uninitSliceFillZero(zeroTarget)
        assertContentEquals(byteArrayOf(0, 0, 0), zeroTarget)

        val failure: GetrandomResult = GetrandomResult.Failure(GetrandomError.UNSUPPORTED)
        assertNotNull(failure.errorMessage)
        assertTrue(failure.errorMessage!!.contains("not supported"))
    }

    @Test
    fun testRustSliceApi() {
        val emptyList = mutableListOf<UByte>()
        assertTrue(getrandom(emptyList) is RustResult.Ok)

        val bytes = MutableList(64) { 0u.toUByte() }
        val res = getrandom(bytes)
        assertTrue(res is RustResult.Ok, "expected Ok for MutableList<UByte>; got $res")
        assertTrue(bytes.any { it != 0u.toUByte() }, "expected non-zero entropy bytes")

        Util.withUninitSlice(ByteArray(32), initializeFromBuffer = false) { uninit ->
            val uninitRes = getrandomUninit(uninit)
            assertTrue(uninitRes is RustResult.Ok, "expected Ok for MutableList<MaybeUninit<UByte>>; got $uninitRes")
            val initialized = uninitRes.okValue()
            assertEquals(32, initialized.size)
            assertTrue(initialized.any { it != 0u.toUByte() })
        }
    }
}
