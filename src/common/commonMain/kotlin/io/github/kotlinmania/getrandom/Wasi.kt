// port-lint: source wasi.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU16Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU32Inner
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZero
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Implementation for WASI targets via the preview1 system random interface.
 */
public object Wasi {
    /**
     * Fills [dest] with random bytes under WASI.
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
            return RustResult.Err(GetrandomError.WASI_RANDOM_GET)
        }
        try {
            val rawErrno = getrandomSysWasiRandomGet(MutPtr(nativeAddr), byteLen.toULong())
            if (rawErrno == 0u.toUShort()) {
                for (idx in dest.indices) {
                    val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                    dest[idx].write(b)
                }
                return RustResult.Ok(Unit)
            }
            val nonZero16 = NonZero.new<NonZeroU16Inner, UShort>(rawErrno)
            return if (nonZero16 != null) {
                val widened = NonZero.newUnchecked<NonZeroU32Inner, UInt>(nonZero16.get().toUInt())
                RustResult.Err(GetrandomError.fromNonZero(widened))
            } else {
                RustResult.Err(GetrandomError.ERRNO_NOT_POSITIVE)
            }
        } finally {
            kmDealloc(nativeAddr, byteLen, 1L)
        }
    }
}
