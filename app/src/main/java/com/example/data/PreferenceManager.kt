package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "khyaal_prefs")

class PreferenceManager(private val context: Context) {

    companion object {
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val FAMILY_SETUP_COMPLETED_KEY = booleanPreferencesKey("family_setup_completed")
        private val USER_RELATIONSHIP_KEY = stringPreferencesKey("user_relationship")
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode_enabled")
    }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETED_KEY] ?: false
    }

    val isFamilySetupCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[FAMILY_SETUP_COMPLETED_KEY] ?: false
    }

    val userRelationship: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_RELATIONSHIP_KEY] ?: "Son"
    }

    val isDarkModeEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DARK_MODE_KEY] ?: false
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETED_KEY] = completed
        }
    }

    suspend fun setFamilySetupCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[FAMILY_SETUP_COMPLETED_KEY] = completed
        }
    }

    suspend fun setUserRelationship(relationship: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_RELATIONSHIP_KEY] = relationship
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK_MODE_KEY] = enabled
        }
    }
}
