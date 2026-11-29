@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer
import kotlinx.cinterop.toLong
import io.github.kotlinmania.getrandom.cinterop.getrandomSysBCryptGenRandom as cBCryptGenRandom
import io.github.kotlinmania.getrandom.cinterop.getrandomSysCCRandomGenerateBytes as cCCRandomGenerateBytes
import io.github.kotlinmania.getrandom.cinterop.getrandomSysCallGetrandomFn as cCallGetrandomFn
import io.github.kotlinmania.getrandom.cinterop.getrandomSysCloseFd as cCloseFd
import io.github.kotlinmania.getrandom.cinterop.getrandomSysDlsym as cDlsym
import io.github.kotlinmania.getrandom.cinterop.getrandomSysErrnoConstant as cErrnoConstant
import io.github.kotlinmania.getrandom.cinterop.getrandomSysEspFillRandom as cEspFillRandom
import io.github.kotlinmania.getrandom.cinterop.getrandomSysGetentropy as cGetentropy
import io.github.kotlinmania.getrandom.cinterop.getrandomSysGetrandomSyscall as cGetrandomSyscall
import io.github.kotlinmania.getrandom.cinterop.getrandomSysGrndRandomFlag as cGrndRandomFlag
import io.github.kotlinmania.getrandom.cinterop.getrandomSysHermitReadEntropy as cHermitReadEntropy
import io.github.kotlinmania.getrandom.cinterop.getrandomSysHostKind as cHostKind
import io.github.kotlinmania.getrandom.cinterop.getrandomSysIsRdrandSupported as cIsRdrandSupported
import io.github.kotlinmania.getrandom.cinterop.getrandomSysLastErrno as cLastErrno
import io.github.kotlinmania.getrandom.cinterop.getrandomSysLibcGetrandom as cLibcGetrandom
import io.github.kotlinmania.getrandom.cinterop.getrandomSysMutexAlloc as cMutexAlloc
import io.github.kotlinmania.getrandom.cinterop.getrandomSysMutexLock as cMutexLock
import io.github.kotlinmania.getrandom.cinterop.getrandomSysMutexUnlock as cMutexUnlock
import io.github.kotlinmania.getrandom.cinterop.getrandomSysNetbsdKernArnd as cNetbsdKernArnd
import io.github.kotlinmania.getrandom.cinterop.getrandomSysOpenReadonly as cOpenReadonly
import io.github.kotlinmania.getrandom.cinterop.getrandomSysPollReadReady as cPollReadReady
import io.github.kotlinmania.getrandom.cinterop.getrandomSysRdrand64Step as cRdrand64Step
import io.github.kotlinmania.getrandom.cinterop.getrandomSysReadFd as cReadFd
import io.github.kotlinmania.getrandom.cinterop.getrandomSysRtlGenRandom as cRtlGenRandom
import io.github.kotlinmania.getrandom.cinterop.getrandomSysSetErrno as cSetErrno
import io.github.kotlinmania.getrandom.cinterop.getrandomSysSolidSampleRandomBytes as cSolidSampleRandomBytes
import io.github.kotlinmania.getrandom.cinterop.getrandomSysStrerrorR as cStrerrorR
import io.github.kotlinmania.getrandom.cinterop.getrandomSysUsleep as cUsleep
import io.github.kotlinmania.getrandom.cinterop.getrandomSysVxworksRandABytes as cVxworksRandABytes
import io.github.kotlinmania.getrandom.cinterop.getrandomSysVxworksRandSecure as cVxworksRandSecure
import io.github.kotlinmania.getrandom.cinterop.getrandomSysZxCprngDraw as cZxCprngDraw

internal actual fun getrandomSysHostKind(): Int = cHostKind()

internal actual fun getrandomSysLastErrno(): Int = cLastErrno()

internal actual fun getrandomSysSetErrno(errnum: Int) {
    cSetErrno(errnum)
}

internal actual fun getrandomSysErrnoConstant(kind: Int): Int = cErrnoConstant(kind)

internal actual fun getrandomSysGrndRandomFlag(): UInt = cGrndRandomFlag()

internal actual fun getrandomSysStrerrorR(
    errnum: Int,
    buf: MutPtr,
    buflen: ULong,
): Int = cStrerrorR(errnum, buf.rawAddress.toCPointer<ByteVar>(), buflen)

internal actual fun getrandomSysCCRandomGenerateBytes(
    bytes: MutPtr,
    size: ULong,
): Int = cCCRandomGenerateBytes(bytes.rawAddress.toCPointer<ByteVar>(), size)

internal actual fun getrandomSysGetentropy(
    buf: MutPtr,
    buflen: ULong,
): Int = cGetentropy(buf.rawAddress.toCPointer<ByteVar>(), buflen)

internal actual fun getrandomSysGetrandomSyscall(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long = cGetrandomSyscall(buf.rawAddress.toCPointer<ByteVar>(), buflen, flags)

internal actual fun getrandomSysLibcGetrandom(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long = cLibcGetrandom(buf.rawAddress.toCPointer<ByteVar>(), buflen, flags)

internal actual fun getrandomSysDlsym(symbol: ConstPtr): MutPtr =
    MutPtr(cDlsym(symbol.rawAddress.toCPointer<ByteVar>())?.toLong() ?: 0L)

internal actual fun getrandomSysCallGetrandomFn(
    fnPtr: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long =
    cCallGetrandomFn(
        fnPtr.rawAddress.toCPointer<ByteVar>(),
        buf.rawAddress.toCPointer<ByteVar>(),
        buflen,
        flags,
    )

internal actual fun getrandomSysOpenReadonly(path: ConstPtr): Int =
    cOpenReadonly(path.rawAddress.toCPointer<ByteVar>())

internal actual fun getrandomSysReadFd(
    fd: Int,
    buf: MutPtr,
    count: ULong,
): Long = cReadFd(fd, buf.rawAddress.toCPointer<ByteVar>(), count)

internal actual fun getrandomSysCloseFd(fd: Int): Int = cCloseFd(fd)

internal actual fun getrandomSysPollReadReady(fd: Int): Int = cPollReadReady(fd)

internal actual fun getrandomSysMutexAlloc(): MutPtr =
    MutPtr(cMutexAlloc()?.toLong() ?: 0L)

internal actual fun getrandomSysMutexLock(mutex: MutPtr): Int =
    cMutexLock(mutex.rawAddress.toCPointer<ByteVar>())

internal actual fun getrandomSysMutexUnlock(mutex: MutPtr): Int =
    cMutexUnlock(mutex.rawAddress.toCPointer<ByteVar>())

internal actual fun getrandomSysBCryptGenRandom(
    hAlgorithm: MutPtr,
    pBuffer: MutPtr,
    cbBuffer: UInt,
    dwFlags: UInt,
): UInt =
    cBCryptGenRandom(
        hAlgorithm.rawAddress.toCPointer<ByteVar>(),
        pBuffer.rawAddress.toCPointer<ByteVar>(),
        cbBuffer,
        dwFlags,
    )

internal actual fun getrandomSysRtlGenRandom(
    randomBuffer: MutPtr,
    randomBufferLength: UInt,
): UByte = cRtlGenRandom(randomBuffer.rawAddress.toCPointer<ByteVar>(), randomBufferLength)

internal actual fun getrandomSysNetbsdKernArnd(
    buf: MutPtr,
    buflen: ULong,
): Long = cNetbsdKernArnd(buf.rawAddress.toCPointer<ByteVar>(), buflen)

internal actual fun getrandomSysIsRdrandSupported(): Int = cIsRdrandSupported()

internal actual fun getrandomSysRdrand64Step(outVal: MutPtr): Int =
    cRdrand64Step(outVal.rawAddress.toCPointer<ByteVar>())

internal actual fun getrandomSysZxCprngDraw(
    buf: MutPtr,
    len: ULong,
): Int = cZxCprngDraw(buf.rawAddress.toCPointer<ByteVar>(), len)

internal actual fun getrandomSysVxworksRandSecure(): Int = cVxworksRandSecure()

internal actual fun getrandomSysVxworksRandABytes(
    buf: MutPtr,
    len: Int,
): Int = cVxworksRandABytes(buf.rawAddress.toCPointer<ByteVar>(), len)

internal actual fun getrandomSysUsleep(usec: UInt): Int = cUsleep(usec)

internal actual fun getrandomSysHermitReadEntropy(
    buf: MutPtr,
    len: ULong,
    flags: UInt,
): Long = cHermitReadEntropy(buf.rawAddress.toCPointer<ByteVar>(), len, flags)

internal actual fun getrandomSysSolidSampleRandomBytes(
    buf: MutPtr,
    len: ULong,
): Int = cSolidSampleRandomBytes(buf.rawAddress.toCPointer<ByteVar>(), len)

internal actual fun getrandomSysEspFillRandom(
    buf: MutPtr,
    len: ULong,
): Int = cEspFillRandom(buf.rawAddress.toCPointer<ByteVar>(), len)

internal actual fun getrandomSysWasiRandomGet(
    buf: MutPtr,
    len: ULong,
): UShort = 52u

internal actual fun getrandomSysJsRandomSourceKind(): Int = -7

internal actual fun getrandomSysJsFillBytes(
    buf: MutPtr,
    len: Int,
    sourceKind: Int,
): Int = -7
