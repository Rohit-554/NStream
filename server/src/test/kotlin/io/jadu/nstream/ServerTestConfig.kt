package io.jadu.nstream

import io.ktor.server.config.MapApplicationConfig

fun testServerConfig() =
    MapApplicationConfig(
        "nstream.database.url" to "jdbc:postgresql://localhost:5432/nstream_test",
        "nstream.database.user" to "nstream",
        "nstream.database.password" to "test-password",
        "nstream.redis.uri" to "redis://localhost:6379",
        "nstream.jwt.secret" to "test-jwt-secret-that-is-long-enough",
        "nstream.smtp.host" to "localhost",
        "nstream.smtp.port" to "1025",
        "nstream.smtp.from" to "noreply@nstream.test",
        "nstream.watchmode.api-key" to "test-watchmode-key",
        "nstream.watchmode.base-url" to "http://localhost:9/v1",
        "nstream.groq.api-key" to "test-groq-key",
        "nstream.groq.base-url" to "http://localhost:9/openai/v1",
        "nstream.groq.fast-model" to "openai/gpt-oss-20b",
        "nstream.groq.advanced-model" to "openai/gpt-oss-120b",
        "nstream.database.migrate-on-start" to "false",
    )