package com.hamclock.dx.domain.repository

import com.hamclock.dx.domain.model.ClockSettings
import kotlinx.coroutines.flow.Flow

interface ClockSettingsRepository {
    val settings: Flow<ClockSettings>

    suspend fun setSettings(value: ClockSettings)
}
