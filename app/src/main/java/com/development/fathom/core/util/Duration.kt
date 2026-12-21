package com.development.fathom.core.util

fun Long.toClock(): String {
    val totalSeconds = this / 1000
    return "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
}

fun Long.toLength(): String {
    val totalMinutes = (this / 60_000).toInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}H ${minutes}M" else "${minutes}M"
}