package com.development.fathom.core.designsystem.component.fluid

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.util.lerp
import kotlinx.coroutines.isActive

enum class FathomRippleVariant { Ripple, Beat }

@Composable
fun FathomRippleEmitter(
    modifier: Modifier = Modifier,
    size: Dp = 260.dp,
    count: Int = 4,
    color: Color = FathomTheme.colors.current,
    strokeWidth: Dp = 2.dp,
    blur: Dp = 1.4.dp,
    durationMillis: Int = 3200,
    staggerMillis: Int = 600,
    variant: FathomRippleVariant = FathomRippleVariant.Ripple,
    playing: Boolean = true
) {
    var time by remember { mutableFloatStateOf(0f) }
    var reduceMotion by remember { mutableStateOf(false) }
    val duration = durationMillis / 1000f
    val stagger = staggerMillis / 1000f

    LaunchedEffect(playing) {
        reduceMotion = coroutineContext[MotionDurationScale]?.scaleFactor == 0f
        if (reduceMotion || !playing) return@LaunchedEffect
        val resumeAt = time
        val start = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                time = resumeAt + (now - start) / 1_000_000_000f
            }
        }
    }

    Spacer(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val width = strokeWidth.toPx()
                val sigma = blur.toPx()
                val r0 = this.size.minDimension / 2f - width / 2f
                val inner = (width / 2f - sigma).coerceAtLeast(0f)
                val outer = width / 2f + 2f * sigma
                val edge = r0 + outer
                val peak = color.copy(alpha = color.alpha * width / (inner + outer))
                val clear = color.copy(alpha = 0f)
                val brush = Brush.radialGradient(
                    Pair((r0 - outer) / edge, clear),
                    Pair((r0 - inner) / edge, peak),
                    Pair((r0 + inner) / edge, peak),
                    Pair(1f, clear),
                    center = this.size.center,
                    radius = edge
                )
                val band = Stroke(outer * 2f)
                onDrawBehind {
                    if (reduceMotion) return@onDrawBehind
                    for (i in 0 until count) {
                        val t = time - i * stagger
                        if (t < 0f) continue
                        val p = (t % duration) / duration
                        val eased = FathomMotion.ripple.transform(p)
                        val ringScale = when (variant) {
                            FathomRippleVariant.Ripple -> lerp(0.3f, 1.6f, eased)
                            FathomRippleVariant.Beat -> lerp(0.62f, 1.55f, eased)
                        }
                        val alpha = when {
                            variant == FathomRippleVariant.Beat -> lerp(0.55f, 0f, eased)
                            p < 0.7f -> lerp(0.9f, 0.18f, FathomMotion.ripple.transform(p / 0.7f))
                            else -> lerp(0.18f, 0f, FathomMotion.ripple.transform((p - 0.7f) / 0.3f))
                        }
                        scale(ringScale) {
                            drawCircle(brush = brush, radius = r0, style = band, alpha = alpha)
                        }
                    }
                }
            }
    )
}

@Preview
@Composable
private fun FathomRippleEmitterPreview() {
    FathomTheme {
        FathomRippleEmitter(modifier = Modifier.padding(80.dp))
    }
}

@Preview
@Composable
private fun FathomRippleEmitterBeatPreview() {
    FathomTheme {
        FathomRippleEmitter(
            modifier = Modifier.padding(24.dp),
            size = 80.dp,
            count = 3,
            strokeWidth = 1.5.dp,
            durationMillis = 1900,
            staggerMillis = 520,
            variant = FathomRippleVariant.Beat
        )
    }
}