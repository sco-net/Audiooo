package com.audiooo.player.ui.util

import java.util.Calendar

/**
 * Time-of-day greeting for the Home header. Pure so it can be unit tested and
 * so screenshots can pass a fixed value.
 */
fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..17 -> "Good afternoon"
    in 18..22 -> "Good evening"
    else -> "Good night"
}

/** Greeting for the current device time. */
fun currentGreeting(): String =
    greetingFor(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
