package com.development.fathom.core.util

import androidx.annotation.StringRes
import com.development.fathom.R
import java.time.DayOfWeek
import java.util.Locale

enum class DayPart(@param:StringRes val label: Int, @param:StringRes val greeting: Int) {
    Morning(R.string.day_part_morning, R.string.greeting_morning),
    Afternoon(R.string.day_part_afternoon, R.string.greeting_afternoon),
    Evening(R.string.day_part_evening, R.string.greeting_evening),
    Night(R.string.day_part_night, R.string.greeting_evening)
}

fun dayPartOf(hour: Int): DayPart = when (hour) {
    in 5..11 -> DayPart.Morning
    in 12..16 -> DayPart.Afternoon
    in 17..21 -> DayPart.Evening
    else -> DayPart.Night
}

fun DayOfWeek.displayName(): String =
    getDisplayName(java.time.format.TextStyle.FULL, Locale.getDefault())