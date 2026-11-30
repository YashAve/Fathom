package com.development.fathom.core.util

import kotlin.math.floor

/**
 * The part after the decimal point, always 0f until 1f.
 * 2.75f -> 0.75f. -0.25f -> 0.75f (plain % would give -0.25f).
 */
fun fract(x: Float): Float = x - floor(x)