package com.audiooo.player.ui.util

import java.util.Locale

/** Formats milliseconds as m:ss, or h:mm:ss for long tracks. */
fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSeconds = durationMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

/** Formats a collection duration as "42 min" or "1 h 12 min". */
fun formatTotalDuration(durationMs: Long): String {
    val totalMinutes = durationMs / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "$hours h $minutes min"
        hours > 0 -> "$hours h"
        totalMinutes > 0 -> "$totalMinutes min"
        else -> "< 1 min"
    }
}

/** Formats a frequency in Hz as "63 Hz" or "16 kHz". */
fun formatFrequency(frequencyHz: Int): String =
    if (frequencyHz >= 1000) {
        val kHz = frequencyHz / 1000f
        if (kHz % 1f == 0f) "${kHz.toInt()} kHz" else String.format(Locale.US, "%.1f kHz", kHz)
    } else {
        "$frequencyHz Hz"
    }

/** Formats a millibel level as "+2.0 dB". */
fun formatDecibels(levelMb: Int): String {
    val db = levelMb / 100f
    val sign = if (db > 0f) "+" else ""
    return String.format(Locale.US, "%s%.1f dB", sign, db)
}
