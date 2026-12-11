// port-lint: source solid.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU32Inner
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZero
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Implementation for SOLID OS via the system random sampling routine.
 */
public object Solid {
    /**
     * Fills [dest] with random bytes on SOLID OS.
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
            return RustResult.Err(GetrandomError.UNEXPECTED)
        }
        try {
            val ret = getrandomSysSolidSampleRandomBytes(MutPtr(nativeAddr), byteLen.toULong())
            if (ret >= 0) {
                for (idx in dest.indices) {
                    val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                    dest[idx].write(b)
                }
                return RustResult.Ok(Unit)
            }
            val negated = (-ret.toLong()).toUInt()
            val nonZero = NonZero.new<NonZeroU32Inner, UInt>(negated)
            return if (nonZero != null) {
                RustResult.Err(GetrandomError.fromNonZero(nonZero))
            } else {
                RustResult.Err(GetrandomError.ERRNO_NOT_POSITIVE)
            }
        } finally {
            kmDealloc(nativeAddr, byteLen, 1L)
        }
    }
}
