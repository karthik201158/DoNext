package com.kartheek.donext.ui.editjourney

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditJourneyScreen(
    viewModel: EditJourneyViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is EditJourneyEffect.NavigateBack -> onNavigateBack()
                is EditJourneyEffect.ShowError -> {
                    // Could show a snackbar here
                }
            }
        }
    }

    BackHandler {
        viewModel.onIntent(EditJourneyIntent.CancelClicked)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edit Journey",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(EditJourneyIntent.CancelClicked) }) {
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
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Journey Name Input
                Column {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = { viewModel.onIntent(EditJourneyIntent.JourneyNameChanged(it)) },
                        label = { Text("Journey Name *") },
                        placeholder = { Text("What do you want to achieve?") },
                        isError = state.nameError != null,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.nameError != null) {
                        Text(
                            text = state.nameError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }

                // Description Input
                OutlinedTextField(
                    value = state.description,
                    onValueChange = { viewModel.onIntent(EditJourneyIntent.DescriptionChanged(it)) },
                    label = { Text("Description (optional)") },
                    placeholder = { Text("Add a short description (optional)") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Journey Creation Date
                val creationDate = remember(state.originalJourney?.createdAt) {
                    state.originalJourney?.createdAt?.let {
                        if (it > 0L) {
                            Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
                        } else null
                    }
                }
                if (creationDate != null) {
                    val formattedCreationDate = remember(creationDate) {
                        creationDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH))
                    }
                    Text(
                        text = "Journey Creation Date: $formattedCreationDate",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                // Error Message Card (if database saving fails)
                if (state.errorMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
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
                            Text(
                                text = state.errorMessage!!,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { viewModel.onIntent(EditJourneyIntent.DismissErrorClicked) }
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Save Changes Button
                Button(
                    onClick = { viewModel.onIntent(EditJourneyIntent.SaveJourneyClicked) },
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

                // Cancel Button
                OutlinedButton(
                    onClick = { viewModel.onIntent(EditJourneyIntent.CancelClicked) },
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

    // Unsaved Changes Confirmation Dialog
    if (state.showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(EditJourneyIntent.DismissDiscardDialogClicked) },
            title = { Text("Discard changes?") },
            text = { Text("Are you sure you want to discard your unsaved journey details?") },
            confirmButton = {
                TextButton(onClick = { viewModel.onIntent(EditJourneyIntent.ConfirmDiscardClicked) }) {
                    Text("Discard", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onIntent(EditJourneyIntent.DismissDiscardDialogClicked) }) {
                    Text("Keep Editing")
                }
            }
        )
    }
}
