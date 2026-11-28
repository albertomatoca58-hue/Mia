package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mia_progress")

class ProgressRepository(private val context: Context) {

    private val completedLessonsKey = stringSetPreferencesKey("completed_lessons")

    val completedLessonIds: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        prefs[completedLessonsKey]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun toggleLessonCompleted(lessonId: Int, completed: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[completedLessonsKey]?.toMutableSet() ?: mutableSetOf()
            if (completed) {
                current.add(lessonId.toString())
            } else {
                current.remove(lessonId.toString())
            }
            prefs[completedLessonsKey] = current
        }
    }
}
