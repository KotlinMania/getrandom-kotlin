// port-lint: source error.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU32Inner
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZero
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.str.converts.fromUtf8
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * A small and portable error type.
 *
 * [GetrandomError.rawOsError] indicates if the error is from the OS, and
 * if so, which error code the OS gave the application.
 *
 * Internally this type carries a non-zero 32-bit unsigned code, with certain
 * values reserved for internal and custom error sentinels; see
 * [GetrandomError.INTERNAL_START] and [GetrandomError.CUSTOM_START].
 */
public data class GetrandomError(
    public val code: UInt,
) {
    /** Human-readable description of this error. */
    public val displayMessage: String
        get() = buildString { fmtDisplay(this) }

    /** Raw OS errno-style value, or `null` when this is an internal sentinel. */
    public val rawOsError: Int?
        get() = if (code != 0u && code < INTERNAL_START.code) code.toInt() else null

    internal fun toRustError(): Error =
        Error(NonZeroU32(NonZero.newUnchecked<NonZeroU32Inner, UInt>(if (code == 0u) UNEXPECTED.code else code).get()))

    internal fun fmt(f: StringBuilder) {
        toRustError().fmt(f)
    }

    internal fun fmtDisplay(f: StringBuilder) {
        val errno = rawOsError
        if (errno != null) {
            val buf = MutableList(128) { 0u.toUByte() }
            val errText = osErr(errno, buf)
            if (errText != null) {
                f.append(errText)
            } else {
                f.append("OS Error: $errno")
            }
        } else {
            val desc = internalDesc(this)
            if (desc != null) {
                f.append(desc)
            } else {
                f.append("Unknown Error: $code")
            }
        }
    }

    public companion object {
        /** Codes below this point represent OS errors (positive 32-bit values). */
        public val INTERNAL_START: GetrandomError = GetrandomError(1u shl 31)

        /** Codes at or above this point can be used by users to define custom errors. */
        public val CUSTOM_START: GetrandomError = GetrandomError((1u shl 31) + (1u shl 30))

        /** This target/platform is not supported by getrandom. */
        public val UNSUPPORTED: GetrandomError = internalError(0u)

        /** The platform-specific errno returned a non-positive value. */
        public val ERRNO_NOT_POSITIVE: GetrandomError = internalError(1u)

        /** Encountered an unexpected situation which should not happen in practice. */
        public val UNEXPECTED: GetrandomError = internalError(2u)

        /** Call to CCRandomGenerateBytes failed on iOS, tvOS, or watchOS. */
        public val IOS_SEC_RANDOM: GetrandomError = internalError(3u)

        /** Call to Windows RtlGenRandom failed. */
        public val WINDOWS_RTL_GEN_RANDOM: GetrandomError = internalError(4u)

        /** RDRAND instruction failed due to a hardware issue. */
        public val FAILED_RDRAND: GetrandomError = internalError(5u)

        /** RDRAND instruction unsupported on this target. */
        public val NO_RDRAND: GetrandomError = internalError(6u)

        /** The environment does not support the Web Crypto API. */
        public val WEB_CRYPTO: GetrandomError = internalError(7u)

        /** Calling Web Crypto API crypto.getRandomValues failed. */
        public val WEB_GET_RANDOM_VALUES: GetrandomError = internalError(8u)

        /** On VxWorks, call to randSecure failed (RNG is not yet initialized). */
        public val VXWORKS_RAND_SECURE: GetrandomError = internalError(11u)

        /** Node.js does not have the crypto CommonJS module. */
        public val NODE_CRYPTO: GetrandomError = internalError(12u)

        /** Calling Node.js function crypto.randomFillSync failed. */
        public val NODE_RANDOM_FILL_SYNC: GetrandomError = internalError(13u)

        /** Called from an ES module on Node.js. */
        public val NODE_ES_MODULE: GetrandomError = internalError(14u)

        /** WASI-specific error sentinel. */
        public val WASI_RANDOM_GET: GetrandomError = internalError(15u)

        public fun internalError(n: UInt): GetrandomError =
            GetrandomError((1u shl 31) + n)

        public fun from(code: UInt): GetrandomError = GetrandomError(code)

        internal fun fromNonZero(code: NonZero<UInt, NonZeroU32Inner>): GetrandomError =
            GetrandomError(code.get())

        public fun internalDesc(error: GetrandomError): String? =
            when (error) {
                UNSUPPORTED -> "getrandom: this target is not supported"
                ERRNO_NOT_POSITIVE -> "errno: did not return a positive value"
                UNEXPECTED -> "unexpected situation"
                IOS_SEC_RANDOM -> "SecRandomCopyBytes: iOS Security framework failure"
                WINDOWS_RTL_GEN_RANDOM -> "RtlGenRandom: Windows system function failure"
                FAILED_RDRAND -> "RDRAND: failed multiple times: CPU issue likely"
                NO_RDRAND -> "RDRAND: instruction not supported"
                WEB_CRYPTO -> "Web Crypto API is unavailable"
                WEB_GET_RANDOM_VALUES -> "Calling Web API crypto.getRandomValues failed"
                VXWORKS_RAND_SECURE -> "randSecure: VxWorks RNG module is not initialized"
                NODE_CRYPTO -> "Node.js crypto CommonJS module is unavailable"
                NODE_RANDOM_FILL_SYNC -> "Calling Node.js API crypto.randomFillSync failed"
                NODE_ES_MODULE -> "Node.js ES modules are not directly supported"
                WASI_RANDOM_GET -> "WASI random_get failed"
                else -> null
            }
    }
}

public open class Error(
    public val value: NonZeroU32,
) {
    public fun rawOsError(): Int? =
        if (value.get() < INTERNAL_START) {
            value.get().toInt()
        } else {
            null
        }

    public fun code(): NonZeroU32 = value

    internal fun toGetrandomError(): GetrandomError = GetrandomError(value.get())

    public fun fmt(f: StringBuilder) {
        val dbg = DebugStruct(f, "Error")
        val errno = rawOsError()
        if (errno != null) {
            dbg.field("os_error", errno)
            val buf = MutableList(128) { 0u.toUByte() }
            val errDesc = osErr(errno, buf)
            if (errDesc != null) {
                dbg.field("description", errDesc)
            }
        } else {
            val desc = internalDesc(this)
            if (desc != null) {
                dbg.field("internal_code", value.get())
                dbg.field("description", desc)
            } else {
                dbg.field("unknown_code", value.get())
            }
        }
        dbg.finish()
    }

    public fun fmtDisplay(f: StringBuilder) {
        val errno = rawOsError()
        if (errno != null) {
            val buf = MutableList(128) { 0u.toUByte() }
            val errDesc = osErr(errno, buf)
            if (errDesc != null) {
                f.append(errDesc)
            } else {
                f.append("OS Error: $errno")
            }
        } else {
            val desc = internalDesc(this)
            if (desc != null) {
                f.append(desc)
            } else {
                f.append("Unknown Error: ${value.get()}")
            }
        }
    }

    override fun equals(other: Any?): Boolean =
        other is Error && value.get() == other.value.get()

    override fun hashCode(): Int = value.get().hashCode()

    override fun toString(): String = buildString { fmtDisplay(this) }

    public companion object {
        public const val INTERNAL_START: UInt = 0x80000000u
        public const val CUSTOM_START: UInt = 0xC0000000u

        public val UNSUPPORTED: Error = internalError(0u)
        public val ERRNO_NOT_POSITIVE: Error = internalError(1u)
        public val UNEXPECTED: Error = internalError(2u)
        public val IOS_SEC_RANDOM: Error = internalError(3u)
        public val WINDOWS_RTL_GEN_RANDOM: Error = internalError(4u)
        public val FAILED_RDRAND: Error = internalError(5u)
        public val NO_RDRAND: Error = internalError(6u)
        public val WEB_CRYPTO: Error = internalError(7u)
        public val WEB_GET_RANDOM_VALUES: Error = internalError(8u)
        public val VXWORKS_RAND_SECURE: Error = internalError(11u)
        public val NODE_CRYPTO: Error = internalError(12u)
        public val NODE_RANDOM_FILL_SYNC: Error = internalError(13u)
        public val NODE_ES_MODULE: Error = internalError(14u)

        public fun from(code: NonZero<UInt, NonZeroU32Inner>): Error = Error(NonZeroU32(code.get()))
    }
}

internal fun internalError(n: UShort): Error {
    val rawCode = Error.INTERNAL_START + n.toUInt()
    val nonZero = NonZero.newUnchecked<NonZeroU32Inner, UInt>(rawCode)
    return Error(NonZeroU32(nonZero.get()))
}

internal fun osErr(
    errno: Int,
    buf: MutableList<UByte>,
): String? {
    if (buf.isEmpty()) {
        return null
    }
    val byteLen = buf.size.toLong()
    val nativeAddr = kmAlloc(byteLen, 1L)
    if (nativeAddr == 0L) {
        return null
    }
    try {
        if (getrandomSysStrerrorR(errno, MutPtr(nativeAddr), byteLen.toULong()) != 0) {
            return null
        }
        for (index in 0 until buf.size) {
            buf[index] = ConstPtr(nativeAddr + index.toLong()).read(PrimitiveLayouts.U8)
        }
    } finally {
        kmDealloc(nativeAddr, byteLen, 1L)
    }
    val n = buf.size
    val nullIdx = buf.indexOfFirst { byteVal -> byteVal == 0u.toUByte() }
    val endIdx = if (nullIdx >= 0) nullIdx else n
    return when (val decoded = fromUtf8(buf.subList(0, endIdx))) {
        is RustResult.Ok -> decoded.okValue()
        is RustResult.Err -> null
    }
}

internal fun internalDesc(error: Error): String? =
    GetrandomError.internalDesc(error.toGetrandomError())
