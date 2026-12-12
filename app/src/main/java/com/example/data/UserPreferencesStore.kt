package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pmsDataStore: DataStore<Preferences> by preferencesDataStore(name = "pms_vja_prefs")

class UserPreferencesStore(private val context: Context) {
    private val languageKey = stringPreferencesKey("language_code")
    private val localityKey = stringPreferencesKey("selected_locality")

    val languageFlow: Flow<AppLanguage> = context.pmsDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[languageKey] ?: AppLanguage.ENGLISH.code)
    }

    val localityFlow: Flow<String> = context.pmsDataStore.data.map { prefs ->
        prefs[localityKey] ?: "Patamata"
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.pmsDataStore.edit { prefs ->
            prefs[languageKey] = language.code
        }
    }

    suspend fun setLocality(areaName: String) {
        context.pmsDataStore.edit { prefs ->
            prefs[localityKey] = areaName
        }
    }
}
