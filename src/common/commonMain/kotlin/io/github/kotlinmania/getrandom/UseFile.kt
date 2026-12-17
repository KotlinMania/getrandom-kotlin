// port-lint: source use_file.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicUsize
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering.Relaxed
import io.github.kotlinmania.rustlang.core.sync.atomic.load
import io.github.kotlinmania.rustlang.core.sync.atomic.new
import io.github.kotlinmania.rustlang.core.sync.atomic.store
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * File descriptor based entropy source reading `/dev/urandom`.
 */
public object UseFile {
    public const val FILE_PATH: String = "/dev/urandom"

    private const val NUL_FILE_PATH: String = "/dev/urandom\u0000"
    private const val RANDOM_POLL_PATH: String = "/dev/random\u0000"
    private val FD_UNINIT: Usize = Usize.MAX

    private val cachedFd: AtomicUsize = AtomicUsize.new(FD_UNINIT)
    private val initMutex: Mutex = Mutex.new()

    /**
     * Fills [dest] with random bytes read from `/dev/urandom`.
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
        val fd =
            when (val fdRes = getRngFd()) {
                is RustResult.Ok -> fdRes.okValue()
                is RustResult.Err -> return RustResult.Err(fdRes.errValue())
            }
        return UtilLibc.sysFillExactRust(dest) { buf ->
            val byteLen = buf.size.toLong()
            val nativeAddr = kmAlloc(byteLen, 1L)
            if (nativeAddr == 0L) {
                getrandomSysSetErrno(getrandomSysErrnoConstant(2))
                -1L
            } else {
                try {
                    val readCount = getrandomSysReadFd(fd, MutPtr(nativeAddr), byteLen.toULong())
                    if (readCount > 0L) {
                        val limit = minOf(readCount.toInt(), buf.size)
                        for (idx in 0 until limit) {
                            val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                            buf[idx].write(b)
                        }
                    }
                    readCount
                } finally {
                    kmDealloc(nativeAddr, byteLen, 1L)
                }
            }
        }
    }

    private fun getFd(): Int? =
        when (val current = cachedFd.load(Relaxed)) {
            FD_UNINIT -> null
            else -> current.toInt()
        }

    internal fun getRngFd(): RustResult<Int, GetrandomError> {
        val existing = getFd()
        if (existing != null) {
            return RustResult.Ok(existing)
        }

        initMutex.lock()
        val guard = DropGuard { initMutex.unlock() }
        try {
            val rechecked = getFd()
            if (rechecked != null) {
                return RustResult.Ok(rechecked)
            }

            val hostKind = getrandomSysHostKind()
            if (hostKind == 4 || hostKind == 5) {
                when (val readyRes = waitUntilRngReady()) {
                    is RustResult.Ok -> Unit
                    is RustResult.Err -> return RustResult.Err(readyRes.errValue())
                }
            }

            val openedFd =
                when (val openRes = UtilLibc.openReadonly(NUL_FILE_PATH)) {
                    is RustResult.Ok -> openRes.okValue()
                    is RustResult.Err -> return RustResult.Err(openRes.errValue())
                }
            check(openedFd >= 0 && openedFd.toUsize() < FD_UNINIT)
            cachedFd.store(openedFd.toUsize(), Relaxed)
            return RustResult.Ok(openedFd)
        } finally {
            guard.drop()
        }
    }

    internal fun waitUntilRngReady(): RustResult<Unit, GetrandomError> {
        val fd =
            when (val openRes = UtilLibc.openReadonly(RANDOM_POLL_PATH)) {
                is RustResult.Ok -> openRes.okValue()
                is RustResult.Err -> return RustResult.Err(openRes.errValue())
            }
        val guard = DropGuard { getrandomSysCloseFd(fd) }
        val eintr = getrandomSysErrnoConstant(1)
        val eagain = getrandomSysErrnoConstant(2)
        try {
            while (true) {
                val res = getrandomSysPollReadReady(fd)
                if (res >= 0) {
                    check(res == 1)
                    return RustResult.Ok(Unit)
                }
                val err = UtilLibc.lastOsError()
                val raw = err.rawOsError
                if (raw == eintr || raw == eagain) {
                    continue
                }
                return RustResult.Err(err)
            }
        } finally {
            guard.drop()
        }
    }
}

internal class Mutex private constructor(
    private val handle: MutPtr,
) {
    fun lock() {
        if (handle.rawAddress != 0L) {
            val rc = getrandomSysMutexLock(handle)
            check(rc == 0)
        }
    }

    fun unlock() {
        if (handle.rawAddress != 0L) {
            val rc = getrandomSysMutexUnlock(handle)
            check(rc == 0)
        }
    }

    companion object {
        fun new(): Mutex = Mutex(getrandomSysMutexAlloc())
    }
}

internal class DropGuard(
    private val action: () -> Unit,
) {
    private var active: Boolean = true

    fun drop() {
        if (active) {
            active = false
            action()
        }
    }
}
