package com.kartheek.donext.ui.edittask

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Priority
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.Task
import com.kartheek.donext.model.TaskClarity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun EditTaskScreen(
    viewModel: EditTaskViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToAddJourney: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is EditTaskEffect.NavigateBack -> onNavigateBack()
                is EditTaskEffect.ShowError -> {}
            }
        }
    }

    BackHandler {
        viewModel.onIntent(EditTaskIntent.CancelClicked)
    }

    EditTaskContent(
        state = state,
        onIntent = viewModel::onIntent,
        onNavigateToAddJourney = onNavigateToAddJourney
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskContent(
    state: EditTaskState,
    onIntent: (EditTaskIntent) -> Unit,
    onNavigateToAddJourney: () -> Unit = {}
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edit Task",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onIntent(EditTaskIntent.CancelClicked) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onIntent(EditTaskIntent.SaveTaskClicked) },
                        enabled = !state.isSaving && state.title.isNotBlank() && state.hasChanges
                    ) {
                        Text(
                            text = "Save",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(2.dp))

                // 1. Task Title & Description Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Task Details",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        OutlinedTextField(
                            value = state.title,
                            onValueChange = { onIntent(EditTaskIntent.TitleChanged(it)) },
                            label = { Text("Task Title *") },
                            placeholder = { Text("What do you want to accomplish?") },
                            isError = state.titleError != null,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        val titleError = state.titleError
                        if (titleError != null) {
                            Text(
                                text = titleError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }

                        OutlinedTextField(
                            value = state.description,
                            onValueChange = { onIntent(EditTaskIntent.DescriptionChanged(it)) },
                            label = { Text("Description (optional)") },
                            placeholder = { Text("Add details or notes...") },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 2. Organization Section (Repeat & Journey)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Organization",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 1. Repeat Option Selector (FIRST)
                        var repeatExpanded by remember { mutableStateOf(false) }
                        val repeatOptions = mapOf(
                            RepeatFrequency.NONE to "Does not repeat",
                            RepeatFrequency.DAILY to "Every day",
                            RepeatFrequency.WEEKLY to "Every week",
                            RepeatFrequency.MONTHLY to "Every month"
                        )
                        ExposedDropdownMenuBox(
                            expanded = repeatExpanded,
                            onExpandedChange = { repeatExpanded = !repeatExpanded }
                        ) {
                            OutlinedTextField(
                                value = repeatOptions[state.repeatFrequency] ?: "Does not repeat",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Repeat") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = repeatExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = repeatExpanded,
                                onDismissRequest = { repeatExpanded = false }
                            ) {
                                repeatOptions.forEach { (freq, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            onIntent(EditTaskIntent.RepeatFrequencySelected(freq))
                                            repeatExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // 2. Journey Dropdown Selector (Only if task does not repeat)
                        if (state.repeatFrequency == RepeatFrequency.NONE) {
                            JourneyDropdownSelector(
                                selectedJourneyId = state.selectedJourneyId,
                                journeys = state.availableJourneys,
                                onJourneySelected = { onIntent(EditTaskIntent.JourneySelected(it)) },
                                onAddJourneyClicked = onNavigateToAddJourney
                            )
                        }
                    }
                }

                // 3. Priority & Clarity Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Priority & Clarity",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Priority Color Chips
                        Column {
                            Text(
                                text = "Priority",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Priority.entries.forEach { priority ->
                                    val isSelected = state.priority == priority
                                    val (containerCol, contentCol) = when (priority) {
                                        Priority.HIGH -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
                                        Priority.MEDIUM -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                                        Priority.LOW -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                                    }

                                    Surface(
                                        onClick = {
                                            val newPriority = if (isSelected) null else priority
                                            onIntent(EditTaskIntent.PrioritySelected(newPriority))
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) containerCol else MaterialTheme.colorScheme.surface,
                                        border = if (isSelected) null else CardDefaults.outlinedCardBorder(),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Text(
                                                text = priority.name.lowercase().replaceFirstChar { it.uppercase() },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) contentCol else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Task Clarity Selection
                        if (state.repeatFrequency == RepeatFrequency.NONE) {
                            Column {
                                Text(
                                    text = "Task Clarity",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val isClearSelected = state.clarity == TaskClarity.CLEAR
                                    OutlinedCard(
                                        onClick = { onIntent(EditTaskIntent.ClaritySelected(TaskClarity.CLEAR)) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.outlinedCardColors(
                                            containerColor = if (isClearSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                        ),
                                        border = CardDefaults.outlinedCardBorder().copy(
                                            brush = SolidColor(
                                                if (isClearSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                            )
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalAlignment = Alignment.Start
                                        ) {
                                            Icon(
                                                imageVector = if (isClearSelected) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isClearSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Clear",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isClearSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Actionable task",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isClearSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    val isNeedsClaritySelected = state.clarity == TaskClarity.NEEDS_CLARITY
                                    OutlinedCard(
                                        onClick = { onIntent(EditTaskIntent.ClaritySelected(TaskClarity.NEEDS_CLARITY)) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.outlinedCardColors(
                                            containerColor = if (isNeedsClaritySelected) Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surface
                                        ),
                                        border = CardDefaults.outlinedCardBorder().copy(
                                            brush = SolidColor(
                                                if (isNeedsClaritySelected) Color(0xFFF57C00) else MaterialTheme.colorScheme.outline
                                            )
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalAlignment = Alignment.Start
                                        ) {
                                            Icon(
                                                imageVector = if (isNeedsClaritySelected) Icons.Filled.Info else Icons.Outlined.Info,
                                                contentDescription = null,
                                                tint = if (isNeedsClaritySelected) Color(0xFFF57C00) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Needs Clarity",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isNeedsClaritySelected) Color(0xFFE65100) else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Needs definition",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isNeedsClaritySelected) Color(0xFFE65100).copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Scheduling Section Card (Deadline Date, Time, Today's Plan)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Scheduling",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Side-by-side Date & Time Pickers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Date Selector Card
                            if (state.repeatFrequency == RepeatFrequency.NONE) {
                                val formattedDate = remember(state.scheduledDate) {
                                    state.scheduledDate?.let { dateStr ->
                                        try {
                                            LocalDate.parse(dateStr).format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
                                        } catch (_: Exception) {
                                            dateStr
                                        }
                                    }
                                }
                                OutlinedCard(
                                    onClick = { showDatePicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DateRange,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column {
                                                Text(
                                                    text = "Deadline",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = formattedDate ?: "Select Date",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (state.scheduledDate != null) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (state.scheduledDate != null) {
                                            IconButton(
                                                onClick = { onIntent(EditTaskIntent.DateSelected(null)) },
                                                modifier = Modifier.size(20.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Clear,
                                                    contentDescription = "Clear date",
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Time Selector Card
                            OutlinedCard(
                                onClick = { showTimePicker = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text(
                                                text = "Time",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = state.scheduledTime ?: "Select Time",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (state.scheduledTime != null) FontWeight.SemiBold else FontWeight.Normal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (state.scheduledTime != null) {
                                        IconButton(
                                            onClick = { onIntent(EditTaskIntent.TimeSelected(null)) },
                                            modifier = Modifier.size(20.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Clear time",
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Add to Today's Plan Toggle
                        if (state.repeatFrequency == RepeatFrequency.NONE) {
                            val isFutureDate = remember(state.scheduledDate) {
                                if (state.scheduledDate == null) false
                                else try {
                                    LocalDate.parse(state.scheduledDate).isAfter(LocalDate.now())
                                } catch (_: Exception) {
                                    false
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = CardDefaults.outlinedCardBorder(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "Add to Today's Plan",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            val subtitle = if (isFutureDate) {
                                                "Will appear in My Day on deadline date"
                                            } else {
                                                "Task will appear in My Day screen"
                                            }
                                            Text(
                                                text = subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = state.isIncludedInToday,
                                        onCheckedChange = { onIntent(EditTaskIntent.TodayPlanToggled(it)) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Task Creation Date info
                val creationDate = state.originalTask?.createdAt?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                } ?: LocalDate.now()

                val formattedCreationDate = remember(creationDate) {
                    creationDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy"))
                }

                Text(
                    text = "Task Creation Date: $formattedCreationDate",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Primary & Secondary Action Buttons
                Button(
                    onClick = { onIntent(EditTaskIntent.SaveTaskClicked) },
                    enabled = !state.isSaving && state.hasChanges,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Save Changes",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onIntent(EditTaskIntent.CancelClicked) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedDateMillis = datePickerState.selectedDateMillis
                        if (selectedDateMillis != null) {
                            val localDate = Instant.ofEpochMilli(selectedDateMillis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                            onIntent(EditTaskIntent.DateSelected(localDate.format(DateTimeFormatter.ISO_LOCAL_DATE)))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Time Picker Dialog
    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(is24Hour = false)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formattedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                            .format(DateTimeFormatter.ofPattern("hh:mm a"))
                        onIntent(EditTaskIntent.TimeSelected(formattedTime))
                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            }
        )
    }

    // Unsaved Changes Confirmation Dialog
    if (state.showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(EditTaskIntent.DismissDiscardDialogClicked) },
            title = { Text("Discard Changes?") },
            text = { Text("You have unsaved changes. Are you sure you want to leave?") },
            confirmButton = {
                TextButton(onClick = { onIntent(EditTaskIntent.ConfirmDiscardClicked) }) {
                    Text("Discard", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(EditTaskIntent.DismissDiscardDialogClicked) }) {
                    Text("Keep Editing")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JourneyDropdownSelector(
    selectedJourneyId: String,
    journeys: List<Journey>,
    onJourneySelected: (String) -> Unit,
    onAddJourneyClicked: () -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedJourney = journeys.find { it.id == selectedJourneyId } ?: Journey.OTHER_TASKS

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedJourney.name,
            onValueChange = {},
            readOnly = true,
            label = { Text("Journey") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            journeys.forEach { journey ->
                DropdownMenuItem(
                    text = { Text(journey.name) },
                    onClick = {
                        onJourneySelected(journey.id)
                        expanded = false
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Add New Journey",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                onClick = {
                    expanded = false
                    onAddJourneyClicked()
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditTaskScreenPreview() {
    MaterialTheme {
        EditTaskContent(
            state = EditTaskState(
                isLoading = false,
                title = "Refactor Database Schema",
                description = "Update entities and migrations for Multiplatform support",
                availableJourneys = listOf(
                    Journey.OTHER_TASKS,
                    Journey(id = "j1", name = "Core Engine Refactor", createdAt = 0L)
                ),
                selectedJourneyId = "j1",
                priority = Priority.MEDIUM,
                clarity = TaskClarity.CLEAR,
                scheduledDate = "2026-04-25",
                scheduledTime = "04:00 PM",
                isIncludedInToday = true,
                hasChanges = true,
                originalTask = Task(
                    id = "1",
                    title = "Refactor Database Schema",
                    createdAt = 1704067200000L,
                    updatedAt = 1704067200000L
                )
            ),
            onIntent = {},
            onNavigateToAddJourney = {}
        )
    }
}
