@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import java.io.File

internal object GetrandomJniBridge {
    init {
        loadNativeLibrary()
    }

    private fun loadNativeLibrary() {
        val osRaw = System.getProperty("os.name", "").lowercase()
        val archRaw = System.getProperty("os.arch", "").lowercase()
        val hostPlatform =
            when {
                osRaw.contains("win") -> "windows"
                osRaw.contains("mac") || osRaw.contains("darwin") -> "macos"
                else -> "linux"
            }
        val hostArch =
            when {
                archRaw == "aarch64" || archRaw == "arm64" -> "aarch64"
                archRaw == "amd64" || archRaw == "x86_64" -> "x86_64"
                else -> archRaw
            }
        val libFileName =
            when (hostPlatform) {
                "windows" -> "getrandom_jni.dll"
                "macos" -> "libgetrandom_jni.dylib"
                else -> "libgetrandom_jni.so"
            }
        val wantDebug =
            System.getenv("KOTLINMANIA_FFI_DEBUG")?.lowercase() in setOf("1", "true", "yes") ||
                System.getProperty("kotlinmania.ffi.debug", "").lowercase() in setOf("1", "true", "yes")
        val pathSep = System.getProperty("path.separator", ":")
        val libPathProp = System.getProperty("java.library.path", "")
        for (dirEntry in libPathProp.split(pathSep)) {
            if (dirEntry.isEmpty()) continue
            val candidates =
                if (wantDebug) {
                    listOf(File(dirEntry, "debug/$libFileName"), File(dirEntry, libFileName))
                } else {
                    listOf(File(dirEntry, libFileName))
                }
            for (candidate in candidates) {
                if (candidate.isFile) {
                    System.load(candidate.absolutePath)
                    return
                }
            }
        }
        val resourcePaths =
            if (wantDebug) {
                listOf(
                    "io/github/kotlinmania/getrandom/native/$hostPlatform-$hostArch/debug/$libFileName",
                    "io/github/kotlinmania/getrandom/native/$hostPlatform-$hostArch/$libFileName",
                )
            } else {
                listOf("io/github/kotlinmania/getrandom/native/$hostPlatform-$hostArch/$libFileName")
            }
        for (resourcePath in resourcePaths) {
            val stream = GetrandomJniBridge::class.java.classLoader?.getResourceAsStream(resourcePath) ?: continue
            val suffix = "." + libFileName.substringAfterLast('.')
            val extracted = File.createTempFile("getrandom_jni-", suffix)
            extracted.deleteOnExit()
            stream.use { input ->
                extracted.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            System.load(extracted.absolutePath)
            return
        }
        System.loadLibrary("getrandom_jni")
    }

    @JvmStatic
    external fun getrandomSysHostKind(): Int

    @JvmStatic
    external fun getrandomSysLastErrno(): Int

    @JvmStatic
    external fun getrandomSysSetErrno(errnum: Int)

    @JvmStatic
    external fun getrandomSysErrnoConstant(kind: Int): Int

    @JvmStatic
    external fun getrandomSysGrndRandomFlag(): Int

    @JvmStatic
    external fun getrandomSysStrerrorR(
        errnum: Int,
        buf: Long,
        buflen: Long,
    ): Int

    @JvmStatic
    external fun getrandomSysCCRandomGenerateBytes(
        bytes: Long,
        size: Long,
    ): Int

    @JvmStatic
    external fun getrandomSysGetentropy(
        buf: Long,
        buflen: Long,
    ): Int

    @JvmStatic
    external fun getrandomSysGetrandomSyscall(
        buf: Long,
        buflen: Long,
        flags: Int,
    ): Long

    @JvmStatic
    external fun getrandomSysLibcGetrandom(
        buf: Long,
        buflen: Long,
        flags: Int,
    ): Long

    @JvmStatic
    external fun getrandomSysDlsym(symbol: Long): Long

    @JvmStatic
    external fun getrandomSysCallGetrandomFn(
        fnPtr: Long,
        buf: Long,
        buflen: Long,
        flags: Int,
    ): Long

    @JvmStatic
    external fun getrandomSysOpenReadonly(path: Long): Int

    @JvmStatic
    external fun getrandomSysReadFd(
        fd: Int,
        buf: Long,
        count: Long,
    ): Long

    @JvmStatic
    external fun getrandomSysCloseFd(fd: Int): Int

    @JvmStatic
    external fun getrandomSysPollReadReady(fd: Int): Int

    @JvmStatic
    external fun getrandomSysMutexAlloc(): Long

    @JvmStatic
    external fun getrandomSysMutexLock(mutex: Long): Int

    @JvmStatic
    external fun getrandomSysMutexUnlock(mutex: Long): Int

    @JvmStatic
    external fun getrandomSysBCryptGenRandom(
        hAlgorithm: Long,
        pBuffer: Long,
        cbBuffer: Int,
        dwFlags: Int,
    ): Int

    @JvmStatic
    external fun getrandomSysRtlGenRandom(
        randomBuffer: Long,
        randomBufferLength: Int,
    ): Byte

    @JvmStatic
    external fun getrandomSysNetbsdKernArnd(
        buf: Long,
        buflen: Long,
    ): Long

    @JvmStatic
    external fun getrandomSysIsRdrandSupported(): Int

    @JvmStatic
    external fun getrandomSysRdrand64Step(outVal: Long): Int

    @JvmStatic
    external fun getrandomSysZxCprngDraw(
        buf: Long,
        len: Long,
    ): Int

    @JvmStatic
    external fun getrandomSysVxworksRandSecure(): Int

    @JvmStatic
    external fun getrandomSysVxworksRandABytes(
        buf: Long,
        len: Int,
    ): Int

    @JvmStatic
    external fun getrandomSysUsleep(usec: Int): Int

    @JvmStatic
    external fun getrandomSysHermitReadEntropy(
        buf: Long,
        len: Long,
        flags: Int,
    ): Long

    @JvmStatic
    external fun getrandomSysSolidSampleRandomBytes(
        buf: Long,
        len: Long,
    ): Int

    @JvmStatic
    external fun getrandomSysEspFillRandom(
        buf: Long,
        len: Long,
    ): Int
}

internal actual fun getrandomSysHostKind(): Int = GetrandomJniBridge.getrandomSysHostKind()

internal actual fun getrandomSysLastErrno(): Int = GetrandomJniBridge.getrandomSysLastErrno()

internal actual fun getrandomSysSetErrno(errnum: Int) {
    GetrandomJniBridge.getrandomSysSetErrno(errnum)
}

internal actual fun getrandomSysErrnoConstant(kind: Int): Int =
    GetrandomJniBridge.getrandomSysErrnoConstant(kind)

internal actual fun getrandomSysGrndRandomFlag(): UInt =
    GetrandomJniBridge.getrandomSysGrndRandomFlag().toUInt()

internal actual fun getrandomSysStrerrorR(
    errnum: Int,
    buf: MutPtr,
    buflen: ULong,
): Int = GetrandomJniBridge.getrandomSysStrerrorR(errnum, buf.rawAddress, buflen.toLong())

internal actual fun getrandomSysCCRandomGenerateBytes(
    bytes: MutPtr,
    size: ULong,
): Int = GetrandomJniBridge.getrandomSysCCRandomGenerateBytes(bytes.rawAddress, size.toLong())

internal actual fun getrandomSysGetentropy(
    buf: MutPtr,
    buflen: ULong,
): Int = GetrandomJniBridge.getrandomSysGetentropy(buf.rawAddress, buflen.toLong())

internal actual fun getrandomSysGetrandomSyscall(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long = GetrandomJniBridge.getrandomSysGetrandomSyscall(buf.rawAddress, buflen.toLong(), flags.toInt())

internal actual fun getrandomSysLibcGetrandom(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long = GetrandomJniBridge.getrandomSysLibcGetrandom(buf.rawAddress, buflen.toLong(), flags.toInt())

internal actual fun getrandomSysDlsym(symbol: ConstPtr): MutPtr =
    MutPtr(GetrandomJniBridge.getrandomSysDlsym(symbol.rawAddress))

internal actual fun getrandomSysCallGetrandomFn(
    fnPtr: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long =
    GetrandomJniBridge.getrandomSysCallGetrandomFn(
        fnPtr.rawAddress,
        buf.rawAddress,
        buflen.toLong(),
        flags.toInt(),
    )

internal actual fun getrandomSysOpenReadonly(path: ConstPtr): Int =
    GetrandomJniBridge.getrandomSysOpenReadonly(path.rawAddress)

internal actual fun getrandomSysReadFd(
    fd: Int,
    buf: MutPtr,
    count: ULong,
): Long = GetrandomJniBridge.getrandomSysReadFd(fd, buf.rawAddress, count.toLong())

internal actual fun getrandomSysCloseFd(fd: Int): Int =
    GetrandomJniBridge.getrandomSysCloseFd(fd)

internal actual fun getrandomSysPollReadReady(fd: Int): Int =
    GetrandomJniBridge.getrandomSysPollReadReady(fd)

internal actual fun getrandomSysMutexAlloc(): MutPtr =
    MutPtr(GetrandomJniBridge.getrandomSysMutexAlloc())

internal actual fun getrandomSysMutexLock(mutex: MutPtr): Int =
    GetrandomJniBridge.getrandomSysMutexLock(mutex.rawAddress)

internal actual fun getrandomSysMutexUnlock(mutex: MutPtr): Int =
    GetrandomJniBridge.getrandomSysMutexUnlock(mutex.rawAddress)

internal actual fun getrandomSysBCryptGenRandom(
    hAlgorithm: MutPtr,
    pBuffer: MutPtr,
    cbBuffer: UInt,
    dwFlags: UInt,
): UInt =
    GetrandomJniBridge
        .getrandomSysBCryptGenRandom(
            hAlgorithm.rawAddress,
            pBuffer.rawAddress,
            cbBuffer.toInt(),
            dwFlags.toInt(),
        ).toUInt()

internal actual fun getrandomSysRtlGenRandom(
    randomBuffer: MutPtr,
    randomBufferLength: UInt,
): UByte =
    GetrandomJniBridge
        .getrandomSysRtlGenRandom(randomBuffer.rawAddress, randomBufferLength.toInt())
        .toUByte()

internal actual fun getrandomSysNetbsdKernArnd(
    buf: MutPtr,
    buflen: ULong,
): Long = GetrandomJniBridge.getrandomSysNetbsdKernArnd(buf.rawAddress, buflen.toLong())

internal actual fun getrandomSysIsRdrandSupported(): Int =
    GetrandomJniBridge.getrandomSysIsRdrandSupported()

internal actual fun getrandomSysRdrand64Step(outVal: MutPtr): Int =
    GetrandomJniBridge.getrandomSysRdrand64Step(outVal.rawAddress)

internal actual fun getrandomSysZxCprngDraw(
    buf: MutPtr,
    len: ULong,
): Int = GetrandomJniBridge.getrandomSysZxCprngDraw(buf.rawAddress, len.toLong())

internal actual fun getrandomSysVxworksRandSecure(): Int =
    GetrandomJniBridge.getrandomSysVxworksRandSecure()

internal actual fun getrandomSysVxworksRandABytes(
    buf: MutPtr,
    len: Int,
): Int = GetrandomJniBridge.getrandomSysVxworksRandABytes(buf.rawAddress, len)

internal actual fun getrandomSysUsleep(usec: UInt): Int =
    GetrandomJniBridge.getrandomSysUsleep(usec.toInt())

internal actual fun getrandomSysHermitReadEntropy(
    buf: MutPtr,
    len: ULong,
    flags: UInt,
): Long = GetrandomJniBridge.getrandomSysHermitReadEntropy(buf.rawAddress, len.toLong(), flags.toInt())

internal actual fun getrandomSysSolidSampleRandomBytes(
    buf: MutPtr,
    len: ULong,
): Int = GetrandomJniBridge.getrandomSysSolidSampleRandomBytes(buf.rawAddress, len.toLong())

internal actual fun getrandomSysEspFillRandom(
    buf: MutPtr,
    len: ULong,
): Int = GetrandomJniBridge.getrandomSysEspFillRandom(buf.rawAddress, len.toLong())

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
