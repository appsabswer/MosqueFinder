package com.abswer.mosquefinder.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class DarkModePreference {
  SYSTEM,
  LIGHT,
  DARK,
}

data class UserPreferences(
  val darkMode: DarkModePreference = DarkModePreference.SYSTEM,
  val largeFontEnabled: Boolean = false,
  val dynamicColorEnabled: Boolean = false,
  val selectedDistrictCode: String = "BD-13",
  val lastCatalogCheckEpochMs: Long = 0L,
  val locationIntroCompleted: Boolean = false,
  val termsAccepted: Boolean = false,
)

private val Context.userPreferencesStore: DataStore<Preferences> by preferencesDataStore(
  name = "sunni_masjid_prefs",
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
  @param:ApplicationContext private val context: Context,
) {
  private object Keys {
    val DARK_MODE = stringPreferencesKey("dark_mode")
    val LARGE_FONT = booleanPreferencesKey("large_font")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val SELECTED_DISTRICT = stringPreferencesKey("selected_district")
    val LAST_CATALOG_CHECK = longPreferencesKey("last_catalog_check")
    val LOCATION_INTRO_DONE = booleanPreferencesKey("location_intro_done")
    val TERMS_ACCEPTED = booleanPreferencesKey("terms_accepted")
  }

  val preferences: Flow<UserPreferences> =
    context.userPreferencesStore.data.map { prefs ->
      UserPreferences(
        darkMode =
          runCatching {
            DarkModePreference.valueOf(prefs[Keys.DARK_MODE] ?: DarkModePreference.SYSTEM.name)
          }.getOrDefault(DarkModePreference.SYSTEM),
        largeFontEnabled = prefs[Keys.LARGE_FONT] ?: false,
        dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
        selectedDistrictCode = prefs[Keys.SELECTED_DISTRICT] ?: "BD-13",
        lastCatalogCheckEpochMs = prefs[Keys.LAST_CATALOG_CHECK] ?: 0L,
        locationIntroCompleted = prefs[Keys.LOCATION_INTRO_DONE] ?: false,
        termsAccepted = prefs[Keys.TERMS_ACCEPTED] ?: false,
      )
    }

  suspend fun current(): UserPreferences = preferences.first()

  suspend fun setDarkMode(mode: DarkModePreference) {
    context.userPreferencesStore.edit { it[Keys.DARK_MODE] = mode.name }
  }

  suspend fun setLargeFont(enabled: Boolean) {
    context.userPreferencesStore.edit { it[Keys.LARGE_FONT] = enabled }
  }

  suspend fun setDynamicColorEnabled(enabled: Boolean) {
    context.userPreferencesStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
  }

  suspend fun setSelectedDistrict(code: String) {
    context.userPreferencesStore.edit { it[Keys.SELECTED_DISTRICT] = code }
  }

  suspend fun setLastCatalogCheck(epochMs: Long) {
    context.userPreferencesStore.edit { it[Keys.LAST_CATALOG_CHECK] = epochMs }
  }

  suspend fun setLocationIntroCompleted(completed: Boolean) {
    context.userPreferencesStore.edit { it[Keys.LOCATION_INTRO_DONE] = completed }
  }

  suspend fun setTermsAccepted(accepted: Boolean) {
    context.userPreferencesStore.edit { it[Keys.TERMS_ACCEPTED] = accepted }
  }

  suspend fun clearOnSignOut() {
    context.userPreferencesStore.edit {
      it[Keys.LOCATION_INTRO_DONE] = false
    }
  }
}
