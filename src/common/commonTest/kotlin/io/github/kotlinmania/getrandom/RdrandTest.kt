// port-lint: tests tests/rdrand.rs
package io.github.kotlinmania.getrandom

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RdrandTest {
    @Test
    fun testRdrandBackend() {
        assertEquals(1u shl 30, Rdrand.RDRAND_FLAG)

        if (getrandomSysIsRdrandSupported() == 0) {
            assertEquals(
                GetrandomResult.Failure(GetrandomError.NO_RDRAND),
                Rdrand.getrandomInner(ByteArray(0)),
            )
            assertEquals(
                GetrandomResult.Failure(GetrandomError.NO_RDRAND),
                Rdrand.getrandomInner(ByteArray(65)),
            )
            return
        }

        assertTrue(Rdrand.getrandomInner(ByteArray(0)).isOk)

        val v1 = ByteArray(1000)
        val v2 = ByteArray(1000)
        assertTrue(Rdrand.getrandomInner(v1).isOk)
        assertTrue(Rdrand.getrandomInner(v2).isOk)
        val d = numDiffBits(v1, v2)
        assertTrue(d > 3500, "expected RDRAND diffBits > 3500, got $d")
        assertTrue(d < 4500, "expected RDRAND diffBits < 4500, got $d")

        val tailBuf1 = ByteArray(65)
        val tailBuf2 = ByteArray(65)
        assertTrue(Rdrand.getrandomInner(tailBuf1).isOk)
        assertTrue(Rdrand.getrandomInner(tailBuf2).isOk)
        assertTrue(!tailBuf1.contentEquals(tailBuf2))
    }
}
