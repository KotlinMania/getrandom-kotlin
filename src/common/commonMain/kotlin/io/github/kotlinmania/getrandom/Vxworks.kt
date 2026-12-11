// port-lint: source vxworks.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicBool
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering.Relaxed
import io.github.kotlinmania.rustlang.core.sync.atomic.defaultAtomicBool
import io.github.kotlinmania.rustlang.core.sync.atomic.load
import io.github.kotlinmania.rustlang.core.sync.atomic.store
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Implementation for VxWorks using `randSecure` and `randABytes`.
 */
public object Vxworks {
    private val rngInit: AtomicBool = defaultAtomicBool()

    /**
     * Fills [dest] with random bytes on VxWorks.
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
        while (!rngInit.load(Relaxed)) {
            val ret = getrandomSysVxworksRandSecure()
            if (ret < 0) {
                return RustResult.Err(GetrandomError.VXWORKS_RAND_SECURE)
            } else if (ret > 0) {
                rngInit.store(true, Relaxed)
                break
            }
            getrandomSysUsleep(10u)
        }

        val maxChunk = Int.MAX_VALUE
        var offset = 0
        while (offset < dest.size) {
            val chunkLen = minOf(maxChunk, dest.size - offset)
            val byteLen = chunkLen.toLong()
            val nativeAddr = kmAlloc(byteLen, 1L)
            if (nativeAddr == 0L) {
                return RustResult.Err(GetrandomError.UNEXPECTED)
            }
            try {
                val ret = getrandomSysVxworksRandABytes(MutPtr(nativeAddr), chunkLen)
                if (ret != 0) {
                    return RustResult.Err(UtilLibc.lastOsError())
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
