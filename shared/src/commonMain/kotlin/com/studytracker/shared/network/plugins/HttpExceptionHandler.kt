package com.studytracker.shared.network.plugins

import com.studytracker.shared.foundation.Failure
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

public fun HttpClientConfig<*>.installExceptionHandler() {
    expectSuccess = false
    HttpResponseValidator {
        validateResponse { response ->
            if (response.status.isSuccess()) return@validateResponse

            val parsed = parseErrorBody(runCatching { response.bodyAsText() }.getOrNull())

            throw when (response.status) {
                HttpStatusCode.Unauthorized -> Failure.InvalidCredentials(parsed.message)
                HttpStatusCode.Forbidden -> Failure.UnauthorizedOperation(
                    parsed.message ?: "Unauthorized operation",
                )
                else -> Failure.Api(
                    errorCode = parsed.code ?: response.status.value.toString(),
                    displayMessage = parsed.message,
                    details = parsed.details,
                )
            }
        }
    }
}

private data class ParsedErrorBody(
    val code: String? = null,
    val message: String? = null,
    val details: Map<String, String>? = null,
)

private fun parseErrorBody(raw: String?): ParsedErrorBody {
    if (raw.isNullOrBlank()) return ParsedErrorBody()
    val element = runCatching { errorJson.parseToJsonElement(raw) }.getOrNull()
        ?: return ParsedErrorBody()
    val error = (element as? JsonObject)?.get("error") as? JsonObject
        ?: return ParsedErrorBody()

    return ParsedErrorBody(
        code = error.stringOrNull("code"),
        message = error.stringOrNull("message"),
        details = (error["details"] as? JsonArray)?.toFieldErrorMap(),
    )
}

private fun JsonArray.toFieldErrorMap(): Map<String, String>? {
    val result = mutableMapOf<String, String>()
    for (item in this) {
        val obj = item as? JsonObject ?: continue
        val field = obj.stringOrNull("field") ?: continue
        val message = obj.stringOrNull("message") ?: continue
        result[field] = message
    }
    return result.takeIf { it.isNotEmpty() }
}

private fun JsonObject.stringOrNull(key: String): String? =
    (this[key] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

private val errorJson: Json = Json {
    isLenient = true
    ignoreUnknownKeys = true
}
