package com.kwazzar.lockruna.server.identity.infrastructure

import com.kwazzar.lockruna.server.identity.domain.DeviceRecord
import com.kwazzar.lockruna.server.identity.domain.UserRecord
import com.kwazzar.lockruna.server.support.PostgresTest
import kotlinx.coroutines.runBlocking
import java.time.Instant
import java.util.UUID
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ExposedDeviceRepositoryTest {
    private val devices = ExposedDeviceRepository(PostgresTest.transactions)
    private val users = ExposedUserRepository(PostgresTest.transactions)

    @BeforeTest
    fun setUp() {
        PostgresTest.migrate()
        PostgresTest.reset()
    }

    @Test
    fun `a blank or malformed device id is not a device`() = runBlocking {
        // A client that no longer knows its device sends "" (DeviceIdentity.toDto):
        // the login path must fall back to a new device instead of failing with a 500.
        val userId = users.create(userRecord()).id

        assertNull(devices.findById(userId, ""))
        assertNull(devices.findById(userId, "not-a-uuid"))
    }

    @Test
    fun `finds a created device by id`() = runBlocking {
        val userId = users.create(userRecord()).id
        val created = devices.create(
            DeviceRecord(
                id = UUID.randomUUID().toString(),
                userId = userId,
                name = "iPhone 17",
                platform = "ios",
                createdAt = Instant.now(),
                lastSeen = Instant.now(),
                revokedAt = null,
            ),
        )

        val found = devices.findById(userId, created.id)

        assertNotNull(found)
        assertEquals(created.id, found.id)
    }

    private fun userRecord() = UserRecord(
        id = UUID.randomUUID().toString(),
        email = "user@example.com",
        authHash = ByteArray(32) { 0x01 },
        recoveryAuthHash = ByteArray(32) { 0x02 },
        kdfSalt = ByteArray(16) { 0x03 },
        kdfParams = """{"alg":"argon2id","m":65536,"t":3,"p":1}""",
        wrappedVaultKey = ByteArray(32) { 0x04 },
        recoveryWrappedVaultKey = ByteArray(32) { 0x05 },
        syncSeq = 0,
    )
}
