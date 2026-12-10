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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kartheek.donext.model.Journey
import com.kartheek.donext.model.Priority
import com.kartheek.donext.model.RepeatFrequency
import com.kartheek.donext.model.TaskClarity
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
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
                is EditTaskEffect.ShowError -> {
                    // Could show a snackbar here, keeping it simple for now
                }
            }
        }
    }

    BackHandler {
        viewModel.onIntent(EditTaskIntent.CancelClicked)
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    
    val originalTask = state.originalTask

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
                    IconButton(onClick = { viewModel.onIntent(EditTaskIntent.CancelClicked) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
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
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Task Title Input
                Column {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = { viewModel.onIntent(EditTaskIntent.TitleChanged(it)) },
                        label = { Text("Task Title *") },
                        placeholder = { Text("What do you want to accomplish?") },
                        isError = state.titleError != null,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.titleError != null) {
                        Text(
                            text = state.titleError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }

                // Task Description Input
                OutlinedTextField(
                    value = state.description,
                    onValueChange = { viewModel.onIntent(EditTaskIntent.DescriptionChanged(it)) },
                    label = { Text("Description (optional)") },
                    placeholder = { Text("Add details or notes...") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Task Clarity Selection
                if (state.repeatFrequency == RepeatFrequency.NONE) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Task Clarity",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isClearSelected = state.clarity == TaskClarity.CLEAR
                            OutlinedCard(
                                onClick = { viewModel.onIntent(EditTaskIntent.ClaritySelected(TaskClarity.CLEAR)) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.outlinedCardColors(
                                    containerColor = if (isClearSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                border = CardDefaults.outlinedCardBorder(
                                    enabled = true
                                ).copy(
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
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isClearSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "I know exactly what I need to do.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isClearSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
    
                            val isNeedsClaritySelected = state.clarity == TaskClarity.NEEDS_CLARITY
                            OutlinedCard(
                                onClick = { viewModel.onIntent(EditTaskIntent.ClaritySelected(TaskClarity.NEEDS_CLARITY)) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.outlinedCardColors(
                                    containerColor = if (isNeedsClaritySelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                border = CardDefaults.outlinedCardBorder(
                                    enabled = true
                                ).copy(
                                    brush = SolidColor(
                                        if (isNeedsClaritySelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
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
                                        tint = if (isNeedsClaritySelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Needs Clarity",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isNeedsClaritySelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "I haven't clearly defined what I need to do.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isNeedsClaritySelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Journey Dropdown Selector
                if (state.repeatFrequency != RepeatFrequency.NONE) {
                    OutlinedTextField(
                        value = Journey.REPEATED_TASKS_NAME,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Journey") },
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    JourneyDropdownSelector(
                        selectedJourneyId = state.selectedJourneyId,
                        journeys = state.availableJourneys,
                        onJourneySelected = { viewModel.onIntent(EditTaskIntent.JourneySelected(it)) },
                        onAddJourneyClicked = onNavigateToAddJourney
                    )
                }

                // Repeat Option Selector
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
                                    viewModel.onIntent(EditTaskIntent.RepeatFrequencySelected(freq))
                                    repeatExpanded = false
                                }
                            )
                        }
                    }
                }
                
                // Priority Selector
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Priority (optional)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Priority.entries.forEach { priority ->
                            val isSelected = state.priority == priority
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val newPriority = if (isSelected) null else priority
                                    viewModel.onIntent(EditTaskIntent.PrioritySelected(newPriority))
                                },
                                label = { Text(priority.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Date Selection Card Field
            if (state.repeatFrequency == RepeatFrequency.NONE) {
                OutlinedCard(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Select Date",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "Deadline",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val formattedDate = remember(state.scheduledDate) {
                                    state.scheduledDate?.let { dateStr ->
                                        try {
                                            LocalDate.parse(dateStr).format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))
                                        } catch (_: Exception) {
                                            dateStr
                                        }
                                    }
                                }
                                Text(
                                    text = formattedDate ?: "No date selected",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (state.scheduledDate != null) FontWeight.Medium else FontWeight.Normal
                                )
                            }
                        }
                        if (state.scheduledDate != null) {
                            IconButton(onClick = { viewModel.onIntent(EditTaskIntent.DateSelected(null)) }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear date"
                                )
                            }
                        }
                    }
                }
            }

            // Time Selection Card Field
            OutlinedCard(
                onClick = { showTimePicker = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Select Time",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "Time",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = state.scheduledTime ?: "No time selected",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (state.scheduledTime != null) FontWeight.Medium else FontWeight.Normal
                                )
                            }
                        }
                        if (state.scheduledTime != null) {
                            IconButton(onClick = { viewModel.onIntent(EditTaskIntent.TimeSelected(null)) }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear time"
                                )
                            }
                        }
                    }
                }

                val creationDate = originalTask?.createdAt?.let {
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

                // Add to Today's Plan Toggle Card
            val isTodayOrNoDate = remember(state.scheduledDate) {
                if (state.scheduledDate == null) true
                else try {
                    LocalDate.parse(state.scheduledDate).isEqual(LocalDate.now())
                } catch (_: Exception) {
                    false
                }
            }

            if (state.repeatFrequency == RepeatFrequency.NONE) {
                OutlinedCard(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Add to Today's Plan",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isTodayOrNoDate) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                            Text(
                                text = if (isTodayOrNoDate) "Task will appear in My Day screen" else "Only available when deadline is Today",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isTodayOrNoDate) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            )
                        }
                        Switch(
                            checked = state.isIncludedInToday,
                            onCheckedChange = { viewModel.onIntent(EditTaskIntent.TodayPlanToggled(it)) },
                            enabled = isTodayOrNoDate
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons
                Button(
                    onClick = { viewModel.onIntent(EditTaskIntent.SaveTaskClicked) },
                    enabled = !state.isSaving,
                    shape = RoundedCornerShape(12.dp),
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
                    onClick = { viewModel.onIntent(EditTaskIntent.CancelClicked) },
                    shape = RoundedCornerShape(12.dp),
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
                            viewModel.onIntent(EditTaskIntent.DateSelected(localDate.format(DateTimeFormatter.ISO_LOCAL_DATE)))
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
                        viewModel.onIntent(EditTaskIntent.TimeSelected(formattedTime))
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
            onDismissRequest = { viewModel.onIntent(EditTaskIntent.DismissDiscardDialogClicked) },
            title = { Text("Discard Changes?") },
            text = { Text("You have unsaved changes. Are you sure you want to leave?") },
            confirmButton = {
                TextButton(onClick = { viewModel.onIntent(EditTaskIntent.ConfirmDiscardClicked) }) {
                    Text("Discard", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onIntent(EditTaskIntent.DismissDiscardDialogClicked) }) {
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
