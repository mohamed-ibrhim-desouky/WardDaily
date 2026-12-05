package com.wardaily.app.ui.tasbeeh

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.wardaily.app.AppContainer
import com.wardaily.app.WardDailyApplication
import com.wardaily.app.data.db.DhikrTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TasbeehUiState(
    val options: List<DhikrTask> = emptyList(),
    val selected: DhikrTask? = null,
    val count: Int = 0,
    val target: Int = 100,
    val haptics: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class TasbeehViewModel(container: AppContainer) : ViewModel() {
    private val repo = container.repository
    private val selectedId = MutableStateFlow<String?>(null)

    private val today: StateFlow<LocalDate> =
        repo.todayFlow().stateIn(viewModelScope, SharingStarted.Eagerly, LocalDate.now())

    val uiState: StateFlow<TasbeehUiState> = combine(
        repo.tasks,
        selectedId,
        today.flatMapLatest { repo.observeSessions(it) },
        container.settings.flow
    ) { tasks, sel, sessions, settings ->
        // Only repetition-based tasks get a counter.
        val options = tasks.filter { it.target > 1 }
        val current = options.firstOrNull { it.id == sel } ?: options.firstOrNull()
        val session = sessions.firstOrNull { it.taskId == current?.id }
        TasbeehUiState(
            options = options,
            selected = current,
            count = session?.count ?: 0,
            target = session?.target ?: current?.target ?: 100,
            haptics = settings.haptics
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasbeehUiState())

    fun select(id: String) { selectedId.value = id }

    fun increment() {
        val task = uiState.value.selected ?: return
        viewModelScope.launch { repo.incrementTasbeeh(today.value, task) }
    }

    fun reset() {
        val task = uiState.value.selected ?: return
        viewModelScope.launch { repo.resetTasbeeh(today.value, task) }
    }

    fun setTarget(target: Int) {
        val task = uiState.value.selected ?: return
        if (target !in 1..100_000) return
        viewModelScope.launch { repo.setTasbeehTarget(today.value, task, target) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { TasbeehViewModel((this[APPLICATION_KEY] as WardDailyApplication).container) }
        }
    }
}
