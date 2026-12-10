package com.kartheek.donext.ui.journeys

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kartheek.donext.model.Journey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JourneysScreen(
    viewModel: JourneysViewModel,
    onNavigateToMyDay: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAddJourney: () -> Unit,
    onNavigateToJourneyDetails: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onIntent(JourneysIntent.LoadJourneys)
        viewModel.effect.collect { effect ->
            when (effect) {
                is JourneysEffect.NavigateToAddJourney -> onNavigateToAddJourney()
                is JourneysEffect.NavigateToJourneyDetails -> onNavigateToJourneyDetails(effect.journeyId)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Journeys",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                        Text(
                            text = "Organise what you want to achieve, one task at a time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Star, contentDescription = "My Day") },
                    label = { Text("My Day") },
                    selected = false,
                    onClick = onNavigateToMyDay
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Journeys") },
                    label = { Text("Journeys") },
                    selected = true,
                    onClick = { }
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
            FloatingActionButton(onClick = { viewModel.onIntent(JourneysIntent.AddJourneyClicked) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Journey")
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
                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.errorMessage ?: "An error occurred",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.onIntent(JourneysIntent.RetryClicked) }) {
                            Text("Retry")
                        }
                    }
                }
                state.journeys.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Journeys yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Create a Journey for something you want to achieve.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.onIntent(JourneysIntent.AddJourneyClicked) }) {
                            Text("Add Journey")
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.journeys, key = { it.journey.id }) { journeyWithCounts ->
                            JourneyItem(
                                journeyWithCounts = journeyWithCounts,
                                onClick = { viewModel.onIntent(JourneysIntent.JourneyClicked(it)) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JourneyItem(
    journeyWithCounts: JourneyWithCounts,
    onClick: (String) -> Unit
) {
    val createdDateFormatted = remember(journeyWithCounts.journey.createdAt) {
        if (journeyWithCounts.journey.createdAt > 1000L) {
            val instant = Instant.ofEpochMilli(journeyWithCounts.journey.createdAt)
            val date = instant.atZone(ZoneId.systemDefault()).toLocalDate()
            date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
        } else null
    }

    val startDateFormatted = remember(journeyWithCounts.journey.startDate) {
        journeyWithCounts.journey.startDate?.let { millis ->
            if (millis > 1000L) {
                val instant = Instant.ofEpochMilli(millis)
                val date = instant.atZone(ZoneId.systemDefault()).toLocalDate()
                date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
            } else null
        }
    }

    val deadlineDateFormatted = remember(journeyWithCounts.journey.deadlineDate) {
        journeyWithCounts.journey.deadlineDate?.let { millis ->
            if (millis > 1000L) {
                val instant = Instant.ofEpochMilli(millis)
                val date = instant.atZone(ZoneId.systemDefault()).toLocalDate()
                date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
            } else null
        }
    }

    val isSystemJourney = journeyWithCounts.journey.id == Journey.OTHER_TASKS_ID || journeyWithCounts.journey.id == Journey.REPEATED_TASKS_ID

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(journeyWithCounts.journey.id) },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = journeyWithCounts.journey.name,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            val desc = journeyWithCounts.journey.description
            if (!desc.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${journeyWithCounts.completedTasksCount} of ${journeyWithCounts.totalTasksCount} tasks completed",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (!isSystemJourney) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (createdDateFormatted != null) {
                        Text(
                            text = "Created: $createdDateFormatted",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Started: ${startDateFormatted ?: "Not started"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (deadlineDateFormatted != null) {
                        Text(
                            text = "Deadline: $deadlineDateFormatted",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
