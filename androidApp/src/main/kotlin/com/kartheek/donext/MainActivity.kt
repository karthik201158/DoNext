package com.kartheek.donext

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kartheek.donext.ui.SettingsScreenPlaceholder
import com.kartheek.donext.ui.settings.SettingsScreen
import com.kartheek.donext.ui.addjourney.AddJourneyScreen
import com.kartheek.donext.ui.addjourney.AddJourneyViewModel
import com.kartheek.donext.ui.editjourney.EditJourneyScreen
import com.kartheek.donext.ui.editjourney.EditJourneyViewModel
import com.kartheek.donext.ui.addtask.AddTaskScreen
import com.kartheek.donext.ui.addtask.AddTaskViewModel
import com.kartheek.donext.ui.edittask.EditTaskScreen
import com.kartheek.donext.ui.edittask.EditTaskViewModel
import com.kartheek.donext.ui.journeydetails.JourneyDetailsScreen
import com.kartheek.donext.ui.journeydetails.JourneyDetailsViewModel
import com.kartheek.donext.ui.journeys.JourneysScreen
import com.kartheek.donext.ui.journeys.JourneysViewModel
import com.kartheek.donext.ui.myday.MyDayScreen
import com.kartheek.donext.ui.myday.MyDayViewModel
import com.kartheek.donext.widget.TodayTasksWidget
import com.kartheek.donext.widget.TodayTasksWidgetReceiver
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    data class IntentData(val taskId: String?, val route: String?)

    private val pendingIntentData = MutableStateFlow<IntentData?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleIntent(intent)

        setContent {
            val intentData by pendingIntentData.collectAsState()
            DoNextApp(
                intentData = intentData,
                onFinish = { finish() }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        TodayTasksWidgetReceiver.updateWidgets(this)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val taskId = intent.getStringExtra(TodayTasksWidget.EXTRA_TASK_ID)
            ?: intent.getStringExtra("extra_task_id")
        val route = intent.getStringExtra(TodayTasksWidget.EXTRA_ROUTE)
            ?: intent.getStringExtra("extra_route")
        if (taskId != null || route != null) {
            pendingIntentData.value = IntentData(taskId, route)
        }
    }
}

@Composable
fun DoNextApp(
    intentData: MainActivity.IntentData? = null,
    onFinish: () -> Unit
) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val navController = rememberNavController()

            LaunchedEffect(intentData) {
                intentData?.let {
                    val taskId = it.taskId
                    val route = it.route
                    if (!taskId.isNullOrBlank()) {
                        navController.navigate("edit_task/$taskId")
                    } else if (!route.isNullOrBlank() && route != "my_day") {
                        navController.navigate(route)
                    }
                }
            }

            NavHost(
                navController = navController,
                startDestination = "my_day"
            ) {
                composable("my_day") {
                    val viewModel: MyDayViewModel = koinViewModel()
                    MyDayScreen(
                        viewModel = viewModel,
                        onNavigateToJourneys = {
                            navController.navigate("journeys") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToSettings = {
                            navController.navigate("settings") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToAddTask = { navController.navigate("add_task") },
                        onNavigateToAddJourney = { navController.navigate("add_journey") },
                        onNavigateToEditTask = { taskId ->
                            navController.navigate("edit_task/$taskId")
                        }
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        viewModel = koinViewModel(),
                        onNavigateToMyDay = {
                            navController.navigate("my_day") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToJourneys = {
                            navController.navigate("journeys") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToSettings = { }
                    )
                }
                composable("journeys") {
                    val viewModel: JourneysViewModel = koinViewModel()
                    JourneysScreen(
                        viewModel = viewModel,
                        onNavigateToMyDay = {
                            navController.navigate("my_day") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToSettings = {
                            navController.navigate("settings") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToAddJourney = { navController.navigate("add_journey") },
                        onNavigateToJourneyDetails = { journeyId ->
                            navController.navigate("journey_details/$journeyId")
                        }
                    )
                }
                composable(
                    route = "journey_details/{journeyId}",
                    arguments = listOf(navArgument("journeyId") { type = NavType.StringType })
                ) {
                    val viewModel: JourneyDetailsViewModel = koinViewModel()
                    JourneyDetailsScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToEditJourney = { journeyId ->
                            navController.navigate("edit_journey/$journeyId")
                        },
                        onNavigateToAddTask = { journeyId ->
                            navController.navigate("add_task?journeyId=$journeyId")
                        },
                        onNavigateToEditTask = { taskId ->
                            navController.navigate("edit_task/$taskId")
                        }
                    )
                }
                composable(
                    route = "add_task?journeyId={journeyId}",
                    arguments = listOf(navArgument("journeyId") {
                        type = NavType.StringType
                        nullable = true
                    })
                ) {
                    val viewModel: AddTaskViewModel = koinViewModel()
                    AddTaskScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            if (!navController.popBackStack()) {
                                onFinish()
                            }
                        },
                        onNavigateToAddJourney = {
                            navController.navigate("add_journey")
                        }
                    )
                }
                composable(
                    route = "edit_task/{taskId}",
                    arguments = listOf(navArgument("taskId") { type = NavType.StringType })
                ) {
                    val viewModel: EditTaskViewModel = koinViewModel()
                    EditTaskScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            if (!navController.popBackStack()) {
                                onFinish()
                            }
                        },
                        onNavigateToAddJourney = {
                            navController.navigate("add_journey")
                        }
                    )
                }
                composable("add_journey") {
                    val viewModel: AddJourneyViewModel = koinViewModel()
                    AddJourneyScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            if (!navController.popBackStack()) {
                                onFinish()
                            }
                        }
                    )
                }
                composable(
                    route = "edit_journey/{journeyId}",
                    arguments = listOf(navArgument("journeyId") { type = NavType.StringType })
                ) {
                    val viewModel: EditJourneyViewModel = koinViewModel()
                    EditJourneyScreen(
                        viewModel = viewModel,
                        onNavigateBack = {
                            if (!navController.popBackStack()) {
                                onFinish()
                            }
                        }
                    )
                }
            }
        }
    }
}
