package com.example.shalatku.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Stage 3: reads and writes settings stored in DataStore
class SalatKuSettingsRepository(private val context: Context) {

    val roundSize: Flow<Int> = context.dataStore.data
        // catch before map: a corrupted file falls back to the defaults instead of crashing
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[SalatKuPreferencesKeys.ROUND_SIZE] ?: 33 }

    suspend fun setRoundSize(size: Int) {
        context.dataStore.edit { prefs -> prefs[SalatKuPreferencesKeys.ROUND_SIZE] = size }
    }
}
