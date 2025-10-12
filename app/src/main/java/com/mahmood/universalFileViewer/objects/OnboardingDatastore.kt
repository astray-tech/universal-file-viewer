package com.mahmood.universalFileViewer.objects

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

object OnboardingDataStore {
    private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    private val KEEP_SCREEN_ON_KEY = booleanPreferencesKey("keep_screen_on")

    // Save the status of onboarding completion
    suspend fun saveOnboardingStatus(context: Context, isCompleted: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = isCompleted
        }
    }

    // Retrieve the onboarding completion status
    fun getOnboardingStatus(context: Context): Flow<Boolean> {
        return context.dataStore.data
            .map { preferences ->
                preferences[ONBOARDING_COMPLETED] ?: false
            }
    }

    // Save the Keep Screen On preference
    suspend fun setKeepScreenOn(context: Context, keepScreenOn: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEEP_SCREEN_ON_KEY] = keepScreenOn
        }
    }

    // Retrieve the Keep Screen On preference
    fun getKeepScreenOn(context: Context): Flow<Boolean> {
        return context.dataStore.data
            .map { preferences ->
                preferences[KEEP_SCREEN_ON_KEY] ?: false
            }
    }
}
