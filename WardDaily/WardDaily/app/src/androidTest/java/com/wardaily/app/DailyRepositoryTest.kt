package com.wardaily.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wardaily.app.data.content.DhikrCatalog
import com.wardaily.app.data.db.AppDatabase
import com.wardaily.app.data.repo.DailyRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class DailyRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repo: DailyRepository
    private val day1 = LocalDate.of(2026, 12, 3)
    private val day2 = LocalDate.of(2026, 12, 4)

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java
        ).build()
        repo = DailyRepository(db)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun ensureRecordIsIdempotentAndKeepsOldDays() = runBlocking {
        repo.ensureRecord(day1)
        repo.ensureRecord(day1)
        repo.ensureRecord(day2)
        assertEquals(2, repo.records.first().size)
    }

    @Test
    fun completionCanBeToggledOffAgain() = runBlocking {
        repo.setCompleted(day1, DhikrCatalog.ID_ALHAMDULILLAH, true)
        assertEquals(1, repo.observeProgress(day1).first().count { it.completed })
        repo.setCompleted(day1, DhikrCatalog.ID_ALHAMDULILLAH, false)
        assertEquals(0, repo.observeProgress(day1).first().count { it.completed })
    }

    @Test
    fun resetOnlyAffectsTheGivenDay() = runBlocking {
        repo.setCompleted(day1, DhikrCatalog.ID_ALHAMDULILLAH, true)
        repo.setCompleted(day2, DhikrCatalog.ID_ALHAMDULILLAH, true)
        repo.resetDay(day2)
        assertEquals(1, repo.observeProgress(day1).first().count { it.completed })
        assertTrue(repo.observeProgress(day2).first().isEmpty())
        assertEquals(2, repo.records.first().size) // records are preserved
    }

    @Test
    fun tasbeehReachingTargetCompletesChecklistTask() = runBlocking {
        val task = DhikrCatalog.tasks.first { it.id == DhikrCatalog.ID_SUBHANALLAH }
        repo.setTasbeehTarget(day1, task, 3)
        repeat(3) { repo.incrementTasbeeh(day1, task) }
        assertEquals(3, repo.observeSessions(day1).first().single().count)
        assertTrue(repo.observeProgress(day1).first().single { it.taskId == task.id }.completed)
    }

    @Test
    fun noteIsStoredByDate() = runBlocking {
        repo.saveNote(day1, "a", "b", "c")
        repo.saveNote(day2, "x", "y", "z")
        assertEquals("a", repo.observeNote(day1).first()?.completedText)
        assertEquals("z", repo.observeNote(day2).first()?.improveText)
    }
}
