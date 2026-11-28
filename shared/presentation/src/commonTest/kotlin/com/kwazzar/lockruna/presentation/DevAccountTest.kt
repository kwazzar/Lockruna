package com.kwazzar.lockruna.presentation

import com.kwazzar.lockruna.domain.core.Result
import com.kwazzar.lockruna.domain.identity.MasterPassword
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DevAccountTest {

    @Test
    fun `credentials produce an email and a password the domain accepts`() {
        val credentials = DevAccount.credentials()

        assertEquals("dev.local", credentials.email.substringAfterLast('@'))
        assertTrue(MasterPassword.of(credentials.password) is Result.Success)
    }

    @Test
    fun `the password is 20 characters from the allowed alphabet`() {
        val password = DevAccount.credentials().password

        assertEquals(20, password.length)
        assertTrue(
            password.all { it.isLetterOrDigit() || it in "!@#$%^&*" },
            "every character must come from the alphabet the generator draws from",
        )
    }

    @Test
    fun `the password reaches full strength`() {
        val password = DevAccount.credentials().password

        // Digit and symbol presence make the level deterministic; asserting them keeps the
        // score assertion from being a coin flip.
        assertTrue(password.any { it.isDigit() })
        assertTrue(password.any { !it.isLetterOrDigit() })
        assertEquals(4, MasterPassword.strength(password).level)
    }

    @Test
    fun `consecutive credentials are unique so a retry is not a 409`() {
        val first = DevAccount.credentials()
        val second = DevAccount.credentials()

        assertNotEquals(first.email, second.email, "two runs would collide on the same account")
        assertNotEquals(first.password, second.password)
    }
}
