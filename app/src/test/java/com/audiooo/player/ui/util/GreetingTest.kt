package com.audiooo.player.ui.util

import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingTest {

    @Test
    fun morningCoversEarlyAndLateMorning() {
        assertEquals("Good morning", greetingFor(5))
        assertEquals("Good morning", greetingFor(9))
        assertEquals("Good morning", greetingFor(11))
    }

    @Test
    fun afternoonCoversNoonUntilEarlyEvening() {
        assertEquals("Good afternoon", greetingFor(12))
        assertEquals("Good afternoon", greetingFor(17))
    }

    @Test
    fun eveningCoversLateDayUntilBedtime() {
        assertEquals("Good evening", greetingFor(18))
        assertEquals("Good evening", greetingFor(22))
    }

    @Test
    fun nightCoversLateEveningAndEarlyHours() {
        assertEquals("Good night", greetingFor(23))
        assertEquals("Good night", greetingFor(0))
        assertEquals("Good night", greetingFor(4))
    }
}
