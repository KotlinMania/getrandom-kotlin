// port-lint: source netbsd.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

internal typealias GetRandomFn = (MutPtr, ULong, UInt) -> Long

/**
 * Implementation for NetBSD using weak `getrandom(2)` lookup with
 * `kern.arandom` `sysctl` fallback in 256-byte chunks.
 */
public object Netbsd {
    private const val CHUNK_BYTES: Int = 256
    private val weakGetrandom: Weak = Weak.new("getrandom\u0000")

    /**
     * Fills [dest] with random bytes on NetBSD.
     */
    public fun getrandomInner(dest: ByteArray): GetrandomResult {
        if (dest.isEmpty()) {
            return GetrandomResult.Ok
        }
        val uninit = Util.sliceAsUninitMutRust(dest)
        return when (val res = getrandomInnerRust(uninit)) {
            is RustResult.Ok -> {
                Util.writeInitializedBytes(uninit, dest)
                GetrandomResult.Ok
            }
            is RustResult.Err -> GetrandomResult.Failure(res.errValue())
        }
    }

    internal fun getrandomInnerRust(
        dest: MutableList<MaybeUninit<UByte>>,
    ): RustResult<Unit, GetrandomError> {
        val fnNonNull = weakGetrandom.ptr()
        if (fnNonNull != null) {
            val fnPtr = fnNonNull.asPtr()
            return UtilLibc.sysFillExactRust(dest) { buf ->
                val byteLen = buf.size.toLong()
                val nativeAddr = kmAlloc(byteLen, 1L)
                if (nativeAddr == 0L) {
                    getrandomSysSetErrno(getrandomSysErrnoConstant(2))
                    -1L
                } else {
                    try {
                        val written =
                            getrandomSysCallGetrandomFn(
                                fnPtr,
                                MutPtr(nativeAddr),
                                byteLen.toULong(),
                                0u,
                            )
                        if (written > 0L) {
                            val limit = minOf(written.toInt(), buf.size)
                            for (idx in 0 until limit) {
                                val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                                buf[idx] = MaybeUninit.new(b, PrimitiveLayouts.U8)
                            }
                        }
                        written
                    } finally {
                        kmDealloc(nativeAddr, byteLen, 1L)
                    }
                }
            }
        }

        var offset = 0
        while (offset < dest.size) {
            val chunkLen = minOf(CHUNK_BYTES, dest.size - offset)
            val chunkView = dest.subList(offset, offset + chunkLen)
            when (val res = UtilLibc.sysFillExactRust(chunkView, ::kernArnd)) {
                is RustResult.Ok -> Unit
                is RustResult.Err -> return RustResult.Err(res.errValue())
            }
            offset += chunkLen
        }
        return RustResult.Ok(Unit)
    }

    internal fun kernArnd(buf: MutableList<MaybeUninit<UByte>>): Long {
        val byteLen = buf.size.toLong()
        val nativeAddr = kmAlloc(byteLen, 1L)
        if (nativeAddr == 0L) {
            getrandomSysSetErrno(getrandomSysErrnoConstant(2))
            return -1L
        }
        try {
            val written = getrandomSysNetbsdKernArnd(MutPtr(nativeAddr), byteLen.toULong())
            if (written > 0L) {
                val limit = minOf(written.toInt(), buf.size)
                for (idx in 0 until limit) {
                    val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                    buf[idx] = MaybeUninit.new(b, PrimitiveLayouts.U8)
                }
            }
            return written
        } finally {
            kmDealloc(nativeAddr, byteLen, 1L)
        }
    }
}
