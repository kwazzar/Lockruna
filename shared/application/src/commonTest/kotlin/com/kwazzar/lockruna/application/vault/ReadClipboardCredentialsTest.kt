package com.kwazzar.lockruna.application.vault

import com.kwazzar.lockruna.domain.core.Result
import com.kwazzar.lockruna.domain.error.AppError
import com.kwazzar.lockruna.domain.vault.Clipboard
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ReadClipboardCredentialsTest {

    @Test
    fun `labelled lines fill every field`() {
        val parsed = parseClipboardCredentials(
            "Login: alice@example.com\nPassword: s3cret\nURL: https://example.com/login",
        )

        assertEquals("example.com", parsed?.title)
        assertEquals("alice@example.com", parsed?.username)
        assertEquals("s3cret", parsed?.secret)
        assertEquals("https://example.com/login", parsed?.url)
    }

    @Test
    fun `user colon password fills both fields`() {
        val parsed = parseClipboardCredentials("alice:s3cret")

        assertEquals("alice", parsed?.username)
        assertEquals("s3cret", parsed?.secret)
    }

    @Test
    fun `two plain lines are username and secret`() {
        val parsed = parseClipboardCredentials("alice\ns3cret")

        assertEquals("alice", parsed?.username)
        assertEquals("s3cret", parsed?.secret)
    }

    @Test
    fun `a bare URL gets a scheme and a host title`() {
        val parsed = parseClipboardCredentials("www.example.com/login")

        assertEquals("example.com", parsed?.title)
        assertEquals("https://www.example.com/login", parsed?.url)
    }

    @Test
    fun `a single password line fills only the secret`() {
        val parsed = parseClipboardCredentials("s3cret")

        assertEquals("", parsed?.username)
        assertEquals("s3cret", parsed?.secret)
    }

    @Test
    fun `text without fields is refused`() {
        assertNull(parseClipboardCredentials("  \n "))
    }

    @Test
    fun `an empty clipboard is a visible error`() = runTest {
        val result = ReadClipboardCredentials(EmptyClipboard()).invoke()

        val failure = assertIs<Result.Failure<AppError>>(result)
        assertIs<AppError.ClipboardEmpty>(failure.error)
    }

    private class EmptyClipboard : Clipboard {
        override suspend fun copySecret(value: String): Result<Unit, AppError> = Result.Success(Unit)

        override suspend fun readText(): Result<String, AppError> = Result.Failure(AppError.ClipboardEmpty)
    }
}
