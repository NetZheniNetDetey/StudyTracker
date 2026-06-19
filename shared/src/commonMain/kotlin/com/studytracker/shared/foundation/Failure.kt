package com.studytracker.shared.foundation

public sealed class Failure(
    public open val displayMessage: String? = null,
    public open val throwable: Throwable? = null,
) : Throwable(displayMessage, throwable) {

    public data class Message(
        override val displayMessage: String,
    ) : Failure(displayMessage)

    public data class Unknown(
        override val throwable: Throwable? = null,
    ) : Failure(throwable = throwable)

    public data object Timeout : Failure()

    public data object NoInternet : Failure()

    public data class InvalidCredentials(
        override val displayMessage: String? = null,
    ) : Failure(displayMessage ?: "Invalid credentials")

    public data class UnauthorizedOperation(
        override val displayMessage: String = "Unauthorized operation",
    ) : Failure(displayMessage)

    public data class Api(
        val errorCode: String? = null,
        override val displayMessage: String? = null,
        val details: Map<String, String>? = null,
    ) : Failure(displayMessage)
}
