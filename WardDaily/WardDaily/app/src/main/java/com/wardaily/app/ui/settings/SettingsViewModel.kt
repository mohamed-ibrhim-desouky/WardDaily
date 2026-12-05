package com.wardaily.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.wardaily.app.AppContainer
import com.wardaily.app.WardDailyApplication
import com.wardaily.app.data.prefs.AppSettings
import com.wardaily.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val container: AppContainer) : ViewModel() {
    private val store = container.settings

    val settings: StateFlow<AppSettings> =
        store.flow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setHaptics(value: Boolean) {
        viewModelScope.launch { store.setHaptics(value) }
    }

    fun setReminderEnabled(kind: Int, enabled: Boolean) {
        viewModelScope.launch {
            store.setEnabled(kind, enabled)
            ReminderScheduler.apply(container.context, store.flow.first())
        }
    }

    fun setReminderTime(kind: Int, hour: Int, minute: Int) {
        viewModelScope.launch {
            store.setTime(kind, hour, minute)
            ReminderScheduler.apply(container.context, store.flow.first())
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { SettingsViewModel((this[APPLICATION_KEY] as WardDailyApplication).container) }
        }
    }
}
