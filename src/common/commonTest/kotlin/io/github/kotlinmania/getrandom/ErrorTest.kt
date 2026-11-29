// port-lint: tests error.rs
package io.github.kotlinmania.getrandom

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ErrorTest {
    @Test
    fun testSize() {
        val err = GetrandomError(1u)
        assertEquals(1u, err.code)
        assertEquals(1, err.rawOsError)
        assertTrue(ErrorImpls.hasRawOsError(err))

        val rustErr = err.toRustError()
        assertEquals(1u, rustErr.code().get())
        assertEquals(1, rustErr.rawOsError())
        assertEquals(err, ErrorImpls.from(rustErr))

        val zeroErr = GetrandomError(0u)
        assertNull(zeroErr.rawOsError)
        assertFalse(ErrorImpls.hasRawOsError(zeroErr))
    }

    @Test
    fun testErrorConstants() {
        assertEquals("getrandom: this target is not supported", GetrandomError.UNSUPPORTED.displayMessage)
        assertEquals("errno: did not return a positive value", GetrandomError.ERRNO_NOT_POSITIVE.displayMessage)
        assertEquals("unexpected situation", GetrandomError.UNEXPECTED.displayMessage)
        assertEquals(
            "SecRandomCopyBytes: iOS Security framework failure",
            GetrandomError.IOS_SEC_RANDOM.displayMessage,
        )
        assertEquals(
            "RtlGenRandom: Windows system function failure",
            GetrandomError.WINDOWS_RTL_GEN_RANDOM.displayMessage,
        )
        assertEquals(
            "RDRAND: failed multiple times: CPU issue likely",
            GetrandomError.FAILED_RDRAND.displayMessage,
        )
        assertEquals("RDRAND: instruction not supported", GetrandomError.NO_RDRAND.displayMessage)
        assertEquals("Web Crypto API is unavailable", GetrandomError.WEB_CRYPTO.displayMessage)
        assertEquals(
            "Calling Web API crypto.getRandomValues failed",
            GetrandomError.WEB_GET_RANDOM_VALUES.displayMessage,
        )
        assertEquals(
            "randSecure: VxWorks RNG module is not initialized",
            GetrandomError.VXWORKS_RAND_SECURE.displayMessage,
        )
        assertEquals("Node.js crypto CommonJS module is unavailable", GetrandomError.NODE_CRYPTO.displayMessage)
        assertEquals(
            "Calling Node.js API crypto.randomFillSync failed",
            GetrandomError.NODE_RANDOM_FILL_SYNC.displayMessage,
        )
        assertTrue(GetrandomError.NODE_ES_MODULE.displayMessage.startsWith("Node.js ES modules"))
        assertEquals("WASI random_get failed", GetrandomError.WASI_RANDOM_GET.displayMessage)

        assertNotNull(GetrandomError.INTERNAL_START)
        assertNotNull(GetrandomError.CUSTOM_START)
        assertNull(GetrandomError.UNSUPPORTED.rawOsError)
        assertFalse(ErrorImpls.hasRawOsError(GetrandomError.UNSUPPORTED))
        assertEquals(
            GetrandomError.UNSUPPORTED.displayMessage,
            ErrorImpls.toStandardMessage(GetrandomError.UNSUPPORTED),
        )

        val customErr = GetrandomError(GetrandomError.CUSTOM_START.code + 99u)
        assertNull(customErr.rawOsError)
        assertEquals("Unknown Error: ${customErr.code}", customErr.displayMessage)

        val debugBuilder = StringBuilder()
        GetrandomError.UNSUPPORTED.fmt(debugBuilder)
        val debugText = debugBuilder.toString()
        assertTrue(debugText.contains("Error"))
        assertTrue(debugText.contains("this target is not supported"))

        val osErrCode = GetrandomError.from(2u)
        assertTrue(osErrCode.displayMessage.isNotEmpty())
        val osDebugBuilder = StringBuilder()
        osErrCode.fmt(osDebugBuilder)
        assertTrue(osDebugBuilder.toString().contains("os_error"))
    }
}
