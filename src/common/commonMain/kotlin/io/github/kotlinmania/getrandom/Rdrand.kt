// port-lint: source rdrand.rs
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
 * Hardware `RDRAND` backend for 64-bit x86 targets.
 *
 * Performs CPUID vendor and family inspection and an 8-sample self-test before
 * accepting hardware random words.
 */
public object Rdrand {
    private const val RETRY_LIMIT: Int = 10
    internal const val RDRAND_FLAG: UInt = 0x40000000u
    private const val WORD_BYTES: Int = 8
    private val rdrandGood: LazyBool = LazyBool.new()

    /**
     * Fills [dest] with random bytes from the CPU `RDRAND` instruction.
     */
    public fun getrandomInner(dest: ByteArray): GetrandomResult {
        if (dest.isEmpty()) {
            return if (rdrandGood.unsyncInit(::isRdrandGood)) {
                GetrandomResult.Ok
            } else {
                GetrandomResult.Failure(GetrandomError.NO_RDRAND)
            }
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
        if (!rdrandGood.unsyncInit(::isRdrandGood)) {
            return RustResult.Err(GetrandomError.NO_RDRAND)
        }
        return if (rdrandExact(dest) != null) {
            RustResult.Ok(Unit)
        } else {
            RustResult.Err(GetrandomError.FAILED_RDRAND)
        }
    }

    internal fun rdrand(): ULong? {
        val nativeAddr = kmAlloc(WORD_BYTES.toLong(), WORD_BYTES.toLong())
        if (nativeAddr == 0L) {
            return null
        }
        try {
            repeat(RETRY_LIMIT) {
                if (getrandomSysRdrand64Step(MutPtr(nativeAddr)) == 1) {
                    var word = 0uL
                    for (idx in 0 until WORD_BYTES) {
                        val byteVal = ConstPtr(nativeAddr + idx.toLong()).read(PrimitiveLayouts.U8)
                        word = word or (byteVal.toULong() shl (idx * 8))
                    }
                    return word
                }
            }
            return null
        } finally {
            kmDealloc(nativeAddr, WORD_BYTES.toLong(), WORD_BYTES.toLong())
        }
    }

    internal fun selfTest(): Boolean {
        var prev = ULong.MAX_VALUE
        var fails = 0
        repeat(8) {
            val sample = rdrand() ?: return false
            if (sample == prev) {
                fails += 1
            } else {
                prev = sample
            }
        }
        return fails <= 2
    }

    internal fun isRdrandGood(): Boolean {
        if (getrandomSysIsRdrandSupported() == 0) {
            return false
        }
        return selfTest()
    }

    internal fun rdrandExact(dest: MutableList<MaybeUninit<UByte>>): Unit? {
        var offset = 0
        while (offset + WORD_BYTES <= dest.size) {
            val word = rdrand() ?: return null
            val bytes = wordToNeBytes(word)
            val src = Util.sliceAsUninitRust(bytes)
            for (idx in 0 until WORD_BYTES) {
                dest[offset + idx] = src[idx]
            }
            offset += WORD_BYTES
        }
        val remainder = dest.size - offset
        if (remainder > 0) {
            val word = rdrand() ?: return null
            val bytes = wordToNeBytes(word)
            val src = Util.sliceAsUninitRust(bytes.subList(0, remainder))
            for (idx in 0 until remainder) {
                dest[offset + idx] = src[idx]
            }
        }
        return Unit
    }

    private fun wordToNeBytes(word: ULong): List<UByte> =
        List(WORD_BYTES) { idx -> ((word shr (idx * 8)) and 0xFFuL).toUByte() }
}
