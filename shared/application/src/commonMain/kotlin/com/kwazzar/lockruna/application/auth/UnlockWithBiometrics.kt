package com.kwazzar.lockruna.application.auth

import com.kwazzar.lockruna.domain.auth.BiometricPolicyStore
import com.kwazzar.lockruna.domain.core.Result
import com.kwazzar.lockruna.domain.error.AppError
import com.kwazzar.lockruna.domain.session.BiometricGate
import com.kwazzar.lockruna.domain.session.Clock
import com.kwazzar.lockruna.domain.session.SecureKeyStore
import com.kwazzar.lockruna.domain.session.VaultSession

class UnlockWithBiometrics(
    private val biometricGate: BiometricGate,
    private val secureKeyStore: SecureKeyStore,
    private val biometricPolicyStore: BiometricPolicyStore,
    private val session: VaultSession,
    private val clock: Clock,
) {
    private companion object {
        private const val MAX_BIOMETRIC_FAILURES = 5
        private const val SEVEN_DAYS_MS = 7L * 24 * 60 * 60 * 1000
    }

    suspend operator fun invoke(reason: String): Result<Unit, AppError> {
        // Gates 1 & 2: Check failure count and 7-day gate
        val failures = biometricPolicyStore.failures()
        val lastSuccess = biometricPolicyStore.lastSuccessfulUnlock()
        val now = clock.nowMillis()
        val expired = lastSuccess == null || now < lastSuccess || now - lastSuccess > SEVEN_DAYS_MS
        if (failures >= MAX_BIOMETRIC_FAILURES || expired) {
            return Result.Failure(AppError.InvalidCredentials)
        }

        // Gate 3: Biometric authentication
        val authenticated = biometricGate.authenticate(reason)
        if (!authenticated) {
            biometricPolicyStore.recordFailure()
            return Result.Failure(AppError.InvalidCredentials)
        }

        // Gate 4: Load vault key from secure store
        val vaultKey = secureKeyStore.loadVaultKey()
            ?: return Result.Failure(AppError.Unauthorized)

        // Success: reset failures, update last success, unlock session
        biometricPolicyStore.resetFailures()
        biometricPolicyStore.setLastSuccessfulUnlock(now)
        session.unlock(vaultKey)

        return Result.Success(Unit)
    }
}
