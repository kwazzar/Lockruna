package com.kwazzar.lockruna.data.platform

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertNull

/**
 * Runs only where the host can access the Keychain. Without the `keychain-access-groups`
 * entitlement SecItemCopyMatching takes the kSecUseOperationPrompt path and the process
 * dies with SIGSEGV instead of returning an error, so the probe gates the case.
 */
class IosBiometricVaultTest {

    @Suppress("SwallowedException")
    private suspend fun keychainAvailable(): Boolean = try {
        val storage = KeychainSecureStorage()
        storage.write("lockruna.test.probe", byteArrayOf(1))
        storage.delete("lockruna.test.probe")
        true
    } catch (e: Exception) {
        false
    }

    @Test
    fun `loading a missing key before biometric authentication does not crash`() = runTest {
        if (!keychainAvailable()) return@runTest

        val vault = IosBiometricVault(InMemorySecureStorage())
        vault.clear()

        // The Settings screen probes this path on every load, before any LAContext exists.
        assertNull(vault.loadVaultKey())
    }
}
