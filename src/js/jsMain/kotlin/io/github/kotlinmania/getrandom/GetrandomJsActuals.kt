@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.mutptr.write

// Node module resolution uses process.getBuiltinModule / createRequire so webpack browser
// bundles never statically scan bare require('fs') or require('crypto').
private val getrandomNapiAddon: dynamic =
    js(
        "(function() { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_getrandom !== 'undefined') return globalThis.__km_napi_getrandom; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/getrandom-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_getrandom = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['getrandom_native.node', 'build/node-ffi/getrandom_native.node', 'build/node-ffi/release/getrandom_native.node', 'build/node-ffi/debug/getrandom_native.node', 'src/js/node-getrandom/build/Release/getrandom_native.node', 'src/js/node-getrandom/build/Debug/getrandom_native.node', 'src/js/node-getrandom/dist/build/Release/getrandom_native.node', 'src/js/node-getrandom/dist/build/Debug/getrandom_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_getrandom = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_getrandom = null; return null; })()",
    )

private val kmCoreProbeCompleted: Boolean by lazy {
    val probe = kmAlloc(1L, 1L)
    if (probe != 0L) {
        kmDealloc(probe, 1L, 1L)
    }
    true
}

private fun isKmCoreNapiActive(): Boolean {
    if (!kmCoreProbeCompleted) {
        return false
    }
    return js("Boolean(typeof globalThis !== 'undefined' && globalThis.kmCoreNapiV2 != null)") as Boolean
}

private fun detectJsRandomSourceKind(): Int =
    js(
        "(function() { var g = typeof globalThis !== 'undefined' ? globalThis : (typeof self !== 'undefined' ? self : (typeof window !== 'undefined' ? window : {})); if (g.crypto && typeof g.crypto === 'object' && typeof g.crypto.getRandomValues === 'function') return 1; var isNode = Boolean(g.process && typeof g.process === 'object' && g.process.versions && typeof g.process.versions === 'object' && typeof g.process.versions.node === 'string'); if (isNode) { var req = null; try { var mod = g.process.getBuiltinModule ? g.process.getBuiltinModule('module') : (g.process.mainModule && g.process.mainModule.constructor); req = (mod && mod.createRequire) ? mod.createRequire((g.process.cwd ? g.process.cwd() : '.') + '/package.json') : (new Function('return typeof require === \"function\" ? require : null'))(); } catch (_) {} if (typeof req !== 'function') return -14; try { var nc = req('crypto'); if (nc && typeof nc.randomFillSync === 'function') { g.__km_getrandom_node_crypto = nc; return 2; } return -12; } catch (_) { return -12; } } if (g.msCrypto && typeof g.msCrypto === 'object' && typeof g.msCrypto.getRandomValues === 'function') return 1; return -7; })()",
    ) as Int

private fun fillJsUint8Array(
    len: Int,
    sourceKind: Int,
): dynamic =
    js(
        "(function(n, kind) { var g = typeof globalThis !== 'undefined' ? globalThis : (typeof self !== 'undefined' ? self : (typeof window !== 'undefined' ? window : {})); var arr = new Uint8Array(n); if (kind === 1) { var c = (g.crypto && typeof g.crypto.getRandomValues === 'function') ? g.crypto : g.msCrypto; if (!c || typeof c.getRandomValues !== 'function') return -7; try { c.getRandomValues(arr); return arr; } catch (_) { return -8; } } if (kind === 2) { var nc = g.__km_getrandom_node_crypto; if (!nc) { try { var mod = g.process && g.process.getBuiltinModule ? g.process.getBuiltinModule('module') : null; var req = (mod && mod.createRequire) ? mod.createRequire((g.process.cwd ? g.process.cwd() : '.') + '/package.json') : (new Function('return typeof require === \"function\" ? require : null'))(); if (!req) return -14; nc = req('crypto'); g.__km_getrandom_node_crypto = nc; } catch (_) { return -12; } } try { nc.randomFillSync(arr); return arr; } catch (_) { return -13; } } return -7; })(len, sourceKind)",
    )

internal actual fun getrandomSysHostKind(): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysHostKind() as Int
    } else {
        11
    }

internal actual fun getrandomSysLastErrno(): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysLastErrno() as Int
    } else {
        38
    }

internal actual fun getrandomSysSetErrno(errnum: Int) {
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysSetErrno(errnum)
    }
}

internal actual fun getrandomSysErrnoConstant(kind: Int): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysErrnoConstant(kind) as Int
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
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (getrandomNapiAddon.getrandomSysGrndRandomFlag() as Int).toUInt()
    } else {
        2u
    }

internal actual fun getrandomSysStrerrorR(
    errnum: Int,
    buf: MutPtr,
    buflen: ULong,
): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysStrerrorR(
            errnum,
            buf.rawAddress.toString(),
            buflen.toString(),
        ) as Int
    } else {
        -1
    }

internal actual fun getrandomSysCCRandomGenerateBytes(
    bytes: MutPtr,
    size: ULong,
): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysCCRandomGenerateBytes(
            bytes.rawAddress.toString(),
            size.toString(),
        ) as Int
    } else {
        -1
    }

internal actual fun getrandomSysGetentropy(
    buf: MutPtr,
    buflen: ULong,
): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysGetentropy(
            buf.rawAddress.toString(),
            buflen.toString(),
        ) as Int
    } else {
        -1
    }

internal actual fun getrandomSysGetrandomSyscall(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (
            getrandomNapiAddon.getrandomSysGetrandomSyscall(
                buf.rawAddress.toString(),
                buflen.toString(),
                flags.toInt(),
            ) as String
        ).toLong()
    } else {
        -1L
    }

internal actual fun getrandomSysLibcGetrandom(
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (
            getrandomNapiAddon.getrandomSysLibcGetrandom(
                buf.rawAddress.toString(),
                buflen.toString(),
                flags.toInt(),
            ) as String
        ).toLong()
    } else {
        -1L
    }

internal actual fun getrandomSysDlsym(symbol: ConstPtr): MutPtr =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        MutPtr((getrandomNapiAddon.getrandomSysDlsym(symbol.rawAddress.toString()) as String).toLong())
    } else {
        MutPtr(0L)
    }

internal actual fun getrandomSysCallGetrandomFn(
    fnPtr: MutPtr,
    buf: MutPtr,
    buflen: ULong,
    flags: UInt,
): Long =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (
            getrandomNapiAddon.getrandomSysCallGetrandomFn(
                fnPtr.rawAddress.toString(),
                buf.rawAddress.toString(),
                buflen.toString(),
                flags.toInt(),
            ) as String
        ).toLong()
    } else {
        -1L
    }

internal actual fun getrandomSysOpenReadonly(path: ConstPtr): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysOpenReadonly(path.rawAddress.toString()) as Int
    } else {
        -1
    }

internal actual fun getrandomSysReadFd(
    fd: Int,
    buf: MutPtr,
    count: ULong,
): Long =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (
            getrandomNapiAddon.getrandomSysReadFd(
                fd,
                buf.rawAddress.toString(),
                count.toString(),
            ) as String
        ).toLong()
    } else {
        -1L
    }

internal actual fun getrandomSysCloseFd(fd: Int): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysCloseFd(fd) as Int
    } else {
        -1
    }

internal actual fun getrandomSysPollReadReady(fd: Int): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysPollReadReady(fd) as Int
    } else {
        -1
    }

internal actual fun getrandomSysMutexAlloc(): MutPtr =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        MutPtr((getrandomNapiAddon.getrandomSysMutexAlloc() as String).toLong())
    } else {
        MutPtr(1L)
    }

internal actual fun getrandomSysMutexLock(mutex: MutPtr): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysMutexLock(mutex.rawAddress.toString()) as Int
    } else {
        0
    }

internal actual fun getrandomSysMutexUnlock(mutex: MutPtr): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysMutexUnlock(mutex.rawAddress.toString()) as Int
    } else {
        0
    }

internal actual fun getrandomSysBCryptGenRandom(
    hAlgorithm: MutPtr,
    pBuffer: MutPtr,
    cbBuffer: UInt,
    dwFlags: UInt,
): UInt =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (
            getrandomNapiAddon.getrandomSysBCryptGenRandom(
                hAlgorithm.rawAddress.toString(),
                pBuffer.rawAddress.toString(),
                cbBuffer.toInt(),
                dwFlags.toInt(),
            ) as Int
        ).toUInt()
    } else {
        0xC0000001u
    }

internal actual fun getrandomSysRtlGenRandom(
    randomBuffer: MutPtr,
    randomBufferLength: UInt,
): UByte =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (
            getrandomNapiAddon.getrandomSysRtlGenRandom(
                randomBuffer.rawAddress.toString(),
                randomBufferLength.toInt(),
            ) as Int
        ).toUByte()
    } else {
        0u
    }

internal actual fun getrandomSysNetbsdKernArnd(
    buf: MutPtr,
    buflen: ULong,
): Long =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (
            getrandomNapiAddon.getrandomSysNetbsdKernArnd(
                buf.rawAddress.toString(),
                buflen.toString(),
            ) as String
        ).toLong()
    } else {
        -1L
    }

internal actual fun getrandomSysIsRdrandSupported(): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysIsRdrandSupported() as Int
    } else {
        0
    }

internal actual fun getrandomSysRdrand64Step(outVal: MutPtr): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysRdrand64Step(outVal.rawAddress.toString()) as Int
    } else {
        0
    }

internal actual fun getrandomSysZxCprngDraw(
    buf: MutPtr,
    len: ULong,
): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysZxCprngDraw(buf.rawAddress.toString(), len.toString()) as Int
    } else {
        -1
    }

internal actual fun getrandomSysVxworksRandSecure(): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysVxworksRandSecure() as Int
    } else {
        -1
    }

internal actual fun getrandomSysVxworksRandABytes(
    buf: MutPtr,
    len: Int,
): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysVxworksRandABytes(buf.rawAddress.toString(), len) as Int
    } else {
        -1
    }

internal actual fun getrandomSysUsleep(usec: UInt): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysUsleep(usec.toInt()) as Int
    } else {
        0
    }

internal actual fun getrandomSysHermitReadEntropy(
    buf: MutPtr,
    len: ULong,
    flags: UInt,
): Long =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        (
            getrandomNapiAddon.getrandomSysHermitReadEntropy(
                buf.rawAddress.toString(),
                len.toString(),
                flags.toInt(),
            ) as String
        ).toLong()
    } else {
        -38L
    }

internal actual fun getrandomSysSolidSampleRandomBytes(
    buf: MutPtr,
    len: ULong,
): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysSolidSampleRandomBytes(
            buf.rawAddress.toString(),
            len.toString(),
        ) as Int
    } else {
        -38
    }

internal actual fun getrandomSysEspFillRandom(
    buf: MutPtr,
    len: ULong,
): Int =
    if (getrandomNapiAddon != null && isKmCoreNapiActive()) {
        getrandomNapiAddon.getrandomSysEspFillRandom(
            buf.rawAddress.toString(),
            len.toString(),
        ) as Int
    } else {
        -1
    }

internal actual fun getrandomSysWasiRandomGet(
    buf: MutPtr,
    len: ULong,
): UShort = 52u

internal actual fun getrandomSysJsRandomSourceKind(): Int = detectJsRandomSourceKind()

internal actual fun getrandomSysJsFillBytes(
    buf: MutPtr,
    len: Int,
    sourceKind: Int,
): Int {
    val filled = fillJsUint8Array(len, sourceKind)
    if (js("typeof filled === 'number'") as Boolean) {
        return filled as Int
    }
    for (idx in 0 until len) {
        val b = (filled[idx] as Int).toUByte()
        MutPtr(buf.rawAddress + idx.toLong()).write(b, PrimitiveLayouts.U8)
    }
    return 0
}
