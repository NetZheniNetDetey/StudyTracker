package com.studytracker.shared.di

import com.studytracker.shared.data.task.remote.DefaultTaskApi
import com.studytracker.shared.data.task.remote.TaskApi
import com.studytracker.shared.data.task.repository.TaskRepositoryImpl
import com.studytracker.shared.domain.task.repository.TaskRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val taskDataModule = module {
    singleOf(::DefaultTaskApi) bind TaskApi::class
    singleOf(::TaskRepositoryImpl) bind TaskRepository::class
}
