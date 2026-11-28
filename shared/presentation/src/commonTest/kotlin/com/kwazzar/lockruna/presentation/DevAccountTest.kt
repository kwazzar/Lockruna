package com.kwazzar.lockruna.presentation

import com.kwazzar.lockruna.domain.identity.MasterPassword
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DevAccountTest {

    @Test
    fun `credentials produce an email and a password the domain accepts`() {
        val (email, password) = DevAccount.credentials()

        assertEquals(
            "dev.local",
            email.substringAfterLast('@'),
            "the domain must be one the local server accepts as a throwaway address",
        )
        assertTrue(MasterPassword.of(password) is com.kwazzar.lockruna.domain.core.Result.Success)
    }

    @Test
    fun `consecutive credentials are unique so a retry is not a 409`() {
        val first = DevAccount.credentials()
        val second = DevAccount.credentials()

        assertNotEquals(first.email, second.email, "two runs would collide on the same account")
        assertNotEquals(first.password, second.password)
    }

    @Test
    fun `the password reaches full strength`() {
        val password = DevAccount.credentials().password

        assertEquals(4, MasterPassword.strength(password).level)
    }
}
