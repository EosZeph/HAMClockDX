package com.hamclock.dx.ui.clock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.hamclock.dx.data.clockdata.LiveClockDataRepository
import com.hamclock.dx.domain.model.ClockSettings
import com.hamclock.dx.domain.model.ClockStationData
import com.hamclock.dx.domain.model.PrimaryTimeZone
import com.hamclock.dx.domain.repository.ClockSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ClockViewModel(
    private val repository: ClockSettingsRepository,
    private val dataRepository: LiveClockDataRepository,
) : ViewModel() {
    private val persistenceMutex = Mutex()
    private val refreshMutex = Mutex()
    private val _settings = MutableStateFlow(ClockSettings())
    val settings: StateFlow<ClockSettings> = _settings.asStateFlow()
    private val _clockData = MutableStateFlow(dataRepository.cachedOrDemo())
    val clockData: StateFlow<ClockStationData> = _clockData.asStateFlow()
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        viewModelScope.launch {
            repository.settings.collectLatest { savedValue ->
                _settings.value = savedValue
            }
        }
        viewModelScope.launch {
            _settings
                .map { it.dataRefreshInterval }
                .distinctUntilChanged()
                .collectLatest { interval ->
                    while (true) {
                        refreshData()
                        delay(interval.minutes * 60_000L)
                    }
                }
        }
    }

    fun togglePrimaryTimeZone() {
        updateSettings { current ->
            val next = when (current.primaryTimeZone) {
                PrimaryTimeZone.UTC -> PrimaryTimeZone.LOCAL
                PrimaryTimeZone.LOCAL -> PrimaryTimeZone.UTC
            }
            current.copy(primaryTimeZone = next)
        }
    }

    fun updateSettings(value: ClockSettings) {
        _settings.value = value
        persistLatest()
    }

    private fun updateSettings(transform: (ClockSettings) -> ClockSettings) {
        _settings.value = transform(_settings.value)
        persistLatest()
    }

    private fun persistLatest() {
        viewModelScope.launch {
            persistenceMutex.withLock {
                repository.setSettings(_settings.value)
            }
        }
    }

    fun refreshData() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            refreshMutex.withLock {
                if (_isRefreshing.value) return@withLock
                _isRefreshing.value = true
                try {
                    _clockData.value = dataRepository.loadLatest().data
                } finally {
                    _isRefreshing.value = false
                }
            }
        }
    }
}

class ClockViewModelFactory(
    private val repository: ClockSettingsRepository,
    private val dataRepository: LiveClockDataRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClockViewModel::class.java)) {
            return ClockViewModel(repository, dataRepository) as T
        }
        error("Unknown ViewModel class: ${modelClass.name}")
    }
}
