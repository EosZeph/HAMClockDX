package com.hamclock.dx.core.time

import com.hamclock.dx.domain.model.ClockPresentation
import com.hamclock.dx.domain.model.PrimaryTimeZone
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object ClockFormatter {
    fun format(
        now: Instant,
        primaryTimeZone: PrimaryTimeZone,
        localZone: ZoneId,
        showSeconds: Boolean = true,
        locale: Locale = Locale.getDefault(),
    ): ClockPresentation {
        val utcPrimary = primaryTimeZone == PrimaryTimeZone.UTC
        val primaryZone = if (utcPrimary) ZoneOffset.UTC else localZone
        val secondaryZone = if (utcPrimary) localZone else ZoneOffset.UTC
        val timePattern = if (showSeconds) "HH:mm:ss" else "HH:mm"
        val timeFormatter = DateTimeFormatter.ofPattern(timePattern, locale).withZone(primaryZone)
        val secondaryFormatter =
            DateTimeFormatter.ofPattern(timePattern, locale).withZone(secondaryZone)
        val dateFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd EEE", locale).withZone(primaryZone)

        return ClockPresentation(
            primaryTime = timeFormatter.format(now),
            primaryLabel = zoneLabel(primaryZone, now, includeLocalWord = !utcPrimary),
            secondaryTime = secondaryFormatter.format(now),
            secondaryLabel = zoneLabel(secondaryZone, now, includeLocalWord = utcPrimary),
            dateText = dateFormatter.format(now),
        )
    }

    private fun zoneLabel(
        zone: ZoneId,
        now: Instant,
        includeLocalWord: Boolean,
    ): String {
        if (zone == ZoneOffset.UTC) return "UTC"
        val offsetId = zone.rules.getOffset(now).id
        val offsetLabel = when {
            offsetId == "Z" -> "UTC+0"
            offsetId.endsWith(":00") -> "UTC${offsetId.dropLast(3)}"
            else -> "UTC$offsetId"
        }
        return if (includeLocalWord) "LOCAL · $offsetLabel" else offsetLabel
    }
}
