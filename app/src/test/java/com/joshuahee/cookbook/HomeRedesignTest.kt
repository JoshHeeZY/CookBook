package com.joshuahee.cookbook

import com.joshuahee.cookbook.ui.components.greetingFor
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeRedesignTest {

    @Test
    fun greeting_changesAtTheRightHours() {
        assertEquals("Fancy a late-night snack?", greetingFor(4))
        assertEquals("What's for breakfast?", greetingFor(5))
        assertEquals("What's for breakfast?", greetingFor(10))
        assertEquals("What's for lunch?", greetingFor(11))
        assertEquals("What's for lunch?", greetingFor(15))
        assertEquals("What's for dinner?", greetingFor(16))
        assertEquals("What's for dinner?", greetingFor(21))
        assertEquals("Fancy a late-night snack?", greetingFor(22))
        assertEquals("Fancy a late-night snack?", greetingFor(0))
    }
}
