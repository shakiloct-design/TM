package com.taskmanager.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taskmanager.app.domain.model.ThemeMode
import com.taskmanager.app.ui.navigation.TaskManagerRoot
import com.taskmanager.app.ui.theme.TaskManagerTheme
import com.taskmanager.app.ui.viewmodel.AppSessionViewModel

/**
 * Extends FragmentActivity because androidx.biometric.BiometricPrompt requires it.
 */
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as TaskManagerApp

        setContent {
            val sessionViewModel: AppSessionViewModel = viewModel(
                factory = AppSessionViewModel.factory(app.container)
            )
            val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
            val shouldLock by app.shouldLockOnResume.collectAsStateWithLifecycle()

            LaunchedEffect(shouldLock) {
                if (shouldLock) {
                    sessionViewModel.lockIfConfigured()
                    app.consumeLockTrigger()
                }
            }

            val darkTheme = when (sessionState.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            TaskManagerTheme(darkTheme = darkTheme) {
                TaskManagerRoot(
                    appContainer = app.container,
                    sessionViewModel = sessionViewModel,
                    activity = this
                )
            }
        }
    }
}
