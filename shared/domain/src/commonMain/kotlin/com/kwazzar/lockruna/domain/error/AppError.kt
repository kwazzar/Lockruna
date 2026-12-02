package com.kwazzar.lockruna.domain.error

/** Sealed error hierarchy, one branch per context. */
sealed interface AppError {
    data object VaultLocked : AppError

    data object InvalidCredentials : AppError

    data object Unauthorized : AppError

    data object BiometricsUnavailable : AppError

    data object NetworkUnavailable : AppError

    data object ItemCorrupted : AppError

    data object ItemNotFound : AppError

    /** The same Idempotency-Key was reused with a different body. */
    data object IdempotencyConflict : AppError

    /** The email is already registered. */
    data object EmailAlreadyRegistered : AppError

    data object ClipboardUnavailable : AppError

    /** The clipboard holds no text, or nothing that looks like a login. */
    data object ClipboardEmpty : AppError

    /** A recovery key does not decode: wrong word count, unknown word or bad checksum. */
    data class InvalidRecoveryKey(val reason: String) : AppError

    data class InvalidItem(val reason: String) : AppError

    data class WeakKdfParams(val actual: String) : AppError

    data class RateLimited(val retryAfterSeconds: Int) : AppError

    data class WeakMasterPassword(val reason: WeakPasswordReason) : AppError
}

enum class WeakPasswordReason {
    TOO_SHORT,
    TOO_WEAK,
}
