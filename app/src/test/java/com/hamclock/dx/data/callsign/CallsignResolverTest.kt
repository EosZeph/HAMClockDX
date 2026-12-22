package com.hamclock.dx.data.callsign

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CallsignResolverTest {
    @Test
    fun resolvesCommonDxccEntitiesAndFlags() {
        assertEquals("CN", CallsignResolver.resolve("BA1ABC-10")?.code)
        assertEquals("🇨🇳", CallsignResolver.resolve("BA1ABC")?.flag)
        assertEquals("ENG", CallsignResolver.resolve("G1ABC/P")?.code)
        assertEquals("SCT", CallsignResolver.resolve("GM4ABC")?.code)
        assertEquals("US", CallsignResolver.resolve("K1ABC")?.code)
    }

    @Test
    fun unknownCallsignReturnsNoEntity() {
        assertNull(CallsignResolver.resolve(""))
        assertNull(CallsignResolver.resolve("QQ1XYZ"))
    }
}
