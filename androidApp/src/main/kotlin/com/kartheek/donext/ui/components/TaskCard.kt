package com.kartheek.donext.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import com.kartheek.donext.model.TaskClarity
import androidx.compose.ui.graphics.vector.PathParser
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: Task,
    modifier: Modifier = Modifier,
    overdueText: String? = null,
    showCheckbox: Boolean = false,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    showTaskStatus: Boolean = false,
    onMoveToTodayPlan: (() -> Unit)? = null,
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
        if (!showTaskStatus) {
            // My Day Compact Layout
            CompactTaskCardContent(
                task = task,
                overdueText = overdueText,
                showCheckbox = showCheckbox,
                onCheckedChange = onCheckedChange,
                onDeleteTask = onDeleteTask
            )
        } else {
            // Journey Details / Other Tasks Details Layout
            StandardTaskCardContent(
                task = task,
                overdueText = overdueText,
                showCheckbox = showCheckbox,
                onCheckedChange = onCheckedChange,
                showTaskStatus = showTaskStatus,
                onMoveToTodayPlan = onMoveToTodayPlan,
                onDeleteTask = onDeleteTask
            )
        }
    }
}

@Composable
private fun CompactTaskCardContent(
    task: Task,
    overdueText: String?,
    showCheckbox: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    onDeleteTask: (() -> Unit)?
) {
    val isCompleted = task.isCompleted
    val priority = task.priority
    val hasPriority = priority != null
    val desc = task.description
    val hasDescription = !desc.isNullOrEmpty()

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
    val hasDeadline = !date.isNullOrEmpty() || !time.isNullOrEmpty()

    val isOverdue = !isCompleted && !overdueText.isNullOrEmpty()
    val showStatusRow = isCompleted || isOverdue
    val contentStartPadding = if (showCheckbox && onCheckedChange != null) 36.dp else 0.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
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

            if (hasPriority) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (isCompleted) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = priority.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // 1.5 Task Clarity Status (only if Needs Clarity)
        if (task.clarity == TaskClarity.NEEDS_CLARITY) {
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

        // 2. Description below title (muted text)
        if (hasDescription) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.6f else 0.8f),
                modifier = Modifier.padding(start = contentStartPadding)
            )
        }

        // 3. Deadline Row (Deadline Date, Time, and Delete Icon on right side)
        if (hasDeadline || onDeleteTask != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = contentStartPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!date.isNullOrEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = "Deadline Date",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.6f else 0.8f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.6f else 0.8f)
                    )
                }

                if (!time.isNullOrEmpty()) {
                    if (!date.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Icon(
                        imageVector = ClockIconVector,
                        contentDescription = "Deadline Time",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.6f else 0.8f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = time,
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

        // 4. Status Row (Overdue information or Completed status below deadline row)
        if (showStatusRow) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = contentStartPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isCompleted) {
                    val completedDateStr = task.completedAt?.let {
                        val date = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                        date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
                    }
                    val completedText = if (completedDateStr != null) "Completed on $completedDateStr" else "Completed"
                    
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFFE8F5E9)
                    ) {
                        Text(
                            text = completedText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (isOverdue) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = overdueText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StandardTaskCardContent(
    task: Task,
    overdueText: String?,
    showCheckbox: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    showTaskStatus: Boolean,
    onMoveToTodayPlan: (() -> Unit)?,
    onDeleteTask: (() -> Unit)?
) {
    val isCompleted = task.isCompleted
    val isOverdue = !overdueText.isNullOrEmpty()
    val priority = task.priority
    val hasPriority = priority != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // 1. Task Title & Priority Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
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

            if (hasPriority) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (isCompleted) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = priority.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCompleted) {
                            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // 1.5 Task Clarity Status (only if Needs Clarity)
        if (task.clarity == TaskClarity.NEEDS_CLARITY) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Needs Clarity",
                    tint = Color(0xFFF57C00),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Needs Clarity",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFF57C00),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        val desc = task.description
        val hasDescription = !desc.isNullOrEmpty()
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
        val hasDeadline = !date.isNullOrEmpty() || !time.isNullOrEmpty()

        // 2. Task Description
        if (hasDescription) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.7f else 1f)
            )
        }

        // 3. Deadline Date and Time & Overdue Badge
        if (hasDeadline || isOverdue) {
            val deadlineSpacerHeight = if (hasDescription) 6.dp else 8.dp
            Spacer(modifier = Modifier.height(deadlineSpacerHeight))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!date.isNullOrEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = "Deadline Date",
                        modifier = Modifier.size(16.dp),
                        tint = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.7f else 1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = date,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.7f else 1f)
                    )
                }

                if (!time.isNullOrEmpty()) {
                    if (!date.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.width(16.dp))
                    }
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Deadline Time",
                        modifier = Modifier.size(16.dp),
                        tint = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.7f else 1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = time,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isCompleted) 0.7f else 1f)
                    )
                }

                if (isOverdue && overdueText != null) {
                    if (!date.isNullOrEmpty() || !time.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.width(12.dp))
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

        // 4. Bottom row: Checkbox, Status badge / Move to Today's Plan, Delete Icon
        if (showCheckbox || showTaskStatus || onDeleteTask != null) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showCheckbox && onCheckedChange != null) {
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = onCheckedChange,
                        modifier = Modifier.offset(x = (-12).dp)
                    )
                }

                if (showTaskStatus) {
                    val todayIso = remember { LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) }
                    val isInTodayPlan = task.isIncludedInToday || (!rawDate.isNullOrEmpty() && rawDate <= todayIso)
                    when {
                        isCompleted -> {
                            val completedDateStr = task.completedAt?.let {
                                val date = Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                                date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
                            }
                            val completedText = if (completedDateStr != null) "Completed on $completedDateStr" else "Completed"
                            
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFE8F5E9),
                                contentColor = Color(0xFF2E7D32)
                            ) {
                                Text(
                                    text = completedText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        isInTodayPlan -> {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ) {
                                Text(
                                    text = "In Today's Plan",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        else -> {
                            if (onMoveToTodayPlan != null) {
                                Button(
                                    onClick = onMoveToTodayPlan,
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text(
                                        text = "Move to Today's Plan",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }

                // Priority was moved to the top row

                Spacer(modifier = Modifier.weight(1f))

                if (onDeleteTask != null) {
                    IconButton(
                        onClick = onDeleteTask,
                        modifier = Modifier.offset(x = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete Task",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
