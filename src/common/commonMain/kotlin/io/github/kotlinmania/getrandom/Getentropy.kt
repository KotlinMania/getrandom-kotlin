// port-lint: source getentropy.rs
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
 * Implementation using `getentropy(2)` in 256-byte chunks.
 *
 * Available on macOS 10.12+, OpenBSD 5.6+, Emscripten 2.0.5+, and Vita newlib.
 */
public object Getentropy {
    private const val CHUNK_BYTES: Int = 256

    /**
     * Fills [dest] with random bytes via `getentropy(2)`.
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
        val allocLen = minOf(dest.size, CHUNK_BYTES).toLong()
        val nativeAddr = kmAlloc(allocLen, 1L)
        if (nativeAddr == 0L) {
            return RustResult.Err(GetrandomError.UNEXPECTED)
        }
        try {
            var offset = 0
            while (offset < dest.size) {
                val chunkLen = minOf(CHUNK_BYTES, dest.size - offset)
                val ret = getrandomSysGetentropy(MutPtr(nativeAddr), chunkLen.toULong())
                if (ret != 0) {
                    return RustResult.Err(UtilLibc.lastOsError())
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
