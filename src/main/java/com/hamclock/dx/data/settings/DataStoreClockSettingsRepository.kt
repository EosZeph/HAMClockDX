package com.hamclock.dx.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hamclock.dx.domain.model.ClockSettings
import com.hamclock.dx.domain.model.DataRefreshInterval
import com.hamclock.dx.domain.repository.ClockSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.clockSettingsDataStore by preferencesDataStore(name = "clock_settings")

class DataStoreClockSettingsRepository(
    private val context: Context,
) : ClockSettingsRepository {
    override val settings: Flow<ClockSettings> = context.clockSettingsDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map(::readSettings)

    override suspend fun setSettings(value: ClockSettings) {
        context.clockSettingsDataStore.edit { preferences ->
            preferences[Keys.CALLSIGN] = value.callsign
            preferences[Keys.GRID] = value.grid
            preferences[Keys.PRIMARY_TIME_ZONE] = value.primaryTimeZone.name
            preferences[Keys.LAYOUT] = value.layout.name
            preferences[Keys.THEME] = value.theme.name
            preferences[Keys.BOARD_MODE] = value.boardMode.name
            preferences[Keys.SHOW_SECONDS] = value.showSeconds
            preferences[Keys.SHOW_LOCAL] = value.showLocal
            preferences[Keys.SHOW_DATE] = value.showDate
            preferences[Keys.SHOW_GRID] = value.showGrid
            preferences[Keys.SHOW_BANDS] = value.showBands
            preferences[Keys.SHOW_DATA_INFO] = value.showDataInfo
            preferences[Keys.DATA_REFRESH_INTERVAL] = value.dataRefreshInterval.name
            preferences[Keys.FONT_SCALE] = value.fontScale
        }
    }

    private fun readSettings(preferences: Preferences): ClockSettings {
        val defaults = ClockSettings()
        return ClockSettings(
            callsign = preferences[Keys.CALLSIGN] ?: defaults.callsign,
            grid = preferences[Keys.GRID] ?: defaults.grid,
            primaryTimeZone = preferences[Keys.PRIMARY_TIME_ZONE].toEnum(defaults.primaryTimeZone),
            layout = preferences[Keys.LAYOUT].toEnum(defaults.layout),
            theme = preferences[Keys.THEME].toEnum(defaults.theme),
            boardMode = preferences[Keys.BOARD_MODE].toEnum(defaults.boardMode),
            showSeconds = preferences[Keys.SHOW_SECONDS] ?: defaults.showSeconds,
            showLocal = preferences[Keys.SHOW_LOCAL] ?: defaults.showLocal,
            showDate = preferences[Keys.SHOW_DATE] ?: defaults.showDate,
            showGrid = preferences[Keys.SHOW_GRID] ?: defaults.showGrid,
            showBands = preferences[Keys.SHOW_BANDS] ?: defaults.showBands,
            showDataInfo = preferences[Keys.SHOW_DATA_INFO] ?: defaults.showDataInfo,
            dataRefreshInterval = preferences[Keys.DATA_REFRESH_INTERVAL].toEnum(
                defaults.dataRefreshInterval,
            ),
            fontScale = (preferences[Keys.FONT_SCALE] ?: defaults.fontScale).coerceIn(0.7f, 1.4f),
        )
    }

    private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T {
        return enumValues<T>().firstOrNull { it.name == this } ?: default
    }

    private object Keys {
        val CALLSIGN = stringPreferencesKey("callsign")
        val GRID = stringPreferencesKey("grid")
        val PRIMARY_TIME_ZONE = stringPreferencesKey("primary_time_zone")
        val LAYOUT = stringPreferencesKey("layout")
        val THEME = stringPreferencesKey("theme")
        val BOARD_MODE = stringPreferencesKey("board_mode")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_LOCAL = booleanPreferencesKey("show_local")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val SHOW_GRID = booleanPreferencesKey("show_grid")
        val SHOW_BANDS = booleanPreferencesKey("show_bands")
        val SHOW_DATA_INFO = booleanPreferencesKey("show_data_info")
        val DATA_REFRESH_INTERVAL = stringPreferencesKey("data_refresh_interval")
        val FONT_SCALE = floatPreferencesKey("font_scale")
    }
}
