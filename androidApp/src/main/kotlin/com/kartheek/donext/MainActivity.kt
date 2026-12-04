package com.kartheek.donext

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.kartheek.donext.ui.addjourney.AddJourneyScreen
import com.kartheek.donext.ui.addjourney.AddJourneyViewModel
import com.kartheek.donext.ui.addtask.AddTaskScreen
import com.kartheek.donext.ui.addtask.AddTaskViewModel
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            DoNextApp {
                finish()
            }
        }
    }
}

@Composable
fun DoNextApp(onFinish: () -> Unit) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = "add_task"
            ) {
                composable("add_task") {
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
            }
        }
    }
}
