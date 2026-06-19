package com.studytracker.shared.di

import com.studytracker.shared.data.network.studyTrackerHttpClient
import com.studytracker.shared.platform.PlatformInfo
import com.studytracker.shared.storage.TokenStore
import com.studytracker.shared.storage.TokenStoreImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal val networkModule = module {
    single { studyTrackerHttpClient(isDebug = get<PlatformInfo>().isDebug, tokenStore = get()) }
}

internal val storageModule = module {
    singleOf(::TokenStoreImpl) bind TokenStore::class
}
