package com.studytracker.shared.di

import com.studytracker.shared.data.auth.remote.AuthApi
import com.studytracker.shared.data.auth.remote.DefaultAuthApi
import com.studytracker.shared.data.auth.repository.AuthRepositoryImpl
import com.studytracker.shared.domain.auth.repository.AuthRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val authDataModule = module {
    singleOf(::DefaultAuthApi) bind AuthApi::class
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class
}
