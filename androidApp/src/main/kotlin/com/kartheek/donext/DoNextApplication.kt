package com.kartheek.donext

import android.app.Application
import com.kartheek.donext.data.AndroidDatabaseDriverFactory
import com.kartheek.donext.data.DatabaseDriverFactory
import com.kartheek.donext.di.sharedModule
import com.kartheek.donext.ui.addjourney.AddJourneyViewModel
import com.kartheek.donext.ui.editjourney.EditJourneyViewModel
import com.kartheek.donext.ui.addtask.AddTaskViewModel
import com.kartheek.donext.ui.edittask.EditTaskViewModel
import com.kartheek.donext.ui.journeys.JourneysViewModel
import com.kartheek.donext.ui.journeydetails.JourneyDetailsViewModel
import com.kartheek.donext.ui.myday.MyDayViewModel
import com.kartheek.donext.ui.settings.SettingsViewModel
import com.kartheek.donext.repository.TaskRepository
import com.kartheek.donext.widget.TodayTasksWidgetReceiver
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.core.context.startKoin
import org.koin.dsl.module

val appModule = module {
    single<DatabaseDriverFactory> { AndroidDatabaseDriverFactory(androidContext()) }
    viewModelOf(::AddTaskViewModel)
    viewModelOf(::EditTaskViewModel)
    viewModelOf(::AddJourneyViewModel)
    viewModelOf(::EditJourneyViewModel)
    viewModelOf(::JourneysViewModel)
    viewModelOf(::MyDayViewModel)
    viewModelOf(::JourneyDetailsViewModel)
    viewModelOf(::SettingsViewModel)
}


class DoNextApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@DoNextApplication)
            modules(sharedModule, appModule)
        }

        val taskRepository: TaskRepository = get()
        taskRepository.onTasksChanged = {
            TodayTasksWidgetReceiver.updateWidgets(this@DoNextApplication)
        }
    }
}
