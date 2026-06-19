package com.studytracker.shared.network.plugins

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpHeaders
import io.ktor.http.encodedPath

public class BearerAuthConfig {
    public var loadToken: suspend () -> String? = { null }
    public var shouldSkip: (String) -> Boolean = { false }
}

private val BearerAuth = createClientPlugin(
    name = "BearerAuth",
    createConfiguration = ::BearerAuthConfig,
) {
    val loadToken = pluginConfig.loadToken
    val shouldSkip = pluginConfig.shouldSkip

    onRequest { request, _ ->
        val path = request.url.encodedPath
        if (shouldSkip(path)) return@onRequest

        val token = loadToken()?.trim().orEmpty()
        if (token.isEmpty()) return@onRequest

        request.headers.remove(HttpHeaders.Authorization)
        request.headers.append(HttpHeaders.Authorization, "Bearer $token")
    }
}

public fun HttpClientConfig<*>.installBearerAuth(
    block: BearerAuthConfig.() -> Unit,
) {
    install(BearerAuth, block)
}
