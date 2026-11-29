@file:OptIn(
    ExperimentalUnsignedTypes::class,
    kotlin.wasm.ExperimentalWasmInterop::class,
    kotlin.wasm.unsafe.UnsafeWasmMemoryApi::class,
)

package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.mutptr.write
import kotlin.wasm.WasmImport
import kotlin.wasm.unsafe.withScopedMemoryAllocator

@WasmImport("wasi_snapshot_preview1", "random_get")
private external fun wasiRandomGet(
    buf: Int,
    bufLen: Int,
): Int

private var wasiLastErrno: Int = 52

internal actual fun getrandomSysHostKind(): Int = 12

internal actual fun getrandomSysLastErrno(): Int = wasiLastErrno

internal actual fun getrandomSysSetErrno(errnum: Int) {
    wasiLastErrno = errnum
}

internal actual fun getrandomSysErrnoConstant(kind: Int): Int =
    when (kind) {
        1 -> 27
        2 -> 6
        3 -> 52
        4 -> 63
        else -> 0
    }

internal actual fun getrandomSysGrndRandomFlag(): UInt = 2u

internal actual fun getrandomSysStrerrorR(
    errnum: Int,
    buf: MutPtr,
    buflen: ULong,
): Int = -1

internal actual fun getrandomSysCCRandomGenerateBytes(
    bytes: MutPtr,
    size: ULong,
): Int = -1

internal actual fun getrandomSysGetentropy(
    buf: MutPtr,
    buflen: ULong,
): Int = -1

internal actual fun getrandomSysGetrandomSyscall(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long = -1L

internal actual fun getrandomSysLibcGetrandom(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long = -1L

internal actual fun getrandomSysDlsym(symbol: ConstPtr): MutPtr = MutPtr(0L)

internal actual fun getrandomSysCallGetrandomFn(
    fnPtr: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long = -1L

internal actual fun getrandomSysOpenReadonly(path: ConstPtr): Int = -1

internal actual fun getrandomSysReadFd(
    fd: Int,
    buf: MutPtr,
    count: ULong,
): Long = -1L

internal actual fun getrandomSysCloseFd(fd: Int): Int = -1

internal actual fun getrandomSysPollReadReady(fd: Int): Int = -1

internal actual fun getrandomSysMutexAlloc(): MutPtr = MutPtr(1L)

internal actual fun getrandomSysMutexLock(mutex: MutPtr): Int = 0

internal actual fun getrandomSysMutexUnlock(mutex: MutPtr): Int = 0

internal actual fun getrandomSysBCryptGenRandom(
    hAlgorithm: MutPtr,
    pBuffer: MutPtr,
    cbBuffer: UInt,
    dwFlags: UInt,
): UInt = 0xC0000001u

internal actual fun getrandomSysRtlGenRandom(
    randomBuffer: MutPtr,
    randomBufferLength: UInt,
): UByte = 0u

internal actual fun getrandomSysNetbsdKernArnd(
    buf: MutPtr,
    buflen: ULong,
): Long = -1L

internal actual fun getrandomSysIsRdrandSupported(): Int = 0

internal actual fun getrandomSysRdrand64Step(outVal: MutPtr): Int = 0

internal actual fun getrandomSysZxCprngDraw(
    buf: MutPtr,
    len: ULong,
): Int = -1

internal actual fun getrandomSysVxworksRandSecure(): Int = -1

internal actual fun getrandomSysVxworksRandABytes(
    buf: MutPtr,
    len: Int,
): Int = -1

internal actual fun getrandomSysUsleep(usec: UInt): Int = 0

internal actual fun getrandomSysHermitReadEntropy(
    buf: MutPtr,
    len: ULong,
    flags: UInt,
): Long = -52L

internal actual fun getrandomSysSolidSampleRandomBytes(
    buf: MutPtr,
    len: ULong,
): Int = -52

internal actual fun getrandomSysEspFillRandom(
    buf: MutPtr,
    len: ULong,
): Int = -1

internal actual fun getrandomSysWasiRandomGet(
    buf: MutPtr,
    len: ULong,
): UShort {
    val byteCount = len.toInt()
    if (byteCount <= 0) {
        return 0u
    }
    return withScopedMemoryAllocator { allocator ->
        val wasmPtr = allocator.allocate(byteCount)
        val errno = wasiRandomGet(wasmPtr.address.toInt(), byteCount)
        if (errno == 0) {
            for (idx in 0 until byteCount) {
                val byteVal = (wasmPtr + idx).loadByte().toUByte()
                MutPtr(buf.rawAddress + idx.toLong()).write(byteVal, PrimitiveLayouts.U8)
            }
        }
        errno.toUShort()
    }
}

internal actual fun getrandomSysJsRandomSourceKind(): Int = -7

internal actual fun getrandomSysJsFillBytes(
    buf: MutPtr,
    len: Int,
    sourceKind: Int,
): Int = -7
