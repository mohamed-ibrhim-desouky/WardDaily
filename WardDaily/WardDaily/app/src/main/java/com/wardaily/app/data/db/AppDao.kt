package com.wardaily.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Daily records
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRecord(record: DailyRecord)

    @Query("SELECT * FROM daily_record ORDER BY date DESC")
    fun observeRecords(): Flow<List<DailyRecord>>

    // Tasks
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasks(tasks: List<DhikrTask>)

    @Query("SELECT * FROM dhikr_task ORDER BY orderIndex")
    fun observeTasks(): Flow<List<DhikrTask>>

    // Progress
    @Query("SELECT * FROM dhikr_progress WHERE date = :date")
    fun observeProgress(date: String): Flow<List<DhikrProgress>>

    @Query("SELECT * FROM dhikr_progress WHERE completed = 1")
    fun observeAllCompleted(): Flow<List<DhikrProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: DhikrProgress)

    @Query("DELETE FROM dhikr_progress WHERE date = :date")
    suspend fun deleteProgress(date: String)

    // Notes
    @Query("SELECT * FROM daily_note WHERE date = :date")
    fun observeNote(date: String): Flow<DailyNote?>

    @Query("SELECT * FROM daily_note")
    fun observeAllNotes(): Flow<List<DailyNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: DailyNote)

    // Tasbeeh
    @Query("SELECT * FROM tasbeeh_session WHERE date = :date")
    fun observeSessions(date: String): Flow<List<TasbeehSession>>

    @Query("SELECT * FROM tasbeeh_session WHERE date = :date AND taskId = :taskId")
    suspend fun getSession(date: String, taskId: String): TasbeehSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: TasbeehSession)

    @Query("DELETE FROM tasbeeh_session WHERE date = :date")
    suspend fun deleteSessions(date: String)
}
