package com.studytracker.shared.di

import com.studytracker.shared.platform.AndroidPlatformInfo
import com.studytracker.shared.platform.PlatformInfo
import com.studytracker.shared.storage.AppPrefsFactory
import com.studytracker.shared.storage.DataStoreFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

public val androidSharedModule: Module = module {
    single<AppPrefsFactory> { DataStoreFactory(androidContext()) }
    single<PlatformInfo> { AndroidPlatformInfo(androidContext()) }
}
