package com.studytracker.shared.foundation

public sealed class Either<out L, out R> {

    public data class Left<out L>(public val a: L) : Either<L, Nothing>()
    public data class Right<out R>(public val b: R) : Either<Nothing, R>()

    public val isRight: Boolean get() = this is Right
    public val isLeft: Boolean get() = this is Left

    public inline fun <T> fold(
        fnL: (L) -> T,
        fnR: (R) -> T,
    ): T =
        when (this) {
            is Left -> fnL(a)
            is Right -> fnR(b)
        }
}

public inline fun <T, L, R> Either<L, R>.map(fn: (R) -> T): Either<L, T> =
    when (this) {
        is Either.Left -> Either.Left(a)
        is Either.Right -> Either.Right(fn(b))
    }

public inline fun <T, L, R> Either<L, R>.flatMap(fn: (R) -> Either<L, T>): Either<L, T> =
    when (this) {
        is Either.Left -> Either.Left(a)
        is Either.Right -> fn(b)
    }

public inline fun <L, R> Either<L, R>.onSuccess(action: (R) -> Unit): Either<L, R> {
    if (this is Either.Right) action(b)
    return this
}

public inline fun <L, R> Either<L, R>.onFailure(action: (L) -> Unit): Either<L, R> {
    if (this is Either.Left) action(a)
    return this
}

public fun <L, R> Either<L, R>.getOrNull(): R? =
    when (this) {
        is Either.Left -> null
        is Either.Right -> b
    }
