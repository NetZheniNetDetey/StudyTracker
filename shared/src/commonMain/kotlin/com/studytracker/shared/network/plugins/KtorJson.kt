package com.studytracker.shared.network.plugins

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

public fun HttpClientConfig<*>.installJson(
    json: Json = defaultKtorJson,
) {
    install(ContentNegotiation) {
        json(json = json, contentType = ContentType.Application.Json)
        json(json = json, contentType = ContentType.Text.Plain)
    }
}

public val defaultKtorJson: Json =
    Json {
        isLenient = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }
