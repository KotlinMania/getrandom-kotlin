// port-lint: source js.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Implementation for JavaScript and WebAssembly environments based on Web
 * Crypto (`crypto.getRandomValues`) and Node.js (`crypto.randomFillSync`).
 */
public object Js {
    /** Temporary buffer chunk size used with WebCrypto `getRandomValues`. */
    public const val WEB_CRYPTO_BUFFER_SIZE: Int = 256

    private const val NODE_MAX_BUFFER_SIZE: Int = (1 shl 31) - 1

    private var cachedSource: RustResult<RngSource, GetrandomError>? = null

    /**
     * Fills [dest] with random bytes using WebCrypto or Node.js crypto.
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
        if (dest.isEmpty()) {
            return RustResult.Ok(Unit)
        }
        val initRes = cachedSource ?: getrandomInit().also { cachedSource = it }
        val source =
            when (initRes) {
                is RustResult.Ok -> initRes.okValue()
                is RustResult.Err -> return RustResult.Err(initRes.errValue())
            }
        return when (source) {
            RngSource.Node -> fillChunks(dest, NODE_MAX_BUFFER_SIZE, sourceKind = 2)
            is RngSource.Web -> fillChunks(dest, source.bufferSize, sourceKind = 1)
        }
    }

    internal fun getrandomInit(): RustResult<RngSource, GetrandomError> =
        when (val kind = getrandomSysJsRandomSourceKind()) {
            1 -> RustResult.Ok(RngSource.Web(WEB_CRYPTO_BUFFER_SIZE))
            2 -> RustResult.Ok(RngSource.Node)
            else -> RustResult.Err(mapJsStatusError(kind))
        }

    internal fun isNode(): Boolean = getrandomSysJsRandomSourceKind() == 2

    private fun fillChunks(
        dest: MutableList<MaybeUninit<UByte>>,
        maxChunkSize: Int,
        sourceKind: Int,
    ): RustResult<Unit, GetrandomError> {
        val allocLen = minOf(dest.size, maxChunkSize).toLong()
        val nativeAddr = kmAlloc(allocLen, 1L)
        if (nativeAddr == 0L) {
            return RustResult.Err(GetrandomError.UNEXPECTED)
        }
        try {
            var offset = 0
            while (offset < dest.size) {
                val chunkLen = minOf(maxChunkSize, dest.size - offset)
                val status = getrandomSysJsFillBytes(MutPtr(nativeAddr), chunkLen, sourceKind)
                if (status != 0) {
                    return RustResult.Err(mapJsStatusError(status))
                }
                for (idx in 0 until chunkLen) {
                    val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                    dest[offset + idx].write(b)
                }
                offset += chunkLen
            }
            return RustResult.Ok(Unit)
        } finally {
            kmDealloc(nativeAddr, allocLen, 1L)
        }
    }

    private fun mapJsStatusError(status: Int): GetrandomError =
        when (status) {
            -7 -> GetrandomError.WEB_CRYPTO
            -8 -> GetrandomError.WEB_GET_RANDOM_VALUES
            -12 -> GetrandomError.NODE_CRYPTO
            -13 -> GetrandomError.NODE_RANDOM_FILL_SYNC
            -14 -> GetrandomError.NODE_ES_MODULE
            else -> GetrandomError.UNEXPECTED
        }
}

internal sealed class RngSource {
    data object Node : RngSource()

    data class Web(
        val bufferSize: Int,
    ) : RngSource()
}
