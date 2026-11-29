// port-lint: source custom.rs
package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU32Inner
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZero
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Custom random number generator registration interface for unsupported targets.
 *
 * Mirrors upstream `custom.rs`. Zero-initializes the destination slice before
 * invoking the registered custom RNG callback.
 */
public object Custom {
    private var customRngHandler: ((ByteArray) -> GetrandomResult)? = null

    /**
     * Registers a custom handler invoked on unsupported targets.
     */
    public fun registerCustomGetrandom(handler: (ByteArray) -> GetrandomResult) {
        customRngHandler = handler
    }

    internal fun clearCustomGetrandom() {
        customRngHandler = null
    }

    /**
     * Executes the registered custom random generator after zero-initializing [dest].
     */
    public fun getrandomInner(dest: ByteArray): GetrandomResult {
        val uninit = Util.sliceAsUninitMutRust(dest)
        return when (val res = getrandomInnerRust(uninit)) {
            is RustResult.Ok -> {
                Util.writeInitializedBytes(uninit, dest)
                GetrandomResult.Ok
            }
            is RustResult.Err -> GetrandomResult.Failure(res.errValue())
        }
    }

    internal fun getrandomInnerRust(
        dest: MutableList<MaybeUninit<UByte>>,
    ): RustResult<Unit, GetrandomError> {
        val zeroed = Util.uninitSliceFillZeroRust(dest)
        val buffer = ByteArray(zeroed.size) { idx -> zeroed[idx].toByte() }
        val retCode: UInt =
            when (val handler = customRngHandler) {
                null -> GetrandomError.UNSUPPORTED.code
                else -> {
                    when (val outcome = handler(buffer)) {
                        GetrandomResult.Ok -> {
                            for (idx in buffer.indices) {
                                dest[idx] = MaybeUninit.new(buffer[idx].toUByte(), PrimitiveLayouts.U8)
                            }
                            0u
                        }
                        is GetrandomResult.Failure -> {
                            if (outcome.error.code == 0u) {
                                GetrandomError.UNEXPECTED.code
                            } else {
                                outcome.error.code
                            }
                        }
                    }
                }
            }
        val nonZero = NonZero.new<NonZeroU32Inner, UInt>(retCode)
        return if (nonZero == null) {
            RustResult.Ok(Unit)
        } else {
            RustResult.Err(GetrandomError.fromNonZero(nonZero))
        }
    }
}
