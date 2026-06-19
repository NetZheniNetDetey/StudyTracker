package com.studytracker.shared.foundation

import kotlin.coroutines.cancellation.CancellationException

public suspend fun <T, R> repositoryExecute(
    block: suspend () -> T,
    mapper: (T) -> R,
): Either<Failure, R> =
    try {
        Either.Right(mapper(block()))
    } catch (e: Failure) {
        Either.Left(e)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Either.Left(e.asFailure())
    }
