// port-lint: source error_impls.rs
package io.github.kotlinmania.getrandom

/**
 * Standard error conversions and integrations for [GetrandomError].
 *
 * Mirrors upstream error trait and I/O error conversion helpers.
 */
public object ErrorImpls {
    /**
     * Converts a [GetrandomError] to a descriptive string for standard logging.
     */
    public fun toStandardMessage(error: GetrandomError): String =
        error.displayMessage

    /**
     * Checks whether the error corresponds to a raw OS error code.
     */
    public fun hasRawOsError(error: GetrandomError): Boolean =
        error.rawOsError != null

    internal fun from(err: Error): GetrandomError =
        when (val errno = err.rawOsError()) {
            null -> err.toGetrandomError()
            else -> GetrandomError.from(errno.toUInt())
        }
}
