package com.kwazzar.lockruna.server.support

import org.testcontainers.containers.GenericContainer
import org.testcontainers.utility.DockerImageName

/**
 * Redis for integration tests: Testcontainers by default, a local server when `TEST_REDIS_URL` is set.
 */
object RedisTest {
    val redisUrl: String by lazy {
        System.getenv("TEST_REDIS_URL") ?: GenericContainer(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379)
            .withReuse(true)
            .apply { start() }
            .let { "redis://${it.host}:${it.firstMappedPort}" }
    }
}
