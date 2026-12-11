// port-lint: source windows.rs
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
 * Implementation for Windows using `BCryptGenRandom` with `RtlGenRandom`
 * (`SystemFunction036`) fallback.
 */
public object Windows {
    private const val BCRYPT_USE_SYSTEM_PREFERRED_RNG: UInt = 0x00000002u

    /**
     * Fills [dest] with cryptographically secure random bytes on Windows.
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
        val maxChunk = Int.MAX_VALUE
        var offset = 0
        while (offset < dest.size) {
            val chunkLen = minOf(maxChunk, dest.size - offset)
            val byteLen = chunkLen.toLong()
            val nativeAddr = kmAlloc(byteLen, 1L)
            if (nativeAddr == 0L) {
                return RustResult.Err(GetrandomError.WINDOWS_RTL_GEN_RANDOM)
            }
            try {
                val ret =
                    getrandomSysBCryptGenRandom(
                        MutPtr(0L),
                        MutPtr(nativeAddr),
                        chunkLen.toUInt(),
                        BCRYPT_USE_SYSTEM_PREFERRED_RNG,
                    )
                if (ret shr 30 == 0x3u) {
                    val rtlOk = getrandomSysRtlGenRandom(MutPtr(nativeAddr), chunkLen.toUInt())
                    if (rtlOk == 0u.toUByte()) {
                        val rawCode = ret xor (1u shl 31)
                        val nonZero = NonZero.newUnchecked<NonZeroU32Inner, UInt>(rawCode)
                        return RustResult.Err(GetrandomError.fromNonZero(nonZero))
                    }
                }
                for (idx in 0 until chunkLen) {
                    val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                    dest[offset + idx].write(b)
                }
            } finally {
                kmDealloc(nativeAddr, byteLen, 1L)
            }
            offset += chunkLen
        }
        return RustResult.Ok(Unit)
    }
}
