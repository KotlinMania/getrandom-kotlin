// port-lint: source solaris.rs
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
 * Solaris implementation using `getrandom(2)` with `GRND_RANDOM` in 1024-byte chunks.
 */
public object Solaris {
    public const val MAX_BYTES: Int = 1024

    /**
     * Fills [dest] with random bytes on Solaris.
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
        val grndRandom = getrandomSysGrndRandomFlag()
        val allocLen = minOf(dest.size, MAX_BYTES).toLong()
        val nativeAddr = kmAlloc(allocLen, 1L)
        if (nativeAddr == 0L) {
            return RustResult.Err(GetrandomError.UNEXPECTED)
        }
        try {
            var offset = 0
            while (offset < dest.size) {
                val chunkLen = minOf(MAX_BYTES, dest.size - offset)
                val ret = getrandomSysLibcGetrandom(MutPtr(nativeAddr), chunkLen.toULong(), grndRandom)
                if (ret <= 0L) {
                    return RustResult.Err(UtilLibc.lastOsError())
                }
                if (ret.toInt() != chunkLen) {
                    return RustResult.Err(GetrandomError.UNEXPECTED)
                }
                for (idx in 0 until chunkLen) {
                    val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                    dest[offset + idx].write(b)
                }
                offset += chunkLen
            }
            return RustResult.Ok(Unit)
        } finally {
            kmDealloc(nativeAddr, allocLen, 1L)
        }
    }
}
