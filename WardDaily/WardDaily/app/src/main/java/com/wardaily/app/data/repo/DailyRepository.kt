package com.wardaily.app.data.repo

import androidx.room.withTransaction
import com.wardaily.app.data.content.DhikrCatalog
import com.wardaily.app.data.db.AppDatabase
import com.wardaily.app.data.db.DailyNote
import com.wardaily.app.data.db.DailyRecord
import com.wardaily.app.data.db.DhikrProgress
import com.wardaily.app.data.db.DhikrTask
import com.wardaily.app.data.db.TasbeehSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

class DailyRepository(private val db: AppDatabase) {
    private val dao = db.dao()
    private val tasbeehMutex = Mutex()

    val tasks: Flow<List<DhikrTask>> = dao.observeTasks()
    val records: Flow<List<DailyRecord>> = dao.observeRecords()
    val completedProgress: Flow<List<DhikrProgress>> = dao.observeAllCompleted()
    val allNotes: Flow<List<DailyNote>> = dao.observeAllNotes()

    /** Emits the current local date, and again whenever it changes (checked every 20 s). */
    fun todayFlow(): Flow<LocalDate> = flow {
        while (true) {
            emit(LocalDate.now())
            delay(20_000)
        }
    }.distinctUntilChanged()

    suspend fun seedTasks() = dao.upsertTasks(DhikrCatalog.tasks)

    /** Creates the day's record if missing. Never touches existing rows. */
    suspend fun ensureRecord(date: LocalDate) =
        dao.insertRecord(DailyRecord(date.toString(), System.currentTimeMillis()))

    fun observeProgress(date: LocalDate) = dao.observeProgress(date.toString())
    fun observeNote(date: LocalDate) = dao.observeNote(date.toString())
    fun observeSessions(date: LocalDate) = dao.observeSessions(date.toString())

    suspend fun setCompleted(date: LocalDate, taskId: String, completed: Boolean) {
        ensureRecord(date)
        dao.upsertProgress(DhikrProgress(date.toString(), taskId, completed, System.currentTimeMillis()))
    }

    /** Clears progress and tasbeeh counters of ONE day only. Other days are untouched. */
    suspend fun resetDay(date: LocalDate) = db.withTransaction {
        dao.deleteProgress(date.toString())
        dao.deleteSessions(date.toString())
    }

    suspend fun saveNote(date: LocalDate, completed: String, missed: String, improve: String) {
        ensureRecord(date)
        dao.upsertNote(DailyNote(date.toString(), completed, missed, improve, System.currentTimeMillis()))
    }

    /** Atomically increments the counter; marks the checklist task done when the target is reached. */
    suspend fun incrementTasbeeh(date: LocalDate, task: DhikrTask): Int = tasbeehMutex.withLock {
        db.withTransaction {
            val d = date.toString()
            val now = System.currentTimeMillis()
            dao.insertRecord(DailyRecord(d, now))
            val current = dao.getSession(d, task.id) ?: TasbeehSession(d, task.id, 0, task.target, now)
            val next = current.copy(count = current.count + 1, updatedAt = now)
            dao.upsertSession(next)
            if (next.count == next.target) {
                dao.upsertProgress(DhikrProgress(d, task.id, true, now))
            }
            next.count
        }
    }

    suspend fun resetTasbeeh(date: LocalDate, task: DhikrTask) = tasbeehMutex.withLock {
        val d = date.toString()
        val cur = dao.getSession(d, task.id) ?: return@withLock
        dao.upsertSession(cur.copy(count = 0, updatedAt = System.currentTimeMillis()))
    }

    suspend fun setTasbeehTarget(date: LocalDate, task: DhikrTask, target: Int) = tasbeehMutex.withLock {
        val d = date.toString()
        val now = System.currentTimeMillis()
        dao.insertRecord(DailyRecord(d, now))
        val cur = dao.getSession(d, task.id) ?: TasbeehSession(d, task.id, 0, target, now)
        dao.upsertSession(cur.copy(target = target, updatedAt = now))
    }
}
