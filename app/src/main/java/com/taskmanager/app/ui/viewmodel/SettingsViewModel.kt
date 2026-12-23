package com.taskmanager.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.di.AppContainer
import com.taskmanager.app.domain.model.ThemeMode
import com.taskmanager.app.security.BiometricAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val currentMonthIso: String = "",
    val biometricEnabled: Boolean = false,
    val biometricAvailability: BiometricAvailability = BiometricAvailability.UNAVAILABLE,
    val themeMode: ThemeMode = ThemeMode.LIGHT
)

class SettingsViewModel(
    private val container: AppContainer
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        container.monthlyCycleRepository.observeActiveCycle(),
        container.settingsRepository.observeSettings()
    ) { cycle, settings ->
        SettingsUiState(
            currentMonthIso = cycle?.monthYear ?: "",
            biometricEnabled = settings?.biometricEnabled ?: false,
            biometricAvailability = container.biometricAuthManager.checkAvailability(),
            themeMode = settings?.themeMode ?: ThemeMode.LIGHT
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    fun clearFeedback() {
        _feedback.value = null
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            container.settingsRepository.setThemeMode(mode)
        }
    }

    fun verifyPasswordAndSetBiometric(password: String, enable: Boolean, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val valid = container.settingsRepository.verifyPassword(password)
            if (valid) {
                container.settingsRepository.setBiometricEnabled(enable)
                _feedback.value = if (enable) "Biometric unlock enabled." else "Biometric unlock disabled."
            } else {
                _feedback.value = "Incorrect password."
            }
            onResult(valid)
        }
    }

    fun changePassword(current: String, next: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = container.settingsRepository.changePassword(current, next)
            _feedback.value = if (ok) "Password updated." else "Current password is incorrect."
            onResult(ok)
        }
    }

    fun startNewMonth(newMonthIso: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            container.resetMonthlyCycleUseCase(newMonthIso)
            onComplete()
        }
    }

    fun eraseAllDataPermanently(onComplete: () -> Unit) {
        viewModelScope.launch {
            container.eraseAllAppDataPermanently()
            onComplete()
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(container) as T
                }
            }
    }
}
