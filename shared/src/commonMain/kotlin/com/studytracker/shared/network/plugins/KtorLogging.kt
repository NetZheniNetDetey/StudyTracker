package com.studytracker.shared.network.plugins

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging

private val PrintlnLogger = object : Logger {
    override fun log(message: String) {
        println("[Ktor] $message")
    }
}

public fun HttpClientConfig<*>.installLogger(
    level: LogLevel = LogLevel.NONE,
) {
    install(Logging) {
        logger = PrintlnLogger
        this.level = level
    }
}
