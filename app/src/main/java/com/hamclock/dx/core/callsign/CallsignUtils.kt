package com.hamclock.dx.core.callsign

import java.util.Locale

object CallsignUtils {
    fun normalizeForDisplay(raw: String): String {
        return raw.trim()
            .uppercase(Locale.ROOT)
            .replace(Regex("\\s+"), "")
    }

    fun baseForLookup(raw: String): String {
        val normalized = normalizeForDisplay(raw)
        val withoutAprsSuffix = normalized.replace(Regex("-\\d{1,2}$"), "")
        return withoutAprsSuffix.substringBefore("/")
    }
}
