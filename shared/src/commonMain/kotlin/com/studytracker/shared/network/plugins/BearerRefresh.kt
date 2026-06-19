package com.studytracker.shared.network.plugins

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.encodedPath
import io.ktor.util.AttributeKey
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val RefreshAttemptedKey = AttributeKey<Boolean>("BearerRefreshAttempted")

public class BearerRefreshConfig {
    public var refresh: suspend () -> String? = { null }
    public var shouldSkip: (String) -> Boolean = { false }
}

private val BearerRefresh = createClientPlugin(
    name = "BearerRefresh",
    createConfiguration = ::BearerRefreshConfig,
) {
    val refresh = pluginConfig.refresh
    val shouldSkip = pluginConfig.shouldSkip
    val mutex = Mutex()

    on(Send) { request ->
        var call = proceed(request)
        val path = request.url.encodedPath
        val attempted = request.attributes.getOrNull(RefreshAttemptedKey) == true

        if (attempted ||
            shouldSkip(path) ||
            call.response.status != HttpStatusCode.Unauthorized
        ) {
            return@on call
        }

        request.attributes.put(RefreshAttemptedKey, true)

        val newToken = mutex.withLock { refresh() }
        if (newToken.isNullOrBlank()) return@on call

        request.headers.remove(HttpHeaders.Authorization)
        request.headers.append(HttpHeaders.Authorization, "Bearer $newToken")
        call = proceed(request)
        call
    }
}

public fun HttpClientConfig<*>.installBearerRefresh(
    block: BearerRefreshConfig.() -> Unit,
) {
    install(BearerRefresh, block)
}
