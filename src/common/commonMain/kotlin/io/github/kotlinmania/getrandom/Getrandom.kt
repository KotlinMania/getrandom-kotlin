package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Fill [dest] with cryptographically-secure random bytes from the system's
 * preferred random number source.
 *
 * This function returns [GetrandomResult.Failure] on any failure, including
 * partial reads. If [dest] is empty, [getrandom] immediately returns
 * [GetrandomResult.Ok] without invoking the underlying operating system.
 */
public fun getrandom(dest: ByteArray): GetrandomResult =
    Util.withUninitSlice(dest, initializeFromBuffer = true) { uninit ->
        when (val res = getrandomUninitRust(uninit)) {
            is RustResult.Ok -> {
                val initialized = res.okValue()
                for (idx in dest.indices) {
                    dest[idx] = initialized[idx].toByte()
                }
                GetrandomResult.Ok
            }
            is RustResult.Err -> GetrandomResult.Failure(res.errValue())
        }
    }

/**
 * Version of [getrandom] which fills potentially uninitialized buffer [dest]
 * with random bytes from the operating system's preferred entropy source.
 */
public fun getrandomUninit(dest: ByteArray): GetrandomResult {
    if (dest.isEmpty()) {
        return GetrandomResult.Ok
    }
    return Util.withUninitSlice(dest, initializeFromBuffer = false) { uninit ->
        when (val res = getrandomUninitRust(uninit)) {
            is RustResult.Ok -> {
                val initialized = res.okValue()
                for (idx in dest.indices) {
                    dest[idx] = initialized[idx].toByte()
                }
                GetrandomResult.Ok
            }
            is RustResult.Err -> GetrandomResult.Failure(res.errValue())
        }
    }
}

public fun getrandom(dest: MutableList<UByte>): RustResult<Unit, Error> =
    Util.withUninitUByteList(dest, initializeFromBuffer = true) { uninit ->
        when (val res = getrandomUninitRust(uninit)) {
            is RustResult.Ok -> {
                val initialized = res.okValue()
                for (idx in dest.indices) {
                    dest[idx] = initialized[idx]
                }
                RustResult.Ok(Unit)
            }
            is RustResult.Err -> RustResult.Err(res.errValue().toRustError())
        }
    }

/**
 * Rust-compatible uninitialized-slice API returning [RustResult] with [Error].
 */
public fun getrandomUninit(
    dest: MutableList<MaybeUninit<UByte>>,
): RustResult<MutableList<UByte>, Error> =
    when (val res = getrandomUninitRust(dest)) {
        is RustResult.Ok -> RustResult.Ok(res.okValue())
        is RustResult.Err -> RustResult.Err(res.errValue().toRustError())
    }

internal fun getrandomUninitRust(
    dest: MutableList<MaybeUninit<UByte>>,
): RustResult<MutableList<UByte>, GetrandomError> {
    if (dest.isNotEmpty()) {
        when (val innerRes = dispatchGetrandomInner(dest)) {
            is RustResult.Ok -> Unit
            is RustResult.Err -> return RustResult.Err(innerRes.errValue())
        }
    }
    return RustResult.Ok(Util.sliceAssumeInitMutRust(dest))
}

internal fun dispatchGetrandomInner(
    dest: MutableList<MaybeUninit<UByte>>,
): RustResult<Unit, GetrandomError> =
    when (getrandomSysHostKind()) {
        1 -> Windows.getrandomInnerRust(dest)
        2, 7 -> Getentropy.getrandomInnerRust(dest)
        3 -> AppleOther.getrandomInnerRust(dest)
        4 -> LinuxAndroidWithFallback.getrandomInnerRust(dest, fallbackOnEperm = true)
        5 -> LinuxAndroidWithFallback.getrandomInnerRust(dest, fallbackOnEperm = false)
        6 -> GetrandomMod.getrandomInnerRust(dest)
        8 -> Netbsd.getrandomInnerRust(dest)
        9 -> Solaris.getrandomInnerRust(dest)
        10 -> UseFile.getrandomInnerRust(dest)
        11 -> Js.getrandomInnerRust(dest)
        12 -> Wasi.getrandomInnerRust(dest)
        else -> Custom.getrandomInnerRust(dest)
    }
