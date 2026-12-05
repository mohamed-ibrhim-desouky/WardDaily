package com.wardaily.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.wardaily.app.AppContainer
import com.wardaily.app.WardDailyApplication
import com.wardaily.app.data.db.DailyNote
import com.wardaily.app.data.db.DhikrTask
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TaskItem(val task: DhikrTask, val done: Boolean)

data class HomeUiState(
    val date: LocalDate = LocalDate.now(),
    val items: List<TaskItem> = emptyList(),
    val note: DailyNote? = null
) {
    val total get() = items.size
    val completed get() = items.count { it.done }
    val remaining get() = total - completed
    val percent get() = if (total == 0) 0 else completed * 100 / total
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(container: AppContainer) : ViewModel() {
    private val repo = container.repository

    /** Follows the device date; a new day automatically gets a fresh record. */
    private val today: StateFlow<LocalDate> =
        repo.todayFlow().stateIn(viewModelScope, SharingStarted.Eagerly, LocalDate.now())

    init {
        viewModelScope.launch {
            today.collect { repo.ensureRecord(it) }
        }
    }

    val uiState: StateFlow<HomeUiState> = today.flatMapLatest { date ->
        combine(repo.tasks, repo.observeProgress(date), repo.observeNote(date)) { tasks, progress, note ->
            val doneIds = progress.filter { it.completed }.map { it.taskId }.toSet()
            HomeUiState(date, tasks.map { TaskItem(it, it.id in doneIds) }, note)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun setDone(taskId: String, done: Boolean) {
        viewModelScope.launch { repo.setCompleted(today.value, taskId, done) }
    }

    fun resetToday() {
        viewModelScope.launch { repo.resetDay(today.value) }
    }

    fun saveNote(completed: String, missed: String, improve: String) {
        viewModelScope.launch { repo.saveNote(today.value, completed, missed, improve) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { HomeViewModel((this[APPLICATION_KEY] as WardDailyApplication).container) }
        }
    }
}
