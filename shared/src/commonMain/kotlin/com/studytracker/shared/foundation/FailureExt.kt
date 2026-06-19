package com.studytracker.shared.foundation

public fun Throwable.asFailure(): Failure =
    when (this) {
        is Failure -> this
        else -> detectNetworkFailure() ?: Failure.Unknown(this)
    }

private fun Throwable.detectNetworkFailure(): Failure? {
    val root = rootCause()
    val className = (root::class.simpleName ?: "").lowercase()
    val message = ((root.message ?: message) ?: "").lowercase()

    val isTimeout =
        className.contains("timeout") ||
            message.contains("timed out") ||
            message.contains("timeout")

    if (isTimeout) return Failure.Timeout

    val noInternetByClass =
        className.contains("unknownhost") ||
            className.contains("unresolvedaddress") ||
            className.contains("noconnection") ||
            className.contains("connectexception")

    val noInternetByMessage =
        message.contains("unable to resolve host") ||
            message.contains("no address associated with hostname") ||
            message.contains("network is unreachable") ||
            message.contains("failed to connect") ||
            message.contains("host is unresolved") ||
            message.contains("nodename nor servname provided")

    return if (noInternetByClass || noInternetByMessage) Failure.NoInternet else null
}

private fun Throwable.rootCause(): Throwable {
    var current: Throwable = this
    while (current.cause != null && current.cause !== current) {
        current = current.cause!!
    }
    return current
}
