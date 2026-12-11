// port-lint: source getrandom.rs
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
 * Implementation using `getrandom(2)` libc wrapper (`flags = 0`).
 *
 * Mirrors upstream `getrandom.rs` for FreeBSD, DragonFly, illumos, and Hurd.
 */
public object GetrandomMod {
    /**
     * Fills [dest] with random bytes via `getrandom(2)`.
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
    ): RustResult<Unit, GetrandomError> =
        UtilLibc.sysFillExactRust(dest) { buf ->
            val byteLen = buf.size.toLong()
            val nativeAddr = kmAlloc(byteLen, 1L)
            if (nativeAddr == 0L) {
                getrandomSysSetErrno(getrandomSysErrnoConstant(2))
                -1L
            } else {
                try {
                    val written = getrandomSysLibcGetrandom(MutPtr(nativeAddr), byteLen.toULong(), 0u)
                    if (written > 0L) {
                        val limit = minOf(written.toInt(), buf.size)
                        for (idx in 0 until limit) {
                            val b = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                            buf[idx].write(b)
                        }
                    }
                    written
                } finally {
                    kmDealloc(nativeAddr, byteLen, 1L)
                }
            }
        }
}
