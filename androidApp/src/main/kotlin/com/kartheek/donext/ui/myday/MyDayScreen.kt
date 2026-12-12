package com.kartheek.donext.ui.myday

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import com.kartheek.donext.ui.components.RepeatedTaskCard
import com.kartheek.donext.ui.components.TaskCard

@Composable
fun MyDayScreen(
    viewModel: MyDayViewModel,
    onNavigateToJourneys: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAddTask: () -> Unit,
    onNavigateToAddJourney: () -> Unit = {},
    onNavigateToEditTask: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onIntent(MyDayIntent.LoadTasks)
    }

    MyDayContent(
        state = state,
        onIntent = viewModel::onIntent,
        onNavigateToJourneys = onNavigateToJourneys,
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToAddTask = onNavigateToAddTask,
        onNavigateToAddJourney = onNavigateToAddJourney,
        onNavigateToEditTask = onNavigateToEditTask
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDayContent(
    state: MyDayState,
    onIntent: (MyDayIntent) -> Unit = {},
    onNavigateToJourneys: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToAddTask: () -> Unit = {},
    onNavigateToAddJourney: () -> Unit = {},
    onNavigateToEditTask: (String) -> Unit = {}
) {
    state.taskToDelete?.let {
        AlertDialog(
            onDismissRequest = {
                onIntent(MyDayIntent.CancelDeleteTask)
            },
            title = { Text("Delete Task?") },
            text = { Text("Are you sure you want to delete this Task? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onIntent(MyDayIntent.ConfirmDeleteTask)
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onIntent(MyDayIntent.CancelDeleteTask)
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(top = 10.dp, bottom = 6.dp, end = 8.dp)
                    ) {
                        Text(
                            text = state.motivationalHeadline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        )
                        if (state.todayDateFormatted.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = state.todayDateFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = "Calendar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Star, contentDescription = "My Day") },
                    label = { Text("My Day") },
                    selected = true,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Journeys") },
                    label = { Text("Journeys") },
                    selected = false,
                    onClick = onNavigateToJourneys
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = false,
                    onClick = onNavigateToSettings
                )
            }
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = onNavigateToAddJourney,
                    modifier = Modifier.padding(bottom = 8.dp),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Add Journey")
                }
                ExtendedFloatingActionButton(
                    onClick = onNavigateToAddTask,
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add Task") },
                    text = { Text("Add Task") }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.error != null -> {
                    val err = state.error
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { onIntent(MyDayIntent.LoadTasks) }) {
                            Text("Retry")
                        }
                    }
                }
                state.journeyTasks.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        DailyProgressCard(
                            totalTasks = state.totalTasks,
                            completedTasks = state.completedTasks,
                            remainingTasks = state.remainingTasks,
                            progressFraction = state.progressFraction
                        )
                        Spacer(modifier = Modifier.height(48.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Nothing planned for today",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Add a task to start planning your day.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = onNavigateToAddTask,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add Task")
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "daily_progress_card") {
                            DailyProgressCard(
                                totalTasks = state.totalTasks,
                                completedTasks = state.completedTasks,
                                remainingTasks = state.remainingTasks,
                                progressFraction = state.progressFraction
                            )
                        }

                        state.journeyTasks.forEach { group ->
                            item(key = "header_${group.journeyName}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = group.journeyName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${group.completedCount} / ${group.totalCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            items(group.tasks, key = { it.task.id }) { item ->
                                val isRepeated = group.journeyName == Journey.REPEATED_TASKS_NAME ||
                                    (item.task.repeatFrequency != null && item.task.repeatFrequency != RepeatFrequency.NONE)
                                if (isRepeated) {
                                    RepeatedTaskCard(
                                        task = item.task,
                                        overdueText = item.overdueText,
                                        showCheckbox = true,
                                        onCheckedChange = { isChecked ->
                                            if (isChecked) {
                                                onIntent(MyDayIntent.TaskChecked(item.task))
                                            } else {
                                                onIntent(MyDayIntent.TaskUnchecked(item.task))
                                            }
                                        },
                                        onDeleteTask = {
                                            onIntent(MyDayIntent.DeleteTaskClicked(item.task))
                                        },
                                        onTaskClick = {
                                            onNavigateToEditTask(item.task.id)
                                        }
                                    )
                                } else {
                                    TaskCard(
                                        task = item.task,
                                        overdueText = item.overdueText,
                                        showCheckbox = true,
                                        onCheckedChange = { isChecked ->
                                            if (isChecked) {
                                                onIntent(MyDayIntent.TaskChecked(item.task))
                                            } else {
                                                onIntent(MyDayIntent.TaskUnchecked(item.task))
                                            }
                                        },
                                        showTaskStatus = false,
                                        onDeleteTask = {
                                            onIntent(MyDayIntent.DeleteTaskClicked(item.task))
                                        },
                                        onTaskClick = {
                                            onNavigateToEditTask(item.task.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyProgressCard(
    totalTasks: Int,
    completedTasks: Int,
    remainingTasks: Int,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Complete Today's Plan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$completedTasks / $totalTasks",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$completedTasks completed · $remainingTasks remaining",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyDayScreenPreview() {
    MaterialTheme {
        MyDayContent(
            state = MyDayState(
                isLoading = false,
                todayDateFormatted = "Sunday, 15 April 2026",
                totalTasks = 3,
                completedTasks = 1,
                remainingTasks = 2,
                progressFraction = 0.33f,
                journeyTasks = listOf(
                    JourneyTasks(
                        journeyName = "Repeated Tasks",
                        tasks = listOf(
                            MyDayTaskItem(
                                task = Task(
                                    id = "1",
                                    title = "Morning Meditation",
                                    repeatFrequency = RepeatFrequency.DAILY,
                                    isCompleted = true,
                                    createdAt = 0L,
                                    updatedAt = 0L
                                )
                            )
                        ),
                        completedCount = 1,
                        totalCount = 1
                    ),
                    JourneyTasks(
                        journeyName = "Health & Fitness",
                        tasks = listOf(
                            MyDayTaskItem(
                                task = Task(
                                    id = "2",
                                    title = "30-minute Evening Run",
                                    scheduledTime = "06:00 PM",
                                    isCompleted = false,
                                    createdAt = 0L,
                                    updatedAt = 0L
                                )
                            )
                        ),
                        completedCount = 0,
                        totalCount = 1
                    )
                )
            )
        )
    }
}
