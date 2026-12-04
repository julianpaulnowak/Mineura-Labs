package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BackdropTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "mineura_prefs")

class UserPrefsStore(private val context: Context) {
  private object Keys {
    val ACTIVE_PALACE_ID = stringPreferencesKey("active_palace_id")
    val HAS_COMPLETED_TOUR = booleanPreferencesKey("has_completed_tour")
    val TIMED_WALK_SECONDS = intPreferencesKey("timed_walk_seconds")
    val PREFERS_ROUTE_MAP = booleanPreferencesKey("prefers_route_map")
    val BACKDROP_THEME = stringPreferencesKey("backdrop_theme")
    val WALK_STREAK_COUNT = intPreferencesKey("walk_streak_count")
    val LAST_WALK_DAY = longPreferencesKey("last_walk_day")
  }

  val activePalaceId: Flow<String?> = context.dataStore.data.map { it[Keys.ACTIVE_PALACE_ID] }
  val hasCompletedTour: Flow<Boolean> = context.dataStore.data.map { it[Keys.HAS_COMPLETED_TOUR] ?: false }
  val timedWalkSeconds: Flow<Int> = context.dataStore.data.map { it[Keys.TIMED_WALK_SECONDS] ?: 15 }
  val prefersRouteMap: Flow<Boolean> = context.dataStore.data.map { it[Keys.PREFERS_ROUTE_MAP] ?: false }
  val backdropTheme: Flow<BackdropTheme> = context.dataStore.data.map {
    BackdropTheme.fromKey(it[Keys.BACKDROP_THEME])
  }
  val walkStreakCount: Flow<Int> = context.dataStore.data.map { it[Keys.WALK_STREAK_COUNT] ?: 0 }

  suspend fun setActivePalaceId(palaceId: String) {
    context.dataStore.edit { it[Keys.ACTIVE_PALACE_ID] = palaceId }
  }

  suspend fun setHasCompletedTour(completed: Boolean) {
    context.dataStore.edit { it[Keys.HAS_COMPLETED_TOUR] = completed }
  }

  suspend fun setTimedWalkSeconds(seconds: Int) {
    context.dataStore.edit { it[Keys.TIMED_WALK_SECONDS] = seconds.coerceIn(5, 60) }
  }

  suspend fun setPrefersRouteMap(prefersMap: Boolean) {
    context.dataStore.edit { it[Keys.PREFERS_ROUTE_MAP] = prefersMap }
  }

  suspend fun setBackdropTheme(theme: BackdropTheme) {
    context.dataStore.edit { it[Keys.BACKDROP_THEME] = theme.key }
  }

  suspend fun recordWalkDay(epochDay: Long) {
    context.dataStore.edit { prefs ->
      val lastDay = prefs[Keys.LAST_WALK_DAY] ?: -1L
      val currentStreak = prefs[Keys.WALK_STREAK_COUNT] ?: 0
      val nextStreak = when {
        lastDay == epochDay -> currentStreak.coerceAtLeast(1)
        lastDay == epochDay - 1L -> currentStreak + 1
        else -> 1
      }
      prefs[Keys.LAST_WALK_DAY] = epochDay
      prefs[Keys.WALK_STREAK_COUNT] = nextStreak
    }
  }
}
