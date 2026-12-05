package com.wardaily.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

const val KIND_MORNING = 1
const val KIND_EVENING = 2

data class AppSettings(
    val morningEnabled: Boolean = false,
    val morningHour: Int = 6,
    val morningMinute: Int = 0,
    val eveningEnabled: Boolean = false,
    val eveningHour: Int = 18,
    val eveningMinute: Int = 0,
    val haptics: Boolean = true
) {
    fun enabled(kind: Int) = if (kind == KIND_MORNING) morningEnabled else eveningEnabled
    fun hour(kind: Int) = if (kind == KIND_MORNING) morningHour else eveningHour
    fun minute(kind: Int) = if (kind == KIND_MORNING) morningMinute else eveningMinute
}

class SettingsStore(private val context: Context) {
    private object Keys {
        val morningEnabled = booleanPreferencesKey("morning_enabled")
        val morningHour = intPreferencesKey("morning_hour")
        val morningMinute = intPreferencesKey("morning_minute")
        val eveningEnabled = booleanPreferencesKey("evening_enabled")
        val eveningHour = intPreferencesKey("evening_hour")
        val eveningMinute = intPreferencesKey("evening_minute")
        val haptics = booleanPreferencesKey("haptics")
    }

    val flow: Flow<AppSettings> = context.dataStore.data.map { p: Preferences ->
        val d = AppSettings()
        AppSettings(
            morningEnabled = p[Keys.morningEnabled] ?: d.morningEnabled,
            morningHour = p[Keys.morningHour] ?: d.morningHour,
            morningMinute = p[Keys.morningMinute] ?: d.morningMinute,
            eveningEnabled = p[Keys.eveningEnabled] ?: d.eveningEnabled,
            eveningHour = p[Keys.eveningHour] ?: d.eveningHour,
            eveningMinute = p[Keys.eveningMinute] ?: d.eveningMinute,
            haptics = p[Keys.haptics] ?: d.haptics
        )
    }

    suspend fun setHaptics(value: Boolean) {
        context.dataStore.edit { it[Keys.haptics] = value }
    }

    suspend fun setEnabled(kind: Int, value: Boolean) {
        context.dataStore.edit {
            it[if (kind == KIND_MORNING) Keys.morningEnabled else Keys.eveningEnabled] = value
        }
    }

    suspend fun setTime(kind: Int, hour: Int, minute: Int) {
        context.dataStore.edit {
            if (kind == KIND_MORNING) {
                it[Keys.morningHour] = hour
                it[Keys.morningMinute] = minute
            } else {
                it[Keys.eveningHour] = hour
                it[Keys.eveningMinute] = minute
            }
        }
    }
}
