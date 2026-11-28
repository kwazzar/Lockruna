package com.kwazzar.lockruna.presentation

import kotlin.random.Random

/**
 * Throwaway credentials for the debug-only "quick account" entry point (dev mode).
 *
 * The generated password is a return value, never stored: the caller hands it to the same
 * `PasswordChanged` intent a typed password uses, so it lives only in the store's draft.
 */
object DevAccount {
    private const val EMAIL_PREFIX = "dev-"
    private const val EMAIL_DOMAIN = "dev.local"
    private const val PASSWORD_LENGTH = 20
    private const val PASSWORD_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*"

    /** A unique email and a password that satisfies `MasterPassword.of`. */
    fun credentials(): Pair<String, String> {
        val random = Random.Default
        val hex = ByteArray(4).let { bytes -> random.nextBytes(bytes); bytes.toHex() }
        val password = (1..PASSWORD_LENGTH)
            .map { PASSWORD_CHARS[random.nextInt(PASSWORD_CHARS.length)] }
            .joinToString("")
        return "$EMAIL_PREFIX$hex@$EMAIL_DOMAIN" to password
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { byte -> ((byte.toInt() and 0xFF) + 0x100).toString(16).substring(1) }
}