// port-lint: source hermit.rs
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
 * Implementation for Hermit via the kernel entropy syscall.
 */
public object Hermit {
    private const val MIN_RET_CODE: Long = -(Int.MAX_VALUE.toLong())

    /**
     * Fills [dest] with random bytes under Hermit.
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
        var current = dest
        while (current.isNotEmpty()) {
            val byteLen = current.size.toLong()
            val nativeAddr = kmAlloc(byteLen, 1L)
            if (nativeAddr == 0L) {
                return RustResult.Err(GetrandomError.UNEXPECTED)
            }
            val res: Long
            try {
                res = getrandomSysHermitReadEntropy(MutPtr(nativeAddr), byteLen.toULong(), 0u)
                if (res > 0L && res <= byteLen) {
                    val count = res.toInt()
                    for (idx in 0 until count) {
                        val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                        current[idx].write(b)
                    }
                    current = current.subList(count, current.size)
                    continue
                }
            } finally {
                kmDealloc(nativeAddr, byteLen, 1L)
            }
            val err =
                if (res in MIN_RET_CODE..-1L) {
                    val code = (-res).toUInt()
                    val nonZero = NonZero.new<NonZeroU32Inner, UInt>(code)
                    if (nonZero != null) {
                        GetrandomError.fromNonZero(nonZero)
                    } else {
                        GetrandomError.UNEXPECTED
                    }
                } else {
                    GetrandomError.UNEXPECTED
                }
            return RustResult.Err(err)
        }
        return RustResult.Ok(Unit)
    }
}
