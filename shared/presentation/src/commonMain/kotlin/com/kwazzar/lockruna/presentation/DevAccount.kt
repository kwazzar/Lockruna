package com.kwazzar.lockruna.presentation

import kotlin.random.Random

/** Throwaway account for the debug-only quick-account entry point. A data class so the Swift
 *  bridge maps the fields as plain `String`s rather than optional `NSString`s. */
data class DevCredentials(val email: String, val password: String)

/**
 * Throwaway credentials for the debug-only "quick account" entry point (dev mode).
 *
 * shortcut: kotlin.random.Random is not a CSPRNG. Fine for a throwaway debug account whose
 * server is the developer's own, but do not reuse this for anything real.
 *
 * The generated password is a return value, never stored: the caller hands it to the same
 * `PasswordChanged` intent a typed password uses, so it lives only in the store's draft.
 */
object DevAccount {
    private const val EMAIL_PREFIX = "dev-"
    private const val EMAIL_DOMAIN = "dev.local"
    private const val PASSWORD_LENGTH = 20
    private const val PASSWORD_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"
    private const val HEX_RADIX = 16
    private const val HEX_WIDTH = 2
    private const val HEX_PAD_CHAR = '0'
    private const val BYTE_MASK = 0xFF

    /** A unique email and a password that satisfies `MasterPassword.of`. */
    fun credentials(): DevCredentials = DevCredentials(nextEmail(), nextPassword())

    private fun nextEmail(): String {
        val bytes = ByteArray(4).also { Random.Default.nextBytes(it) }
        return "$EMAIL_PREFIX${bytes.toHex()}@$EMAIL_DOMAIN"
    }

    private fun nextPassword(): String = (1..PASSWORD_LENGTH)
        .map { PASSWORD_CHARS[Random.Default.nextInt(PASSWORD_CHARS.length)] }
        .joinToString("")

    private fun ByteArray.toHex(): String =
        joinToString("") { byte -> (byte.toInt() and BYTE_MASK).toString(HEX_RADIX).padStart(HEX_WIDTH, HEX_PAD_CHAR) }
}
