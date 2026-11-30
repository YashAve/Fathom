package com.development.fathom.core.designsystem.component.fluid

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.util.lerp
import kotlinx.coroutines.isActive

/*
 * Step 1: rings frozen at one moment (the drawing)
 *
 * The maths:
 * - ringScale = lerp(0.3f, 1.6f, i / count.toFloat()) spreads the rings evenly
 *   between where they start and where they fade out. Keep the toFloat(),
 *   otherwise 1 / 4 is 0.
 * - r0 = size.minDimension / 2f - strokeWidth.toPx() / 2f is a ring's radius
 *   at scale 1. Half the stroke comes off because the design draws the line
 *   inside the edge.
 * - Draw each ring scaled rather than resized:
 *   scale(ringScale) { drawCircle(color, radius = r0, style = stroke) }.
 *   DrawScope.scale scales around the centre and scales the stroke too,
 *   so small rings come out thin and big ones thick, just like the design.
 *
 * Your Compose part:
 * - Create a new file fluid/FathomRippleEmitter.kt with:
 *   FathomRippleEmitter(
 *       modifier,
 *       size: Dp = 260.dp,
 *       count: Int = 4,
 *       color: Color = FathomTheme.colors.current,
 *       strokeWidth: Dp = 2.dp
 *   ).
 * - Use a Spacer with modifier.size(size).drawWithCache { }.
 * - In the outer block, create r0 and val stroke = Stroke(strokeWidth.toPx()) once.
 * - In onDrawBehind, loop for (i in 0 until count) and run the two lines above.
 * - Name the local ringScale, not scale. Otherwise Kotlin tries to call your
 *   Float as a function instead of DrawScope.scale.
 */

@Preview
@Composable
fun FathomRippleEmitter(
    modifier: Modifier = Modifier,
    size: Dp = 260.dp,
    count: Int = 4,
    color: Color = FathomTheme.colors.current,
    strokeWidth: Dp = 2.dp,
    durationMillis: Int = 3200
) {
    val context = LocalContext.current
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                time = (now - start) / 1_000_000_000f
            }
        }
    }

    Spacer(
        modifier = modifier
            .size(size)
            .drawWithCache {
                onDrawBehind {
                    for (i in 0 until count) {
                        val ringScale = lerp(0.3f, 1.6f, i / count.toFloat())
                        scale(ringScale) {
                            val r0 = this.size.minDimension / 2f - strokeWidth.toPx() / 2f
                            val stroke = Stroke(strokeWidth.toPx())
                            drawCircle(color = color, radius = r0, style = stroke)
                        }
                    }
                }
            }
    )
}