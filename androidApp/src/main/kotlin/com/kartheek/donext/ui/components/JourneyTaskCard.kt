package com.kartheek.donext.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kartheek.donext.model.Priority
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import com.kartheek.donext.model.TaskClarity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ClockIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "Clock",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(
            "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z"
        ).toNodes(),
        fill = SolidColor(Color.Black)
    ).build()
}

@Composable
fun JourneyTaskCard(
    task: Task,
    modifier: Modifier = Modifier,
    overdueText: String? = null,
    showCheckbox: Boolean = true,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onMoveToTodayPlan: (() -> Unit)? = null,
    onDeleteTask: (() -> Unit)? = null,
    onTaskClick: () -> Unit = {}
) {
    val isCompleted = task.isCompleted
    val containerColor = if (isCompleted) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        onClick = onTaskClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // 1. Top Row: Checkbox, Title & Priority Badge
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

                val priority = task.priority
                if (priority != null) {
                    val (badgeBg, badgeFg) = when (priority) {
                        Priority.HIGH -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                        Priority.MEDIUM -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                        Priority.LOW -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isCompleted) badgeBg.copy(alpha = 0.5f) else badgeBg
                    ) {
                        Text(
                            text = priority.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isCompleted) badgeFg.copy(alpha = 0.7f) else badgeFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            val contentStartPadding = if (showCheckbox && onCheckedChange != null) 36.dp else 0.dp

            // 2. Description
            val desc = task.description
            if (!desc.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.6f else 0.85f),
                    modifier = Modifier.padding(start = contentStartPadding)
                )
            }

            // 3. Needs Clarity Warning
            if (task.clarity == TaskClarity.NEEDS_CLARITY) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.padding(start = contentStartPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Needs Clarity",
                        tint = Color(0xFFF57C00),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Needs Clarity",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF57C00),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 4. Scheduled Date & Time
            val isRepeatedTask = task.repeatFrequency != null && task.repeatFrequency != RepeatFrequency.NONE
            val rawDate = task.scheduledDate
            val date = remember(rawDate, isRepeatedTask) {
                if (!isRepeatedTask && !rawDate.isNullOrEmpty()) {
                    try {
                        val parsed = LocalDate.parse(rawDate)
                        parsed.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
                    } catch (_: Exception) {
                        rawDate
                    }
                } else null
            }
            val time = task.scheduledTime
            val isOverdue = !isCompleted && !overdueText.isNullOrEmpty()
            val hasDeadline = !date.isNullOrEmpty() || !time.isNullOrEmpty()

            if (hasDeadline || isOverdue) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.padding(start = contentStartPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!date.isNullOrEmpty()) {
                        Icon(
                            imageVector = Icons.Filled.DateRange,
                            contentDescription = "Scheduled Date",
                            modifier = Modifier.size(14.dp),
                            tint = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = date,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }

                    if (!time.isNullOrEmpty()) {
                        if (!date.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        Icon(
                            imageVector = ClockIconVector,
                            contentDescription = "Scheduled Time",
                            modifier = Modifier.size(14.dp),
                            tint = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = time,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }

                    if (isOverdue && overdueText != null) {
                        if (!date.isNullOrEmpty() || !time.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = overdueText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // 5. Bottom Status / Actions Row
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = contentStartPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val todayIso = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }
                val isInTodayPlan = task.isIncludedInToday || (!rawDate.isNullOrEmpty() && rawDate <= todayIso)

                when {
                    isCompleted -> {
                        val completedDateStr = task.completedAt?.let {
                            val d = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                            d.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
                        }
                        val completedText = if (completedDateStr != null) "Completed on $completedDateStr" else "Completed"
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF2E7D32),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = completedText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }
                    isInTodayPlan -> {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "In Today's Plan",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    else -> {
                        if (onMoveToTodayPlan != null) {
                            OutlinedButton(
                                onClick = onMoveToTodayPlan,
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add to Today",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (onDeleteTask != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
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
fun JourneyTaskCardPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            JourneyTaskCard(
                task = Task(
                    id = "1",
                    title = "Design App Wireframes",
                    description = "Create low-fidelity wireframes for core user journeys",
                    priority = Priority.HIGH,
                    scheduledDate = "2026-04-15",
                    scheduledTime = "02:00 PM",
                    isIncludedInToday = false,
                    isCompleted = false,
                    createdAt = 0L,
                    updatedAt = 0L
                ),
                onMoveToTodayPlan = {},
                onCheckedChange = {},
                onDeleteTask = {}
            )

            JourneyTaskCard(
                task = Task(
                    id = "2",
                    title = "Set up KMP Database Engine",
                    description = "Integrate Room/SQLDelight for offline data storage",
                    priority = Priority.MEDIUM,
                    isIncludedInToday = true,
                    isCompleted = false,
                    createdAt = 0L,
                    updatedAt = 0L
                ),
                onCheckedChange = {},
                onDeleteTask = {}
            )

            JourneyTaskCard(
                task = Task(
                    id = "3",
                    title = "Finalize UI Theme and Color Palette",
                    priority = Priority.LOW,
                    isCompleted = true,
                    completedAt = System.currentTimeMillis(),
                    createdAt = 0L,
                    updatedAt = 0L
                ),
                onCheckedChange = {},
                onDeleteTask = {}
            )
        }
    }
}
