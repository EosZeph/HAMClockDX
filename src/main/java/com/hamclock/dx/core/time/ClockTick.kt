package com.hamclock.dx.core.time

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.time.Instant

@Composable
fun rememberClockInstant(): State<Instant> = produceState(initialValue = Instant.now()) {
    while (true) {
        val current = Instant.now()
        value = current
        val delayUntilNextSecond = 1_000L - Math.floorMod(current.toEpochMilli(), 1_000L)
        delay(delayUntilNextSecond.coerceIn(40L, 1_000L))
    }
}
