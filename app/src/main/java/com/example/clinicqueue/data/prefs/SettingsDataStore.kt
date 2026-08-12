package com.example.clinicqueue.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.clinicqueue.domain.model.SortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {
    
    private val SORT_OPTION_KEY = stringPreferencesKey("sort_option")

    val sortOptionFlow: Flow<SortOption> = context.dataStore.data.map { preferences ->
        val sortString = preferences[SORT_OPTION_KEY] ?: SortOption.ARRIVAL_TIME_ASC.name
        try {
            SortOption.valueOf(sortString)
        } catch (e: Exception) {
            SortOption.ARRIVAL_TIME_ASC
        }
    }

    suspend fun saveSort(option: SortOption) {
        context.dataStore.edit { preferences ->
            preferences[SORT_OPTION_KEY] = option.name
        }
    }
}
