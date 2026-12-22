package com.hamclock.dx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.hamclock.dx.core.time.rememberClockInstant
import com.hamclock.dx.data.clockdata.LiveClockDataRepository
import com.hamclock.dx.data.settings.DataStoreClockSettingsRepository
import com.hamclock.dx.ui.clock.ClockScreen
import com.hamclock.dx.ui.clock.ClockViewModel
import com.hamclock.dx.ui.clock.ClockViewModelFactory
import com.hamclock.dx.ui.theme.HAMClockDXTheme

class MainActivity : ComponentActivity() {
    private val clockViewModel: ClockViewModel by viewModels {
        ClockViewModelFactory(
            repository = DataStoreClockSettingsRepository(applicationContext),
            dataRepository = LiveClockDataRepository(applicationContext),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            val settings by clockViewModel.settings.collectAsState()
            val clockData by clockViewModel.clockData.collectAsState()
            val isRefreshing by clockViewModel.isRefreshing.collectAsState()
            val now by rememberClockInstant()

            HAMClockDXTheme(style = settings.theme) {
                ClockScreen(
                    now = now,
                    settings = settings,
                    data = clockData,
                    isRefreshing = isRefreshing,
                    onTogglePrimaryTimeZone = clockViewModel::togglePrimaryTimeZone,
                    onRefreshData = clockViewModel::refreshData,
                    onSettingsChange = clockViewModel::updateSettings,
                    onExit = ::finish,
                )
            }
        }
    }
}
