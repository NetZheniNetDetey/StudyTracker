package com.studytracker.shared.di

import org.koin.core.module.Module

public val sharedModules: List<Module> = listOf(
    networkModule,
    storageModule,
    authDataModule,
    userDataModule,
    taskDataModule,
)
