package com.wardaily.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.wardaily.app.AppContainer
import com.wardaily.app.WardDailyApplication
import com.wardaily.app.data.db.DailyNote
import com.wardaily.app.domain.HistoryStats
import com.wardaily.app.domain.StatsCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class DayItem(
    val date: LocalDate,
    val percent: Int,
    val completedTitles: List<String>,
    val missedTitles: List<String>,
    val note: DailyNote?
)

data class HistoryUiState(
    val stats: HistoryStats = HistoryStats.EMPTY,
    val days: List<DayItem> = emptyList()
)

class HistoryViewModel(container: AppContainer) : ViewModel() {
    private val repo = container.repository

    val uiState: StateFlow<HistoryUiState> = combine(
        repo.records, repo.tasks, repo.completedProgress, repo.allNotes, repo.todayFlow()
    ) { records, tasks, completed, notes, today ->
        val taskById = tasks.associateBy { it.id }
        val completedByDate = completed.groupBy { it.date }
        val notesByDate = notes.associateBy { it.date }

        val days = records.map { r ->
            val done = completedByDate[r.date].orEmpty().mapNotNull { taskById[it.taskId] }
            val doneIds = done.map { it.id }.toSet()
            DayItem(
                date = LocalDate.parse(r.date),
                percent = if (tasks.isEmpty()) 0 else minOf(100, done.size * 100 / tasks.size),
                completedTitles = done.sortedBy { it.orderIndex }.map { it.title },
                missedTitles = tasks.filter { it.id !in doneIds }.map { it.title },
                note = notesByDate[r.date]
            )
        }

        val stats = StatsCalculator.compute(
            trackedDates = days.map { it.date }.toSet(),
            completedCounts = days.associate { it.date to it.completedTitles.size },
            totalTasks = tasks.size,
            today = today
        )
        HistoryUiState(stats, days)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer { HistoryViewModel((this[APPLICATION_KEY] as WardDailyApplication).container) }
        }
    }
}
