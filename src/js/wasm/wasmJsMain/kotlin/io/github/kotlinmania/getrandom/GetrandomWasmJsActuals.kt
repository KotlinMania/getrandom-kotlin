@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.mutptr.write

// Node module resolution uses process.getBuiltinModule / createRequire so webpack browser
// bundles never statically scan bare require('fs') or require('crypto').
@JsFun(
    "() => { if (typeof globalThis.__km_napi_getrandom !== 'undefined') return globalThis.__km_napi_getrandom !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_getrandom = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_getrandom = null; return false; } try { globalThis.__km_napi_getrandom = req('@kotlinmania/getrandom-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['getrandom_native.node', 'build/node-ffi/getrandom_native.node', 'build/node-ffi/release/getrandom_native.node', 'build/node-ffi/debug/getrandom_native.node', 'src/js/node-getrandom/build/Release/getrandom_native.node', 'src/js/node-getrandom/build/Debug/getrandom_native.node', 'src/js/node-getrandom/dist/build/Release/getrandom_native.node', 'src/js/node-getrandom/dist/build/Debug/getrandom_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_getrandom = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_getrandom = null; return false; }",
)
private external fun initGetrandomNapiAddon(): Boolean

@JsFun("() => typeof globalThis !== 'undefined' && globalThis.kmCoreNapiV2 != null")
private external fun wasmIsKmCoreNapiActive(): Boolean

private val getrandomNapiAvailable: Boolean = initGetrandomNapiAddon()

@JsFun("() => globalThis.__km_napi_getrandom.getrandomSysHostKind()")
private external fun wasmHostKind(): Int

@JsFun("() => globalThis.__km_napi_getrandom.getrandomSysLastErrno()")
private external fun wasmLastErrno(): Int

@JsFun("(p0) => { globalThis.__km_napi_getrandom.getrandomSysSetErrno(p0); }")
private external fun wasmSetErrno(p0: Int)

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysErrnoConstant(p0)")
private external fun wasmErrnoConstant(p0: Int): Int

@JsFun("() => globalThis.__km_napi_getrandom.getrandomSysGrndRandomFlag()")
private external fun wasmGrndRandomFlag(): Int

@JsFun("(p0, p1, p2) => globalThis.__km_napi_getrandom.getrandomSysStrerrorR(p0, p1, p2)")
private external fun wasmStrerrorR(
    p0: Int,
    p1: String,
    p2: String,
): Int

@JsFun("(p0, p1) => globalThis.__km_napi_getrandom.getrandomSysCCRandomGenerateBytes(p0, p1)")
private external fun wasmCCRandomGenerateBytes(
    p0: String,
    p1: String,
): Int

@JsFun("(p0, p1) => globalThis.__km_napi_getrandom.getrandomSysGetentropy(p0, p1)")
private external fun wasmGetentropy(
    p0: String,
    p1: String,
): Int

@JsFun("(p0, p1, p2) => globalThis.__km_napi_getrandom.getrandomSysGetrandomSyscall(p0, p1, p2)")
private external fun wasmGetrandomSyscall(
    p0: String,
    p1: String,
    p2: Int,
): String

@JsFun("(p0, p1, p2) => globalThis.__km_napi_getrandom.getrandomSysLibcGetrandom(p0, p1, p2)")
private external fun wasmLibcGetrandom(
    p0: String,
    p1: String,
    p2: Int,
): String

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysDlsym(p0)")
private external fun wasmDlsym(p0: String): String

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_getrandom.getrandomSysCallGetrandomFn(p0, p1, p2, p3)")
private external fun wasmCallGetrandomFn(
    p0: String,
    p1: String,
    p2: String,
    p3: Int,
): String

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysOpenReadonly(p0)")
private external fun wasmOpenReadonly(p0: String): Int

@JsFun("(p0, p1, p2) => globalThis.__km_napi_getrandom.getrandomSysReadFd(p0, p1, p2)")
private external fun wasmReadFd(
    p0: Int,
    p1: String,
    p2: String,
): String

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysCloseFd(p0)")
private external fun wasmCloseFd(p0: Int): Int

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysPollReadReady(p0)")
private external fun wasmPollReadReady(p0: Int): Int

@JsFun("() => globalThis.__km_napi_getrandom.getrandomSysMutexAlloc()")
private external fun wasmMutexAlloc(): String

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysMutexLock(p0)")
private external fun wasmMutexLock(p0: String): Int

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysMutexUnlock(p0)")
private external fun wasmMutexUnlock(p0: String): Int

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_getrandom.getrandomSysBCryptGenRandom(p0, p1, p2, p3)")
private external fun wasmBCryptGenRandom(
    p0: String,
    p1: String,
    p2: Int,
    p3: Int,
): Int

@JsFun("(p0, p1) => globalThis.__km_napi_getrandom.getrandomSysRtlGenRandom(p0, p1)")
private external fun wasmRtlGenRandom(
    p0: String,
    p1: Int,
): Int

@JsFun("(p0, p1) => globalThis.__km_napi_getrandom.getrandomSysNetbsdKernArnd(p0, p1)")
private external fun wasmNetbsdKernArnd(
    p0: String,
    p1: String,
): String

@JsFun("() => globalThis.__km_napi_getrandom.getrandomSysIsRdrandSupported()")
private external fun wasmIsRdrandSupported(): Int

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysRdrand64Step(p0)")
private external fun wasmRdrand64Step(p0: String): Int

@JsFun("(p0, p1) => globalThis.__km_napi_getrandom.getrandomSysZxCprngDraw(p0, p1)")
private external fun wasmZxCprngDraw(
    p0: String,
    p1: String,
): Int

@JsFun("() => globalThis.__km_napi_getrandom.getrandomSysVxworksRandSecure()")
private external fun wasmVxworksRandSecure(): Int

@JsFun("(p0, p1) => globalThis.__km_napi_getrandom.getrandomSysVxworksRandABytes(p0, p1)")
private external fun wasmVxworksRandABytes(
    p0: String,
    p1: Int,
): Int

@JsFun("(p0) => globalThis.__km_napi_getrandom.getrandomSysUsleep(p0)")
private external fun wasmUsleep(p0: Int): Int

@JsFun("(p0, p1, p2) => globalThis.__km_napi_getrandom.getrandomSysHermitReadEntropy(p0, p1, p2)")
private external fun wasmHermitReadEntropy(
    p0: String,
    p1: String,
    p2: Int,
): String

@JsFun("(p0, p1) => globalThis.__km_napi_getrandom.getrandomSysSolidSampleRandomBytes(p0, p1)")
private external fun wasmSolidSampleRandomBytes(
    p0: String,
    p1: String,
): Int

@JsFun("(p0, p1) => globalThis.__km_napi_getrandom.getrandomSysEspFillRandom(p0, p1)")
private external fun wasmEspFillRandom(
    p0: String,
    p1: String,
): Int

@JsFun(
    "() => { var g = typeof globalThis !== 'undefined' ? globalThis : (typeof self !== 'undefined' ? self : (typeof window !== 'undefined' ? window : {})); if (g.crypto && typeof g.crypto === 'object' && typeof g.crypto.getRandomValues === 'function') return 1; var isNode = Boolean(g.process && typeof g.process === 'object' && g.process.versions && typeof g.process.versions === 'object' && typeof g.process.versions.node === 'string'); if (isNode) { var req = null; try { var mod = g.process.getBuiltinModule ? g.process.getBuiltinModule('module') : (g.process.mainModule && g.process.mainModule.constructor); req = (mod && mod.createRequire) ? mod.createRequire((g.process.cwd ? g.process.cwd() : '.') + '/package.json') : (new Function('return typeof require === \"function\" ? require : null'))(); } catch (_) {} if (typeof req !== 'function') return -14; try { var nc = req('crypto'); if (nc && typeof nc.randomFillSync === 'function') { g.__km_getrandom_node_crypto = nc; return 2; } return -12; } catch (_) { return -12; } } if (g.msCrypto && typeof g.msCrypto === 'object' && typeof g.msCrypto.getRandomValues === 'function') return 1; return -7; }",
)
private external fun wasmDetectJsRandomSourceKind(): Int

@JsFun(
    "(n, kind) => { var g = typeof globalThis !== 'undefined' ? globalThis : (typeof self !== 'undefined' ? self : (typeof window !== 'undefined' ? window : {})); var arr = new Uint8Array(n); if (kind === 1) { var c = (g.crypto && typeof g.crypto.getRandomValues === 'function') ? g.crypto : g.msCrypto; if (!c || typeof c.getRandomValues !== 'function') return -7; try { c.getRandomValues(arr); g.__km_getrandom_last_buf = arr; return 0; } catch (_) { return -8; } } if (kind === 2) { var nc = g.__km_getrandom_node_crypto; if (!nc) { try { var mod = g.process && g.process.getBuiltinModule ? g.process.getBuiltinModule('module') : null; var req = (mod && mod.createRequire) ? mod.createRequire((g.process.cwd ? g.process.cwd() : '.') + '/package.json') : (new Function('return typeof require === \"function\" ? require : null'))(); if (!req) return -14; nc = req('crypto'); g.__km_getrandom_node_crypto = nc; } catch (_) { return -12; } } try { nc.randomFillSync(arr); g.__km_getrandom_last_buf = arr; return 0; } catch (_) { return -13; } } return -7; }",
)
private external fun wasmPrepareJsRandomBuffer(
    n: Int,
    kind: Int,
): Int

@JsFun("(idx) => globalThis.__km_getrandom_last_buf[idx]")
private external fun wasmReadPreparedJsRandomByte(idx: Int): Int

private fun isNapiReady(): Boolean = getrandomNapiAvailable && wasmIsKmCoreNapiActive()

internal actual fun getrandomSysHostKind(): Int =
    if (isNapiReady()) wasmHostKind() else 11

internal actual fun getrandomSysLastErrno(): Int =
    if (isNapiReady()) wasmLastErrno() else 38

internal actual fun getrandomSysSetErrno(errnum: Int) {
    if (isNapiReady()) {
        wasmSetErrno(errnum)
    }
}

internal actual fun getrandomSysErrnoConstant(kind: Int): Int =
    if (isNapiReady()) {
        wasmErrnoConstant(kind)
    } else {
        when (kind) {
            1 -> 4
            2 -> 11
            3 -> 38
            4 -> 1
            else -> 0
        }
    }

internal actual fun getrandomSysGrndRandomFlag(): UInt =
    if (isNapiReady()) wasmGrndRandomFlag().toUInt() else 2u

internal actual fun getrandomSysStrerrorR(
    errnum: Int,
    buf: MutPtr,
    buflen: ULong,
): Int = if (isNapiReady()) wasmStrerrorR(errnum, buf.rawAddress.toString(), buflen.toString()) else -1

internal actual fun getrandomSysCCRandomGenerateBytes(
    bytes: MutPtr,
    size: ULong,
): Int = if (isNapiReady()) wasmCCRandomGenerateBytes(bytes.rawAddress.toString(), size.toString()) else -1

internal actual fun getrandomSysGetentropy(
    buf: MutPtr,
    buflen: ULong,
): Int = if (isNapiReady()) wasmGetentropy(buf.rawAddress.toString(), buflen.toString()) else -1

internal actual fun getrandomSysGetrandomSyscall(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long =
    if (isNapiReady()) {
        wasmGetrandomSyscall(buf.rawAddress.toString(), buflen.toString(), flags.toInt()).toLong()
    } else {
        -1L
    }

internal actual fun getrandomSysLibcGetrandom(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long =
    if (isNapiReady()) {
        wasmLibcGetrandom(buf.rawAddress.toString(), buflen.toString(), flags.toInt()).toLong()
    } else {
        -1L
    }

internal actual fun getrandomSysDlsym(symbol: ConstPtr): MutPtr =
    if (isNapiReady()) MutPtr(wasmDlsym(symbol.rawAddress.toString()).toLong()) else MutPtr(0L)

internal actual fun getrandomSysCallGetrandomFn(
    fnPtr: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long =
    if (isNapiReady()) {
        wasmCallGetrandomFn(
            fnPtr.rawAddress.toString(),
            buf.rawAddress.toString(),
            buflen.toString(),
            flags.toInt(),
        ).toLong()
    } else {
        -1L
    }

internal actual fun getrandomSysOpenReadonly(path: ConstPtr): Int =
    if (isNapiReady()) wasmOpenReadonly(path.rawAddress.toString()) else -1

internal actual fun getrandomSysReadFd(
    fd: Int,
    buf: MutPtr,
    count: ULong,
): Long = if (isNapiReady()) wasmReadFd(fd, buf.rawAddress.toString(), count.toString()).toLong() else -1L

internal actual fun getrandomSysCloseFd(fd: Int): Int =
    if (isNapiReady()) wasmCloseFd(fd) else -1

internal actual fun getrandomSysPollReadReady(fd: Int): Int =
    if (isNapiReady()) wasmPollReadReady(fd) else -1

internal actual fun getrandomSysMutexAlloc(): MutPtr =
    if (isNapiReady()) MutPtr(wasmMutexAlloc().toLong()) else MutPtr(1L)

internal actual fun getrandomSysMutexLock(mutex: MutPtr): Int =
    if (isNapiReady()) wasmMutexLock(mutex.rawAddress.toString()) else 0

internal actual fun getrandomSysMutexUnlock(mutex: MutPtr): Int =
    if (isNapiReady()) wasmMutexUnlock(mutex.rawAddress.toString()) else 0

internal actual fun getrandomSysBCryptGenRandom(
    hAlgorithm: MutPtr,
    pBuffer: MutPtr,
    cbBuffer: UInt,
    dwFlags: UInt,
): UInt =
    if (isNapiReady()) {
        wasmBCryptGenRandom(
            hAlgorithm.rawAddress.toString(),
            pBuffer.rawAddress.toString(),
            cbBuffer.toInt(),
            dwFlags.toInt(),
        ).toUInt()
    } else {
        0xC0000001u
    }

internal actual fun getrandomSysRtlGenRandom(
    randomBuffer: MutPtr,
    randomBufferLength: UInt,
): UByte =
    if (isNapiReady()) {
        wasmRtlGenRandom(randomBuffer.rawAddress.toString(), randomBufferLength.toInt()).toUByte()
    } else {
        0u
    }

internal actual fun getrandomSysNetbsdKernArnd(
    buf: MutPtr,
    buflen: ULong,
): Long = if (isNapiReady()) wasmNetbsdKernArnd(buf.rawAddress.toString(), buflen.toString()).toLong() else -1L

internal actual fun getrandomSysIsRdrandSupported(): Int =
    if (isNapiReady()) wasmIsRdrandSupported() else 0

internal actual fun getrandomSysRdrand64Step(outVal: MutPtr): Int =
    if (isNapiReady()) wasmRdrand64Step(outVal.rawAddress.toString()) else 0

internal actual fun getrandomSysZxCprngDraw(
    buf: MutPtr,
    len: ULong,
): Int = if (isNapiReady()) wasmZxCprngDraw(buf.rawAddress.toString(), len.toString()) else -1

internal actual fun getrandomSysVxworksRandSecure(): Int =
    if (isNapiReady()) wasmVxworksRandSecure() else -1

internal actual fun getrandomSysVxworksRandABytes(
    buf: MutPtr,
    len: Int,
): Int = if (isNapiReady()) wasmVxworksRandABytes(buf.rawAddress.toString(), len) else -1

internal actual fun getrandomSysUsleep(usec: UInt): Int =
    if (isNapiReady()) wasmUsleep(usec.toInt()) else 0

internal actual fun getrandomSysHermitReadEntropy(
    buf: MutPtr,
    len: ULong,
    flags: UInt,
): Long =
    if (isNapiReady()) {
        wasmHermitReadEntropy(buf.rawAddress.toString(), len.toString(), flags.toInt()).toLong()
    } else {
        -38L
    }

internal actual fun getrandomSysSolidSampleRandomBytes(
    buf: MutPtr,
    len: ULong,
): Int = if (isNapiReady()) wasmSolidSampleRandomBytes(buf.rawAddress.toString(), len.toString()) else -38

internal actual fun getrandomSysEspFillRandom(
    buf: MutPtr,
    len: ULong,
): Int = if (isNapiReady()) wasmEspFillRandom(buf.rawAddress.toString(), len.toString()) else -1

internal actual fun getrandomSysWasiRandomGet(
    buf: MutPtr,
    len: ULong,
): UShort = 52u

internal actual fun getrandomSysJsRandomSourceKind(): Int = wasmDetectJsRandomSourceKind()

internal actual fun getrandomSysJsFillBytes(
    buf: MutPtr,
    len: Int,
    sourceKind: Int,
): Int {
    val rc = wasmPrepareJsRandomBuffer(len, sourceKind)
    if (rc != 0) {
        return rc
    }
    for (idx in 0 until len) {
        val b = wasmReadPreparedJsRandomByte(idx).toUByte()
        MutPtr(buf.rawAddress + idx.toLong()).write(b, PrimitiveLayouts.U8)
    }
    return 0
}
