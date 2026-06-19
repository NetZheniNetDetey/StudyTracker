package com.studytracker.shared.di

import com.studytracker.shared.data.user.remote.DefaultUserApi
import com.studytracker.shared.data.user.remote.UserApi
import com.studytracker.shared.data.user.repository.UserRepositoryImpl
import com.studytracker.shared.domain.user.repository.UserRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val userDataModule = module {
    singleOf(::DefaultUserApi) bind UserApi::class
    singleOf(::UserRepositoryImpl) bind UserRepository::class
}
