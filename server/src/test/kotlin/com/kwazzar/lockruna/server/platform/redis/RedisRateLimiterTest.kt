package com.kwazzar.lockruna.server.platform.redis

import com.kwazzar.lockruna.server.identity.domain.RateLimitDecision
import com.kwazzar.lockruna.server.support.RedisTest
import io.lettuce.core.RedisClient
import kotlinx.coroutines.runBlocking
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RedisRateLimiterTest {

    @Test
    fun `a counter left without an expiry gets one on the next check`() = runBlocking {
        val client = RedisClient.create(RedisTest.redisUrl)
        client.connect().sync().flushall()
        // Simulates a crash between INCR and EXPIRE: the key exists without a TTL.
        client.connect().sync().incr("rl:test:orphan")

        val limiter = RedisRateLimiter(RedisTest.redisUrl)
        limiter.check("test", "orphan", 5, Duration.ofMinutes(1))

        val ttl = client.connect().sync().ttl("rl:test:orphan")
        assertTrue(ttl > 0, "an orphaned counter must get an expiry, got ttl=$ttl")
        limiter.close()
        client.shutdown()
    }

    @Test
    fun `a blocked counter in its last second is not re-armed`() = runBlocking {
        val client = RedisClient.create(RedisTest.redisUrl)
        val sync = client.connect().sync()
        sync.flushall()
        // TTL rounds (ms + 500) / 1000, so <500 ms left reads as 0 while the key still exists.
        sync.set("rl:test:expiring", "5")
        sync.pexpire("rl:test:expiring", 450)

        val limiter = RedisRateLimiter(RedisTest.redisUrl)
        val decision = limiter.check("test", "expiring", 5, Duration.ofMinutes(1))

        assertIs<RateLimitDecision.Blocked>(decision)
        val ttl = sync.ttl("rl:test:expiring")
        assertTrue(ttl <= 1, "an expiring counter must not get a fresh window, got ttl=$ttl")
        limiter.close()
        client.shutdown()
    }

    @Test
    fun `requests beyond the limit are blocked with a retry after`() = runBlocking {
        val client = RedisClient.create(RedisTest.redisUrl)
        client.connect().sync().flushall()

        val limiter = RedisRateLimiter(RedisTest.redisUrl)
        val window = Duration.ofMinutes(1)
        repeat(5) {
            assertIs<RateLimitDecision.Allowed>(limiter.check("test", "limited", 5, window))
        }
        val decision = limiter.check("test", "limited", 5, window)
        assertIs<RateLimitDecision.Blocked>(decision)
        assertTrue(decision.retryAfterSeconds >= 1)
        limiter.close()
        client.shutdown()
    }
}
