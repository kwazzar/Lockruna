package com.kwazzar.lockruna.server.platform.redis

import com.kwazzar.lockruna.server.identity.domain.RateLimitDecision
import com.kwazzar.lockruna.server.identity.domain.RateLimiter
import io.lettuce.core.RedisClient
import io.lettuce.core.ScriptOutputType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Duration

/**
 * Rate limiting counters in Redis: one key per scope, the window is the key TTL.
 * Uses a Lua script to atomically increment and set/refresh TTL, avoiding races.
 */
class RedisRateLimiter(redisUrl: String) :
    RateLimiter,
    AutoCloseable {
    private val client = RedisClient.create(redisUrl)
    private val connection by lazy { client.connect() }

    // INCR + set expiry only when the key has none (TTL -1, e.g. a crash between
    // INCR and EXPIRE). TTL is 0 in the last ~500 ms of a live window, so a
    // `<= 0` guard would re-arm a blocked key and extend the lockout forever.
    private val script = """
        local count = redis.call('INCR', KEYS[1])
        local ttl = redis.call('TTL', KEYS[1])
        if ttl == -1 then
            redis.call('EXPIRE', KEYS[1], tonumber(ARGV[1]))
            ttl = tonumber(ARGV[1])
        end
        return {count, ttl}
    """

    override suspend fun check(scope: String, key: String, limit: Int, window: Duration): RateLimitDecision =
        withContext(Dispatchers.IO) {
            val redisKey = "rl:$scope:$key"
            val commands = connection.sync()
            val windowSec = window.seconds.toString()

            @Suppress("UNCHECKED_CAST")
            val result = commands.eval(script, ScriptOutputType.MULTI, arrayOf(redisKey), windowSec) as List<Long>
            val count = result[0]
            val ttl = result[1]
            if (count > limit) {
                RateLimitDecision.Blocked(ttl.coerceAtLeast(1L).toInt())
            } else {
                RateLimitDecision.Allowed
            }
        }

    override suspend fun resetForUser(userId: String) = withContext(Dispatchers.IO) {
        val commands = connection.sync()
        val keys = commands.keys("rl:*:*$userId*")
        keys.forEach { commands.del(it) }
    }

    override fun close() {
        client.shutdown()
    }
}
