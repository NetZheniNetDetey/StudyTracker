package com.studytracker.di

import com.studytracker.viewmodel.HomeViewModel
import com.studytracker.viewmodel.TaskViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {
    viewModel { HomeViewModel(get()) }
    viewModel { TaskViewModel(get()) }
}
