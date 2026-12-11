// port-lint: source linux_android.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Implementation for Linux and Android without `/dev/urandom` fallback.
 */
public object LinuxAndroid {
    /**
     * Fills [dest] with random bytes via the Linux/Android `getrandom` syscall.
     */
    public fun getrandomInner(dest: ByteArray): GetrandomResult {
        if (dest.isEmpty()) {
            return GetrandomResult.Ok
        }
        return Util.withUninitSlice(dest, initializeFromBuffer = true) { uninit ->
            when (val res = getrandomInnerRust(uninit)) {
                is RustResult.Ok -> {
                    Util.writeInitializedBytes(uninit, dest)
                    GetrandomResult.Ok
                }
                is RustResult.Err -> GetrandomResult.Failure(res.errValue())
            }
        }
    }

    internal fun getrandomInnerRust(
        dest: MutableList<MaybeUninit<UByte>>,
    ): RustResult<Unit, GetrandomError> =
        UtilLibc.sysFillExactRust(dest, UtilLibc::getrandomSyscall)
}
