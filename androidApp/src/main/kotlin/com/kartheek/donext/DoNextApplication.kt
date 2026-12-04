package com.kartheek.donext

import android.app.Application
import com.kartheek.donext.data.AndroidDatabaseDriverFactory
import com.kartheek.donext.data.DatabaseDriverFactory
import com.kartheek.donext.di.sharedModule
import com.kartheek.donext.ui.addjourney.AddJourneyViewModel
import com.kartheek.donext.ui.addtask.AddTaskViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.core.context.startKoin
import org.koin.dsl.module

val appModule = module {
    single<DatabaseDriverFactory> { AndroidDatabaseDriverFactory(androidContext()) }
    viewModelOf(::AddTaskViewModel)
    viewModelOf(::AddJourneyViewModel)
}

class DoNextApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@DoNextApplication)
            modules(sharedModule, appModule)
        }
    }
}
