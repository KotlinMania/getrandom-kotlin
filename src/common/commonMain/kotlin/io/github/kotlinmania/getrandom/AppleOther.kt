// port-lint: source apple-other.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Implementation for iOS, tvOS, watchOS, and Darwin platforms via
 * `CCRandomGenerateBytes` in `libSystem`.
 */
public object AppleOther {
    /**
     * Fills [dest] with random bytes using `CCRandomGenerateBytes`.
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
    ): RustResult<Unit, GetrandomError> {
        if (dest.isEmpty()) {
            return RustResult.Ok(Unit)
        }
        val byteLen = dest.size.toLong()
        val nativeAddr = kmAlloc(byteLen, 1L)
        if (nativeAddr == 0L) {
            return RustResult.Err(GetrandomError.IOS_SEC_RANDOM)
        }
        try {
            val ret = getrandomSysCCRandomGenerateBytes(MutPtr(nativeAddr), byteLen.toULong())
            if (ret != 0) {
                return RustResult.Err(GetrandomError.IOS_SEC_RANDOM)
            }
            for (idx in dest.indices) {
                val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                dest[idx].write(b)
            }
            return RustResult.Ok(Unit)
        } finally {
            kmDealloc(nativeAddr, byteLen, 1L)
        }
    }
}
