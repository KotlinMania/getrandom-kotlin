// port-lint: source util_libc.rs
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
import io.github.kotlinmania.rustlang.core.ptr.mutptr.write
import io.github.kotlinmania.rustlang.core.ptr.nonnull.NonNull
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicPtr
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering
import io.github.kotlinmania.rustlang.core.sync.atomic.fence
import io.github.kotlinmania.rustlang.core.sync.atomic.store
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Libc helper utilities mirroring upstream libc utility module.
 */
public object UtilLibc {
    /**
     * Retrieves the last OS error or returns [GetrandomError.ERRNO_NOT_POSITIVE]
     * when `errno` is non-positive.
     */
    public fun lastOsError(): GetrandomError {
        val errno = getErrno()
        return if (errno > 0) {
            val nonZero = NonZero.new<NonZeroU32Inner, UInt>(errno.toUInt())
            if (nonZero != null) {
                GetrandomError.fromNonZero(nonZero)
            } else {
                GetrandomError.ERRNO_NOT_POSITIVE
            }
        } else {
            GetrandomError.ERRNO_NOT_POSITIVE
        }
    }

    /**
     * Fill [dest] by repeatedly invoking [sysFill] until all bytes are written.
     *
     * [sysFill] should return `-1` and set `errno` on failure, or return the
     * positive number of bytes written into the provided slice buffer.
     */
    public fun sysFillExact(
        dest: ByteArray,
        sysFill: (ByteArray) -> Int,
    ): GetrandomResult {
        var offset = 0
        val eintr = getrandomSysErrnoConstant(1)
        while (offset < dest.size) {
            val remaining = dest.size - offset
            val chunk = ByteArray(remaining)
            val res = sysFill(chunk)
            when {
                res > 0 -> {
                    if (res > remaining) {
                        return GetrandomResult.Failure(GetrandomError.UNEXPECTED)
                    }
                    chunk.copyInto(dest, destinationOffset = offset, startIndex = 0, endIndex = res)
                    offset += res
                }
                res == -1 -> {
                    val err = lastOsError()
                    if (err.rawOsError != eintr) {
                        return GetrandomResult.Failure(err)
                    }
                }
                else -> return GetrandomResult.Failure(GetrandomError.UNEXPECTED)
            }
        }
        return GetrandomResult.Ok
    }

    internal fun getErrno(): Int = getrandomSysLastErrno()

    internal fun sysFillExactRust(
        buf: MutableList<MaybeUninit<UByte>>,
        sysFill: (MutableList<MaybeUninit<UByte>>) -> Long,
    ): RustResult<Unit, GetrandomError> {
        var current = buf
        val eintr = getrandomSysErrnoConstant(1)
        while (current.isNotEmpty()) {
            val res = sysFill(current)
            when {
                res > 0L -> {
                    val written = res.toInt()
                    if (written > current.size) {
                        return RustResult.Err(GetrandomError.UNEXPECTED)
                    }
                    current = current.subList(written, current.size)
                }
                res == -1L -> {
                    val err = lastOsError()
                    if (err.rawOsError != eintr) {
                        return RustResult.Err(err)
                    }
                }
                else -> return RustResult.Err(GetrandomError.UNEXPECTED)
            }
        }
        return RustResult.Ok(Unit)
    }

    internal fun openReadonly(path: String): RustResult<Int, GetrandomError> {
        val rawBytes = path.encodeToByteArray()
        val hasTrailingNul = rawBytes.isNotEmpty() && rawBytes.last() == 0.toByte()
        val cLen = (if (hasTrailingNul) rawBytes.size else rawBytes.size + 1).toLong()
        val cAddr = kmAlloc(cLen, 1L)
        if (cAddr == 0L) {
            return RustResult.Err(GetrandomError.UNEXPECTED)
        }
        val eintr = getrandomSysErrnoConstant(1)
        try {
            for (idx in rawBytes.indices) {
                MutPtr(cAddr + idx.toLong()).write(rawBytes[idx].toUByte(), PrimitiveLayouts.U8)
            }
            if (!hasTrailingNul) {
                MutPtr(cAddr + rawBytes.size.toLong()).write(0u, PrimitiveLayouts.U8)
            }
            while (true) {
                val fd = getrandomSysOpenReadonly(ConstPtr(cAddr))
                if (fd >= 0) {
                    return RustResult.Ok(fd)
                }
                val err = lastOsError()
                if (err.rawOsError != eintr) {
                    return RustResult.Err(err)
                }
            }
        } finally {
            kmDealloc(cAddr, cLen, 1L)
        }
    }

    internal fun getrandomSyscall(buf: MutableList<MaybeUninit<UByte>>): Long {
        val allocBytes = maxOf(buf.size, 1).toLong()
        val nativeAddr = kmAlloc(allocBytes, 1L)
        if (nativeAddr == 0L) {
            getrandomSysSetErrno(getrandomSysErrnoConstant(2))
            return -1L
        }
        try {
            val written = getrandomSysGetrandomSyscall(MutPtr(nativeAddr), buf.size.toULong(), 0u)
            if (written > 0L) {
                val limit = minOf(written.toInt(), buf.size)
                for (idx in 0 until limit) {
                    val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                    buf[idx] = MaybeUninit.new(b, PrimitiveLayouts.U8)
                }
            }
            return written
        } finally {
            kmDealloc(nativeAddr, allocBytes, 1L)
        }
    }
}

internal class Weak private constructor(
    internal val name: String,
    internal val addr: AtomicPtr,
) {
    fun ptr(): NonNull? {
        val loaded = addr.load(Ordering.Relaxed)
        if (loaded == UNINIT) {
            val rawBytes = name.encodeToByteArray()
            val hasNul = rawBytes.isNotEmpty() && rawBytes.last() == 0.toByte()
            val cLen = (if (hasNul) rawBytes.size else rawBytes.size + 1).toLong()
            val cAddr = kmAlloc(cLen, 1L)
            val resolved =
                try {
                    for (idx in rawBytes.indices) {
                        MutPtr(cAddr + idx.toLong()).write(rawBytes[idx].toUByte(), PrimitiveLayouts.U8)
                    }
                    if (!hasNul) {
                        MutPtr(cAddr + rawBytes.size.toLong()).write(0u, PrimitiveLayouts.U8)
                    }
                    getrandomSysDlsym(ConstPtr(cAddr))
                } finally {
                    kmDealloc(cAddr, cLen, 1L)
                }
            addr.store(resolved, Ordering.Release)
            return NonNull.new(resolved)
        }
        val func = NonNull.new(loaded) ?: return null
        fence(Ordering.Acquire)
        return func
    }

    companion object {
        val UNINIT: MutPtr = MutPtr(1L)

        fun new(name: String): Weak = Weak(name = name, addr = AtomicPtr.new(UNINIT))
    }
}
