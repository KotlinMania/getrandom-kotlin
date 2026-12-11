package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

internal expect fun getrandomSysHostKind(): Int

internal expect fun getrandomSysLastErrno(): Int

internal expect fun getrandomSysSetErrno(errnum: Int)

internal expect fun getrandomSysErrnoConstant(kind: Int): Int

internal expect fun getrandomSysGrndRandomFlag(): UInt

internal expect fun getrandomSysStrerrorR(
    errnum: Int,
    buf: MutPtr,
    buflen: ULong,
): Int

internal expect fun getrandomSysCCRandomGenerateBytes(
    bytes: MutPtr,
    size: ULong,
): Int

internal expect fun getrandomSysGetentropy(
    buf: MutPtr,
    buflen: ULong,
): Int

internal expect fun getrandomSysGetrandomSyscall(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long

internal expect fun getrandomSysLibcGetrandom(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long

internal expect fun getrandomSysDlsym(symbol: ConstPtr): MutPtr

internal expect fun getrandomSysCallGetrandomFn(
    fnPtr: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long

internal expect fun getrandomSysOpenReadonly(path: ConstPtr): Int

internal expect fun getrandomSysReadFd(
    fd: Int,
    buf: MutPtr,
    count: ULong,
): Long

internal expect fun getrandomSysCloseFd(fd: Int): Int

internal expect fun getrandomSysPollReadReady(fd: Int): Int

internal expect fun getrandomSysMutexAlloc(): MutPtr

internal expect fun getrandomSysMutexLock(mutex: MutPtr): Int

internal expect fun getrandomSysMutexUnlock(mutex: MutPtr): Int

internal expect fun getrandomSysBCryptGenRandom(
    hAlgorithm: MutPtr,
    pBuffer: MutPtr,
    cbBuffer: UInt,
    dwFlags: UInt,
): UInt

internal expect fun getrandomSysRtlGenRandom(
    randomBuffer: MutPtr,
    randomBufferLength: UInt,
): UByte

internal expect fun getrandomSysNetbsdKernArnd(
    buf: MutPtr,
    buflen: ULong,
): Long

internal expect fun getrandomSysIsRdrandSupported(): Int

internal expect fun getrandomSysRdrand64Step(outVal: MutPtr): Int

internal expect fun getrandomSysZxCprngDraw(
    buf: MutPtr,
    len: ULong,
): Int

internal expect fun getrandomSysVxworksRandSecure(): Int

internal expect fun getrandomSysVxworksRandABytes(
    buf: MutPtr,
    len: Int,
): Int

internal expect fun getrandomSysUsleep(usec: UInt): Int

internal expect fun getrandomSysHermitReadEntropy(
    buf: MutPtr,
    len: ULong,
    flags: UInt,
): Long

internal expect fun getrandomSysSolidSampleRandomBytes(
    buf: MutPtr,
    len: ULong,
): Int

internal expect fun getrandomSysEspFillRandom(
    buf: MutPtr,
    len: ULong,
): Int

internal expect fun getrandomSysWasiRandomGet(
    buf: MutPtr,
    len: ULong,
): UShort

internal expect fun getrandomSysJsRandomSourceKind(): Int

internal expect fun getrandomSysJsFillBytes(
    buf: MutPtr,
    len: Int,
    sourceKind: Int,
): Int
