// port-lint: tests tests/custom.rs
package io.github.kotlinmania.getrandom

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun len7Err(): GetrandomError =
    GetrandomError.from(GetrandomError.INTERNAL_START.code + 7u)

private fun superInsecureRng(buf: ByteArray): GetrandomResult {
    assertTrue(buf.isNotEmpty())
    if (buf.size == 7) {
        return GetrandomResult.Failure(len7Err())
    }
    var start = buf.size.toUByte()
    for (idx in buf.indices) {
        buf[idx] = start.toByte()
        start = (start * 3u).toUByte()
    }
    return GetrandomResult.Ok
}

class CustomTest {
    @Test
    fun customRngOutput() {
        Custom.clearCustomGetrandom()
        val unreg = Custom.getrandomInner(ByteArray(4))
        assertEquals(GetrandomResult.Failure(GetrandomError.UNSUPPORTED), unreg)

        Custom.registerCustomGetrandom(::superInsecureRng)
        try {
            val buf4 = ByteArray(4)
            assertEquals(GetrandomResult.Ok, Custom.getrandomInner(buf4))
            assertContentEquals(byteArrayOf(4, 12, 36, 108), buf4)

            val buf3 = ByteArray(3)
            assertEquals(GetrandomResult.Ok, Custom.getrandomInner(buf3))
            assertContentEquals(byteArrayOf(3, 9, 27), buf3)
        } finally {
            Custom.clearCustomGetrandom()
        }
    }

    @Test
    fun rngErrOutput() {
        Custom.registerCustomGetrandom(::superInsecureRng)
        try {
            val buf7 = ByteArray(7)
            assertEquals(GetrandomResult.Failure(len7Err()), Custom.getrandomInner(buf7))
        } finally {
            Custom.clearCustomGetrandom()
        }
    }
}
