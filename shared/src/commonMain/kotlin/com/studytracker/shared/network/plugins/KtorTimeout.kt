package com.studytracker.shared.network.plugins

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout

public data class TimeoutConfig(
    val requestTimeoutMillis: Long = 20_000L,
    val connectTimeoutMillis: Long = 20_000L,
    val socketTimeoutMillis: Long = 20_000L,
)

public fun HttpClientConfig<*>.installTimeout(
    config: TimeoutConfig = TimeoutConfig(),
) {
    install(HttpTimeout) {
        requestTimeoutMillis = config.requestTimeoutMillis
        connectTimeoutMillis = config.connectTimeoutMillis
        socketTimeoutMillis = config.socketTimeoutMillis
    }
}
