package com.kwazzar.lockruna.data.session

import com.kwazzar.lockruna.data.platform.SecureStorage
import com.kwazzar.lockruna.domain.auth.BiometricPolicyStore

/**
 * The biometric unlock policy.
 *
 * Both values live in the platform's protected storage: five failed attempts cannot be
 * cleared by restarting the app, and the last successful unlock survives a restart so a
 * trusted device keeps unlocking with biometrics until the seven-day window (US-07).
 */
class SecureBiometricPolicyStore(private val storage: SecureStorage) : BiometricPolicyStore {

    override suspend fun failures(): Int = storage.read(FAILURES_KEY)?.decodeToString()?.toIntOrNull() ?: 0

    override suspend fun recordFailure() {
        storage.write(FAILURES_KEY, (failures() + 1).toString().encodeToByteArray())
    }

    override suspend fun resetFailures() {
        storage.write(FAILURES_KEY, "0".encodeToByteArray())
    }

    override suspend fun setLastSuccessfulUnlock(millis: Long) {
        // Best effort: a protected-storage hiccup must not fail an already authenticated
        // unlock. Without the timestamp the gate fails closed and asks for the password.
        runCatching { storage.write(LAST_SUCCESS_KEY, millis.toString().encodeToByteArray()) }
    }

    override suspend fun lastSuccessfulUnlock(): Long? =
        storage.read(LAST_SUCCESS_KEY)?.decodeToString()?.toLongOrNull()

    private companion object {
        const val FAILURES_KEY = "biometric_failures"
        const val LAST_SUCCESS_KEY = "biometric_last_success"
    }
}

/** A store that remembers nothing, for tools and tests that have no platform storage. */
class FixedBiometricPolicyStore : BiometricPolicyStore {
    private var failures = 0
    private var lastSuccess: Long? = null

    override suspend fun failures(): Int = failures

    override suspend fun recordFailure() {
        failures++
    }

    override suspend fun resetFailures() {
        failures = 0
    }

    override suspend fun setLastSuccessfulUnlock(millis: Long) {
        lastSuccess = millis
    }

    override suspend fun lastSuccessfulUnlock(): Long? = lastSuccess
}
