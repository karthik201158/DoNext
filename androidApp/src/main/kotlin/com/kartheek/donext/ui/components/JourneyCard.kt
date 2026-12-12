package com.kartheek.donext.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kartheek.donext.model.Journey
import com.kartheek.donext.ui.journeys.JourneyWithCounts
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun JourneyCard(
    journeyWithCounts: JourneyWithCounts,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val journey = journeyWithCounts.journey
    val isSystemJourney = journey.id == Journey.OTHER_TASKS_ID || journey.id == Journey.REPEATED_TASKS_ID

    val startDateFormatted = remember(journey.startDate) {
        journey.startDate?.let { millis ->
            if (millis > 1000L) {
                val instant = Instant.ofEpochMilli(millis)
                val date = instant.atZone(ZoneId.systemDefault()).toLocalDate()
                date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
            } else null
        }
    }

    val deadlineDateFormatted = remember(journey.deadlineDate) {
        journey.deadlineDate?.let { millis ->
            if (millis > 1000L) {
                val instant = Instant.ofEpochMilli(millis)
                val date = instant.atZone(ZoneId.systemDefault()).toLocalDate()
                date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
            } else null
        }
    }

    val total = journeyWithCounts.totalTasksCount
    val completed = journeyWithCounts.completedTasksCount
    val progressFraction = if (total > 0) completed.toFloat() / total.toFloat() else 0f
    val progressPercent = (progressFraction * 100).toInt()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(journey.id) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row: Journey Name + Icon (if system journey) + Navigation Chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (journey.id == Journey.REPEATED_TASKS_ID) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 4.dp)
                    )
                } else if (journey.id == Journey.OTHER_TASKS_ID) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.List,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 4.dp)
                    )
                }

                Text(
                    text = journey.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Journey",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Description
            val desc = journey.description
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

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$completed of $total tasks completed",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$progressPercent%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

            // Dates section (if not system journey)
            if (!isSystemJourney && (startDateFormatted != null || deadlineDateFormatted != null)) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Start: ${startDateFormatted ?: "Not set"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (deadlineDateFormatted != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Deadline: $deadlineDateFormatted",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun JourneyCardPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            JourneyCard(
                journeyWithCounts = JourneyWithCounts(
                    journey = Journey(
                        id = "j1",
                        name = "Health & Fitness 2026",
                        description = "Achieve peak physical fitness and maintain healthy habits daily",
                        createdAt = 1704067200000L,
                        startDate = 1704153600000L,
                        deadlineDate = 1735689600000L
                    ),
                    totalTasksCount = 10,
                    completedTasksCount = 4
                ),
                onClick = {}
            )

            JourneyCard(
                journeyWithCounts = JourneyWithCounts(
                    journey = Journey.REPEATED_TASKS,
                    totalTasksCount = 5,
                    completedTasksCount = 2
                ),
                onClick = {}
            )

            JourneyCard(
                journeyWithCounts = JourneyWithCounts(
                    journey = Journey.OTHER_TASKS,
                    totalTasksCount = 7,
                    completedTasksCount = 3
                ),
                onClick = {}
            )

            JourneyCard(
                journeyWithCounts = JourneyWithCounts(
                    journey = Journey(
                        id = "j2",
                        name = "Learn Kotlin Multiplatform",
                        description = "Build a cross platform app using KMP and Compose",
                        createdAt = 1704067200000L,
                        startDate = null,
                        deadlineDate = null
                    ),
                    totalTasksCount = 8,
                    completedTasksCount = 0
                ),
                onClick = {}
            )
        }
    }
}
