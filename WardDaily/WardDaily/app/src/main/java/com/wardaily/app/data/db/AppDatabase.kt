package com.wardaily.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DailyRecord::class,
        DhikrTask::class,
        DhikrProgress::class,
        DailyNote::class,
        TasbeehSession::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        // No destructive fallback: user history must survive app updates.
        // Future schema changes must ship an explicit Migration.
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "ward_daily.db").build()
    }
}
