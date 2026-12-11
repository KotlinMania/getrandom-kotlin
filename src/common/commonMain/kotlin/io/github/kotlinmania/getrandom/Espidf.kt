// port-lint: source espidf.rs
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
 * Implementation for ESP-IDF via the hardware random buffer routine.
 */
public object Espidf {
    /**
     * Fills [dest] with random bytes under ESP-IDF.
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
            if (getrandomSysEspFillRandom(MutPtr(nativeAddr), byteLen.toULong()) != 0) {
                return RustResult.Err(GetrandomError.UNSUPPORTED)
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
