package com.taskmanager.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.taskmanager.app.di.AppContainer
import com.taskmanager.app.domain.model.TaskType
import com.taskmanager.app.ui.screens.DashboardScreen
import com.taskmanager.app.ui.screens.EraseAllDataScreen
import com.taskmanager.app.ui.screens.GlobalMonthlyTaskScreen
import com.taskmanager.app.ui.screens.ManageTasksScreen
import com.taskmanager.app.ui.screens.NewMonthResetScreen
import com.taskmanager.app.ui.screens.SettingsScreen
import com.taskmanager.app.ui.screens.SetupScreen
import com.taskmanager.app.ui.screens.SiteListScreen
import com.taskmanager.app.ui.screens.SiteTaskDetailScreen
import com.taskmanager.app.ui.screens.TaskWiseStatusScreen
import com.taskmanager.app.ui.screens.UnlockScreen
import com.taskmanager.app.ui.viewmodel.AppSessionViewModel
import com.taskmanager.app.ui.viewmodel.DashboardViewModel
import com.taskmanager.app.ui.viewmodel.GlobalTaskViewModel
import com.taskmanager.app.ui.viewmodel.ManageTasksViewModel
import com.taskmanager.app.ui.viewmodel.SettingsViewModel
import com.taskmanager.app.ui.viewmodel.SiteDetailViewModel
import com.taskmanager.app.ui.viewmodel.SiteListViewModel
import com.taskmanager.app.ui.viewmodel.TaskWiseViewModel

object Routes {
    const val DASHBOARD = "dashboard"
    const val SITES = "sites"
    const val SITE_DETAIL = "site_detail/{siteId}"
    const val TASK_WISE = "task_wise/{taskId}"
    const val GLOBAL_TASK = "global_task/{taskId}"
    const val MANAGE_TASKS = "manage_tasks"
    const val SETTINGS = "settings"
    const val NEW_MONTH_RESET = "new_month_reset"
    const val ERASE_ALL = "erase_all"

    fun siteDetail(siteId: Long) = "site_detail/$siteId"
    fun taskWise(taskId: Long) = "task_wise/$taskId"
    fun globalTask(taskId: Long) = "global_task/$taskId"
}

@Composable
fun TaskManagerRoot(
    appContainer: AppContainer,
    sessionViewModel: AppSessionViewModel,
    activity: FragmentActivity
) {
    val session by sessionViewModel.uiState.collectAsStateWithLifecycle()

    when {
        session.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        // Screen 1: First-time setup
        !session.isSetupComplete -> {
            SetupScreen(
                biometricAvailability = session.biometricAvailability,
                onCompleteSetup = { pw, bio -> sessionViewModel.completeSetup(pw, bio) }
            )
        }

        // Screen 2: App lock / biometric unlock
        !session.isUnlocked -> {
            UnlockScreen(
                biometricEnabled = session.biometricEnabled,
                authError = session.authError,
                onPasswordUnlock = { pw -> sessionViewModel.unlockWithPassword(pw) },
                onRequestBiometric = {
                    appContainer.biometricAuthManager.authenticate(
                        activity = activity,
                        onSuccess = { sessionViewModel.unlockWithBiometricSuccess() },
                        onFallbackToPassword = { sessionViewModel.setAuthError(null) },
                        onError = { msg -> sessionViewModel.setAuthError(msg) }
                    )
                },
                onClearError = { sessionViewModel.setAuthError(null) }
            )
        }

        // Authenticated App Shell (Screens 3–11)
        else -> {
            TaskManagerNavHost(
                appContainer = appContainer,
                sessionViewModel = sessionViewModel
            )
        }
    }
}

@Composable
private fun TaskManagerNavHost(
    appContainer: AppContainer,
    sessionViewModel: AppSessionViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD
    ) {
        composable(Routes.DASHBOARD) {
            val vm: DashboardViewModel = viewModel(factory = DashboardViewModel.factory(appContainer))
            val summary by vm.dashboardState.collectAsStateWithLifecycle()
            DashboardScreen(
                summary = summary,
                onOpenTask = { card ->
                    if (card.type == TaskType.GLOBAL) {
                        navController.navigate(Routes.globalTask(card.taskId))
                    } else {
                        navController.navigate(Routes.taskWise(card.taskId))
                    }
                },
                onOpenSites = { navController.navigate(Routes.SITES) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenNewMonth = { navController.navigate(Routes.NEW_MONTH_RESET) },
                onLoadDebugDemoSites = { vm.loadDebugDemoSites() }
            )
        }

        composable(Routes.SITES) {
            val vm: SiteListViewModel = viewModel(factory = SiteListViewModel.factory(appContainer))
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            SiteListScreen(
                uiState = uiState,
                onSearchChange = vm::onSearchQueryChange,
                onOpenSiteDetail = { siteId -> navController.navigate(Routes.siteDetail(siteId)) },
                onSaveSite = vm::saveSite,
                onToggleActive = vm::toggleSiteActive,
                onDeleteSite = vm::deleteSite,
                onSeedDemoSites = vm::seedDemoSites,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.SITE_DETAIL,
            arguments = listOf(navArgument("siteId") { type = NavType.LongType })
        ) { entry ->
            val siteId = entry.arguments?.getLong("siteId") ?: return@composable
            val vm: SiteDetailViewModel = viewModel(
                key = "site_$siteId",
                factory = SiteDetailViewModel.factory(appContainer, siteId)
            )
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            SiteTaskDetailScreen(
                uiState = uiState,
                onSetTaskCompleted = vm::setTaskCompleted,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.TASK_WISE,
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { entry ->
            val taskId = entry.arguments?.getLong("taskId") ?: return@composable
            val vm: TaskWiseViewModel = viewModel(
                key = "task_$taskId",
                factory = TaskWiseViewModel.factory(appContainer, taskId)
            )
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            TaskWiseStatusScreen(
                uiState = uiState,
                onFilterChange = vm::setFilter,
                onSetSiteTaskCompleted = vm::setSiteTaskCompleted,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.GLOBAL_TASK,
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { entry ->
            val taskId = entry.arguments?.getLong("taskId") ?: return@composable
            val vm: GlobalTaskViewModel = viewModel(
                key = "global_$taskId",
                factory = GlobalTaskViewModel.factory(appContainer, taskId)
            )
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            GlobalMonthlyTaskScreen(
                uiState = uiState,
                onSetCompleted = vm::setCompleted,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MANAGE_TASKS) {
            val vm: ManageTasksViewModel = viewModel(factory = ManageTasksViewModel.factory(appContainer))
            val tasks by vm.tasks.collectAsStateWithLifecycle()
            ManageTasksScreen(
                tasks = tasks,
                onAddTask = vm::addTask,
                onRenameTask = vm::renameTask,
                onToggleEnabled = vm::toggleEnabled,
                onMoveUp = vm::moveUp,
                onMoveDown = vm::moveDown,
                onDeleteTask = vm::deleteTask,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(appContainer))
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val feedback by vm.feedback.collectAsStateWithLifecycle()
            SettingsScreen(
                uiState = uiState,
                feedback = feedback,
                onClearFeedback = vm::clearFeedback,
                onThemeChange = vm::setThemeMode,
                onVerifyAndToggleBiometric = vm::verifyPasswordAndSetBiometric,
                onChangePassword = vm::changePassword,
                onOpenManageTasks = { navController.navigate(Routes.MANAGE_TASKS) },
                onOpenNewMonthReset = { navController.navigate(Routes.NEW_MONTH_RESET) },
                onOpenEraseAll = { navController.navigate(Routes.ERASE_ALL) },
                onLockNow = { sessionViewModel.lockIfConfigured() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.NEW_MONTH_RESET) {
            val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(appContainer))
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            NewMonthResetScreen(
                currentMonthIso = uiState.currentMonthIso,
                onConfirmReset = { monthIso ->
                    vm.startNewMonth(monthIso) {
                        navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ERASE_ALL) {
            val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(appContainer))
            EraseAllDataScreen(
                onConfirmEraseAll = {
                    vm.eraseAllDataPermanently {
                        sessionViewModel.onDatabaseErasedAndRebuilt()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
