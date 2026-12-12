package com.kartheek.donext.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import com.kartheek.donext.model.TaskClarity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepeatedTaskCard(
    task: Task,
    modifier: Modifier = Modifier,
    overdueText: String? = null,
    showCheckbox: Boolean = true,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onDeleteTask: (() -> Unit)? = null,
    onTaskClick: () -> Unit = {}
) {
    val isCompleted = task.isCompleted
    val containerColor = if (isCompleted) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        onClick = onTaskClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Top Row: Checkbox, Title & Repeat Frequency Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showCheckbox && onCheckedChange != null) {
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = onCheckedChange,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (isCompleted) FontWeight.Normal else FontWeight.Bold,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                val repeatLabel = when (task.repeatFrequency) {
                    RepeatFrequency.DAILY -> "Daily"
                    RepeatFrequency.WEEKLY -> "Weekly"
                    RepeatFrequency.MONTHLY -> "Monthly"
                    else -> "Repeated"
                }

                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = repeatLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            val desc = task.description
            if (!desc.isNullOrEmpty()) {
                val contentStartPadding = if (showCheckbox && onCheckedChange != null) 36.dp else 0.dp
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.6f else 0.8f),
                    modifier = Modifier.padding(start = contentStartPadding)
                )
            }

            if (task.clarity == TaskClarity.NEEDS_CLARITY) {
                val contentStartPadding = if (showCheckbox && onCheckedChange != null) 36.dp else 0.dp
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = contentStartPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Needs Clarity",
                        tint = Color(0xFFF57C00),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Needs Clarity",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF57C00),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            val contentStartPadding = if (showCheckbox && onCheckedChange != null) 36.dp else 0.dp
            val scheduledTime = task.scheduledTime
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = contentStartPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!scheduledTime.isNullOrEmpty()) {
                    Text(
                        text = scheduledTime,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.6f else 0.8f)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (onDeleteTask != null) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(onClick = onDeleteTask),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete Task",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RepeatedTaskCardPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RepeatedTaskCard(
                task = Task(
                    id = "1",
                    title = "Morning Meditation & Yoga",
                    description = "15 minutes mindfulness session",
                    repeatFrequency = RepeatFrequency.DAILY,
                    scheduledTime = "07:00 AM",
                    isCompleted = false,
                    createdAt = 0L,
                    updatedAt = 0L
                ),
                showCheckbox = true,
                onCheckedChange = {},
                onDeleteTask = {}
            )

            RepeatedTaskCard(
                task = Task(
                    id = "2",
                    title = "Weekly Team Sync & Sprint Review",
                    description = "Discuss progress and blockers",
                    repeatFrequency = RepeatFrequency.WEEKLY,
                    scheduledTime = "10:00 AM",
                    isCompleted = true,
                    createdAt = 0L,
                    updatedAt = 0L
                ),
                showCheckbox = true,
                onCheckedChange = {},
                onDeleteTask = {}
            )

            RepeatedTaskCard(
                task = Task(
                    id = "3",
                    title = "Monthly Budget Review",
                    description = "Check expenses and savings goal",
                    repeatFrequency = RepeatFrequency.MONTHLY,
                    clarity = TaskClarity.NEEDS_CLARITY,
                    isCompleted = false,
                    createdAt = 0L,
                    updatedAt = 0L
                ),
                showCheckbox = true,
                onCheckedChange = {},
                onDeleteTask = {}
            )
        }
    }
}

