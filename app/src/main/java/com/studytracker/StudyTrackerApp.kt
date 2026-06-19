package com.studytracker

import android.app.Application
import com.studytracker.di.appModule
import com.studytracker.shared.di.androidSharedModule
import com.studytracker.shared.di.sharedModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class StudyTrackerApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@StudyTrackerApp)
            modules(sharedModules + androidSharedModule + appModule)
        }
    }
}
