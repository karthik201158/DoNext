package com.kartheek.donext.di

import com.kartheek.donext.data.DatabaseDriverFactory
import com.kartheek.donext.repository.JourneyRepository
import com.kartheek.donext.repository.JourneyRepositoryImpl
import com.kartheek.donext.repository.TaskRepository
import com.kartheek.donext.repository.TaskRepositoryImpl
import com.kartheek.donext.shared.db.DoNextDatabase
import org.koin.dsl.module

import com.kartheek.donext.repository.SettingsRepository
import com.kartheek.donext.repository.SettingsRepositoryImpl

val sharedModule = module {
    single { 
        val driver = get<DatabaseDriverFactory>().createDriver()
        DoNextDatabase(driver)
    }
    single<JourneyRepository> { JourneyRepositoryImpl(get()) }
    single<TaskRepository> { TaskRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
}

