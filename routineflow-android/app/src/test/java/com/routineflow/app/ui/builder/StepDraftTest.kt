package com.routineflow.app.ui.builder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StepDraftTest {

    @Test
    fun `default draft is invalid until named`() {
        val draft = StepDraft()
        assertFalse(draft.isValid)
        assertTrue(draft.copy(name = "Stretch").isValid)
    }

    @Test
    fun `minutes must be a number between 1 and 240`() {
        assertEquals(5, StepDraft(name = "x", minutesText = "5").minutes)
        assertEquals(240, StepDraft(name = "x", minutesText = "240").minutes)
        assertNull(StepDraft(name = "x", minutesText = "0").minutes)
        assertNull(StepDraft(name = "x", minutesText = "241").minutes)
        assertNull(StepDraft(name = "x", minutesText = "abc").minutes)
        assertNull(StepDraft(name = "x", minutesText = "").minutes)
    }

    @Test
    fun `blank name is invalid even with valid minutes`() {
        assertFalse(StepDraft(name = "   ", minutesText = "5").isValid)
    }
}
