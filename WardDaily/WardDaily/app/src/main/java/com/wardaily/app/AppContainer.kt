package com.wardaily.app

import android.content.Context
import com.wardaily.app.data.db.AppDatabase
import com.wardaily.app.data.prefs.SettingsStore
import com.wardaily.app.data.repo.DailyRepository

class AppContainer(val context: Context) {
    val database: AppDatabase = AppDatabase.create(context)
    val repository = DailyRepository(database)
    val settings = SettingsStore(context)
}
