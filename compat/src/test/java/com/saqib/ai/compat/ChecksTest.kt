package com.saqib.ai.compat

import org.junit.Assert.*
import org.junit.Test

class ChecksTest {
    @Test fun acceptsExpectedHandler() {
        assertTrue(eligible(PHONE, SCREEN, true, true, true))
    }

    @Test fun rejectsOtherComponents() {
        assertFalse(eligible("other", SCREEN, true, true, true))
        assertFalse(eligible(PHONE, "OtherActivity", true, true, true))
    }

    @Test fun rejectsRestrictedHandlers() {
        assertFalse(eligible(PHONE, SCREEN, false, true, true))
        assertFalse(eligible(PHONE, SCREEN, true, false, true))
        assertFalse(eligible(PHONE, SCREEN, true, true, false))
    }

    @Test fun separatesProtectionFlags() {
        assertEquals("normal · flags 0x0", protection(0))
        assertEquals("signature · flags 0x10", protection(18))
    }

    @Test fun resolutionDoesNotConfirmNavigation() {
        val text = Snapshot(listOf(Check("Action", "Resolved")), true).report("Not attempted")
        assertTrue(text.contains("Navigation: Not attempted"))
        assertTrue(text.contains("Greeting controls untested"))
    }
}
