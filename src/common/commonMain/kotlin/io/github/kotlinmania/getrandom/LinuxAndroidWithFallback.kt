// port-lint: source linux_android_with_fallback.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Implementation for Linux and Android with `/dev/urandom` fallback when
 * `getrandom(2)` returns `ENOSYS` (or `EPERM` under Linux seccomp).
 */
public object LinuxAndroidWithFallback {
    private val hasGetrandomLinux: LazyBool = LazyBool.new()
    private val hasGetrandomAndroid: LazyBool = LazyBool.new()

    /**
     * Fills [dest] with random bytes via `getrandom(2)` or `/dev/urandom` fallback.
     */
    public fun getrandomInner(dest: ByteArray): GetrandomResult {
        if (dest.isEmpty()) {
            return GetrandomResult.Ok
        }
        val uninit = Util.sliceAsUninitMutRust(dest)
        val isAndroid = getrandomSysHostKind() == 5
        return when (val res = getrandomInnerRust(uninit, fallbackOnEperm = !isAndroid)) {
            is RustResult.Ok -> {
                Util.writeInitializedBytes(uninit, dest)
                GetrandomResult.Ok
            }
            is RustResult.Err -> GetrandomResult.Failure(res.errValue())
        }
    }

    internal fun getrandomInnerRust(
        dest: MutableList<MaybeUninit<UByte>>,
        fallbackOnEperm: Boolean = true,
    ): RustResult<Unit, GetrandomError> {
        val available =
            if (fallbackOnEperm) {
                hasGetrandomLinux.unsyncInit(::isGetrandomAvailable)
            } else {
                hasGetrandomAndroid.unsyncInit(::isGetrandomAvailableAndroid)
            }
        return if (available) {
            UtilLibc.sysFillExactRust(dest, UtilLibc::getrandomSyscall)
        } else {
            UseFile.getrandomInnerRust(dest)
        }
    }

    private fun isGetrandomAvailable(): Boolean = checkGetrandomAvailable(fallbackOnEperm = true)

    private fun isGetrandomAvailableAndroid(): Boolean = checkGetrandomAvailable(fallbackOnEperm = false)

    private fun checkGetrandomAvailable(fallbackOnEperm: Boolean): Boolean {
        val empty = mutableListOf<MaybeUninit<UByte>>()
        if (UtilLibc.getrandomSyscall(empty) < 0L) {
            val raw = UtilLibc.lastOsError().rawOsError
            val enosys = getrandomSysErrnoConstant(3)
            val eperm = getrandomSysErrnoConstant(4)
            return when {
                raw == enosys -> false
                fallbackOnEperm && raw == eperm -> false
                else -> true
            }
        }
        return true
    }
}
