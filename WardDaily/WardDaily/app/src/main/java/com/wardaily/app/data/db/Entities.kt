package com.wardaily.app.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** One row per calendar day. [date] is ISO-8601 (yyyy-MM-dd) and is the unique identifier. */
@Entity(tableName = "daily_record")
data class DailyRecord(
    @PrimaryKey val date: String,
    val createdAt: Long
)

/** Catalog of daily tasks. Seeded from DhikrCatalog on every app start. */
@Entity(tableName = "dhikr_task")
data class DhikrTask(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val title: String,
    val arabicText: String,
    val target: Int,
    val countLabel: String,
    /** true only when the exact count is itself established in the Sunnah. */
    val isSunnahCount: Boolean,
    val source: String,
    val note: String
)

/** Completion state of one task on one day. */
@Entity(
    tableName = "dhikr_progress",
    primaryKeys = ["date", "taskId"],
    indices = [Index("date")]
)
data class DhikrProgress(
    val date: String,
    val taskId: String,
    val completed: Boolean,
    val updatedAt: Long
)

@Entity(tableName = "daily_note")
data class DailyNote(
    @PrimaryKey val date: String,
    val completedText: String,
    val missedText: String,
    val improveText: String,
    val updatedAt: Long
)

/** Tasbeeh counter for one dhikr on one day. */
@Entity(tableName = "tasbeeh_session", primaryKeys = ["date", "taskId"])
data class TasbeehSession(
    val date: String,
    val taskId: String,
    val count: Int,
    val target: Int,
    val updatedAt: Long
)
