package com.kartheek.donext.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kartheek.donext.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsState(
    val motivationalHeadline: String = SettingsRepository.DEFAULT_MOTIVATIONAL_HEADLINE,
    val customHeadlineInput: String = "",
    val overdueNotificationTime: String = SettingsRepository.DEFAULT_OVERDUE_NOTIFICATION_TIME,
    val isSavedMessageVisible: Boolean = false
)

sealed interface SettingsIntent {
    data class HeadlineInputChanged(val text: String) : SettingsIntent
    data object SaveHeadlineClicked : SettingsIntent
    data object ResetHeadlineClicked : SettingsIntent
    data class OverdueNotificationTimeSelected(val time: String) : SettingsIntent
}

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.motivationalHeadline.collect { headline ->
                _state.update {
                    it.copy(
                        motivationalHeadline = headline,
                        customHeadlineInput = headline
                    )
                }
            }
        }
        viewModelScope.launch {
            settingsRepository.overdueNotificationTime.collect { notificationTime ->
                _state.update {
                    it.copy(overdueNotificationTime = notificationTime)
                }
            }
        }
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.HeadlineInputChanged -> {
                _state.update { it.copy(customHeadlineInput = intent.text) }
            }
            SettingsIntent.SaveHeadlineClicked -> {
                viewModelScope.launch {
                    settingsRepository.setMotivationalHeadline(_state.value.customHeadlineInput)
                    _state.update { it.copy(isSavedMessageVisible = true) }
                }
            }
            SettingsIntent.ResetHeadlineClicked -> {
                viewModelScope.launch {
                    settingsRepository.resetMotivationalHeadline()
                    _state.update { it.copy(isSavedMessageVisible = true) }
                }
            }
            is SettingsIntent.OverdueNotificationTimeSelected -> {
                viewModelScope.launch {
                    settingsRepository.setOverdueNotificationTime(intent.time)
                }
            }
        }
    }
}
