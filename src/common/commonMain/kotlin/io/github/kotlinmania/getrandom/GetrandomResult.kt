package io.github.kotlinmania.getrandom

import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * Result of a [getrandom] call. Either the buffer was filled with
 * cryptographically-secure bytes from the OS-provided RNG, or the call
 * failed with a platform-specific error code.
 */
public sealed class GetrandomResult {
    public data object Ok : GetrandomResult()

    public data class Failure(
        public val error: GetrandomError,
    ) : GetrandomResult()

    public val isOk: Boolean
        get() = this is Ok

    /** Convenience: error message if this is a [Failure], otherwise `null`. */
    public val errorMessage: String?
        get() = (this as? Failure)?.error?.displayMessage

    internal fun toRust(): RustResult<Unit, GetrandomError> =
        when (this) {
            Ok -> RustResult.Ok(Unit)
            is Failure -> RustResult.Err(error)
        }
}

internal fun fromRustResult(result: RustResult<Unit, GetrandomError>): GetrandomResult =
    when (result) {
        is RustResult.Ok -> GetrandomResult.Ok
        is RustResult.Err -> GetrandomResult.Failure(result.errValue())
    }
