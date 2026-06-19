package com.studytracker.shared.foundation

public typealias RepositoryResult<T> = Either<Failure, T>

@Suppress("OptionalUnit")
public fun <T> emptyMapper(@Suppress("UNUSED_PARAMETER") it: T): Unit = Unit
