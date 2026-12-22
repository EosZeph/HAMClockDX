package com.hamclock.dx.core.time

import com.hamclock.dx.domain.model.PrimaryTimeZone
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

class ClockFormatterTest {
    private val now = Instant.parse("2026-12-21T15:26:39Z")
    private val shanghai = ZoneId.of("Asia/Shanghai")

    @Test
    fun utcPrimaryShowsUtcFirstAndLocalSecond() {
        val presentation = ClockFormatter.format(
            now = now,
            primaryTimeZone = PrimaryTimeZone.UTC,
            localZone = shanghai,
            locale = Locale.US,
        )

        assertEquals("15:26:39", presentation.primaryTime)
        assertEquals("UTC", presentation.primaryLabel)
        assertEquals("23:26:39", presentation.secondaryTime)
        assertEquals("LOCAL · UTC+08", presentation.secondaryLabel)
        assertEquals("2026-12-21 Mon", presentation.dateText)
    }

    @Test
    fun localPrimarySwapsPrimaryAndSecondary() {
        val presentation = ClockFormatter.format(
            now = now,
            primaryTimeZone = PrimaryTimeZone.LOCAL,
            localZone = shanghai,
            locale = Locale.US,
        )

        assertEquals("23:26:39", presentation.primaryTime)
        assertEquals("LOCAL · UTC+08", presentation.primaryLabel)
        assertEquals("15:26:39", presentation.secondaryTime)
        assertEquals("UTC", presentation.secondaryLabel)
    }

    @Test
    fun hidesSecondsWithoutChangingZoneConversion() {
        val presentation = ClockFormatter.format(
            now = now,
            primaryTimeZone = PrimaryTimeZone.LOCAL,
            localZone = shanghai,
            showSeconds = false,
            locale = Locale.US,
        )

        assertEquals("23:26", presentation.primaryTime)
        assertEquals("15:26", presentation.secondaryTime)
    }

    @Test
    fun preservesHalfHourOffsetMinutesInZoneLabel() {
        val presentation = ClockFormatter.format(
            now = now,
            primaryTimeZone = PrimaryTimeZone.LOCAL,
            localZone = ZoneId.of("Asia/Kolkata"),
            locale = Locale.US,
        )

        assertEquals("20:56:39", presentation.primaryTime)
        assertEquals("LOCAL · UTC+05:30", presentation.primaryLabel)
    }
}
