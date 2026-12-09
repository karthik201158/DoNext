package com.kartheek.donext.ui.journeydetails

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kartheek.donext.model.Task
import com.kartheek.donext.ui.components.TaskCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JourneyDetailsScreen(
    viewModel: JourneyDetailsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEditJourney: (String) -> Unit = {},
    onNavigateToAddTask: (String) -> Unit,
    onNavigateToEditTask: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is JourneyDetailsEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    if (uiState.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                viewModel.handleIntent(JourneyDetailsIntent.CancelDeleteJourney)
            },
            title = { Text("Delete Journey?") },
            text = {
                Text("Are you sure you want to delete this Journey and all its Tasks? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.handleIntent(JourneyDetailsIntent.ConfirmDeleteJourney)
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.handleIntent(JourneyDetailsIntent.CancelDeleteJourney)
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (uiState.taskToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                viewModel.handleIntent(JourneyDetailsIntent.CancelDeleteTask)
            },
            title = { Text("Delete Task?") },
            text = { Text("Are you sure you want to delete this Task? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.handleIntent(JourneyDetailsIntent.ConfirmDeleteTask)
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.handleIntent(JourneyDetailsIntent.CancelDeleteTask)
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.journey?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.journey != null && !uiState.isSystemJourney) {
                        IconButton(onClick = { onNavigateToEditJourney(uiState.journey!!.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Journey")
                        }
                        IconButton(onClick = { viewModel.handleIntent(JourneyDetailsIntent.DeleteJourneyClicked) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Journey")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            uiState.journey?.id?.let { journeyId ->
                FloatingActionButton(
                    onClick = { onNavigateToAddTask(journeyId) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Task")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null -> {
                    Text(
                        text = uiState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Journey Description
                        uiState.journey?.description?.let { description ->
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        // Progress Section
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total: ${uiState.totalTasks}")
                            Text("Completed: ${uiState.completedTasks}")
                            Text("Pending: ${uiState.pendingTasks}")
                        }
                        
                        HorizontalDivider()

                        if (uiState.tasks.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "No Tasks yet",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Add Tasks to start making progress on this Journey.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                items(uiState.tasks, key = { it.id }) { task ->
                                    TaskCard(
                                        task = task,
                                        onTaskClick = { onNavigateToEditTask(task.id) },
                                        showTaskStatus = true,
                                        onMoveToTodayPlan = {
                                            viewModel.handleIntent(
                                                JourneyDetailsIntent.MoveToTodayPlan(task)
                                            )
                                        },
                                        showCheckbox = true,
                                        onCheckedChange = { _ ->
                                            viewModel.handleIntent(
                                                JourneyDetailsIntent.ToggleTaskCompletion(task)
                                            )
                                        },
                                        onDeleteTask = {
                                            viewModel.handleIntent(
                                                JourneyDetailsIntent.DeleteTaskClicked(task)
                                            )
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JourneyTaskItem(
    task: Task,
    onTaskClick: () -> Unit = {},
    onMoveToTodayPlan: () -> Unit = {},
    onCheckedChange: (Boolean) -> Unit = {},
    onDeleteTask: () -> Unit = {}
) {
    TaskCard(
        task = task,
        onTaskClick = onTaskClick,
        showTaskStatus = true,
        showCheckbox = true,
        onCheckedChange = onCheckedChange,
        onMoveToTodayPlan = onMoveToTodayPlan,
        onDeleteTask = onDeleteTask
    )
}
