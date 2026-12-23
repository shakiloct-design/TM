package com.taskmanager.app

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.taskmanager.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TaskManagerApp : Application(), DefaultLifecycleObserver {

    lateinit var container: AppContainer
        private set

    private val _shouldLockOnResume = MutableStateFlow(false)
    val shouldLockOnResume: StateFlow<Boolean> = _shouldLockOnResume.asStateFlow()

    override fun onCreate() {
        super<Application>.onCreate()
        container = AppContainer(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStop(owner: LifecycleOwner) {
        // Trigger app lock whenever the app leaves the foreground.
        _shouldLockOnResume.value = true
    }

    fun consumeLockTrigger() {
        _shouldLockOnResume.value = false
    }
}
