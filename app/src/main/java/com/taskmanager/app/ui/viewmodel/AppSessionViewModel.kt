package com.taskmanager.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.taskmanager.app.di.AppContainer
import com.taskmanager.app.domain.model.ThemeMode
import com.taskmanager.app.security.BiometricAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppSessionUiState(
    val isLoading: Boolean = true,
    val isSetupComplete: Boolean = false,
    val isUnlocked: Boolean = false,
    val biometricEnabled: Boolean = false,
    val biometricAvailability: BiometricAvailability = BiometricAvailability.UNAVAILABLE,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val authError: String? = null
)

class AppSessionViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AppSessionUiState(
            biometricAvailability = container.biometricAuthManager.checkAvailability()
        )
    )
    val uiState: StateFlow<AppSessionUiState> = _uiState.asStateFlow()

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            container.settingsRepository.observeSettings().collect { settings ->
                val configured = settings != null && settings.passwordHash.isNotBlank()
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isSetupComplete = configured,
                        isUnlocked = if (!configured) false else state.isUnlocked,
                        biometricEnabled = settings?.biometricEnabled ?: false,
                        themeMode = settings?.themeMode ?: ThemeMode.LIGHT
                    )
                }
            }
        }
    }

    fun completeSetup(password: String, enableBiometrics: Boolean) {
        viewModelScope.launch {
            container.settingsRepository.completeFirstTimeSetup(password, enableBiometrics)
            _uiState.update {
                it.copy(
                    isSetupComplete = true,
                    isUnlocked = true,
                    biometricEnabled = enableBiometrics,
                    authError = null
                )
            }
        }
    }

    fun unlockWithPassword(password: String) {
        viewModelScope.launch {
            val valid = container.settingsRepository.verifyPassword(password)
            if (valid) {
                _uiState.update { it.copy(isUnlocked = true, authError = null) }
            } else {
                _uiState.update { it.copy(authError = "Incorrect password. Please try again.") }
            }
        }
    }

    fun unlockWithBiometricSuccess() {
        _uiState.update { it.copy(isUnlocked = true, authError = null) }
    }

    fun setAuthError(message: String?) {
        _uiState.update { it.copy(authError = message) }
    }

    fun lockIfConfigured() {
        _uiState.update { state ->
            if (state.isSetupComplete) state.copy(isUnlocked = false, authError = null)
            else state
        }
    }

    fun onDatabaseErasedAndRebuilt() {
        _uiState.update {
            AppSessionUiState(
                isLoading = false,
                isSetupComplete = false,
                isUnlocked = false,
                biometricEnabled = false,
                biometricAvailability = container.biometricAuthManager.checkAvailability(),
                themeMode = ThemeMode.LIGHT
            )
        }
        observeSettings()
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AppSessionViewModel(container) as T
                }
            }
    }
}
