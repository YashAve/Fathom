package com.development.fathom.core.designsystem.component.fluid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.development.fathom.core.designsystem.component.media.FathomAlbumArt
import com.development.fathom.core.designsystem.theme.FathomTheme
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun FathomBlobVisualiser(
    modifier: Modifier = Modifier,
    size: Dp = 300.dp,
    playing: Boolean = true,
    amps: (() -> FloatArray)? = null,
    gain: Dp = 34.dp,
    ripples: Boolean = true,
    parallax: Boolean = true,
    from: Color = FathomTheme.colors.currentLight,
    to: Color = FathomTheme.colors.currentDeep,
    via: Color? = null,
    content: (@Composable BoxScope.() -> Unit)? = null
) {
    val fake = rememberFakeSpectrum(playing)
    val drive = amps ?: fake

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (ripples) {
            FathomRippleEmitter(
                size = size * 0.82f,
                count = 3,
                strokeWidth = 1.5.dp,
                durationMillis = 2600,
                staggerMillis = 780,
                playing = playing
            )
        }
        if (parallax) {
            FathomBlobShape(
                modifier = Modifier.requiredSize(size * 1.1f),
                size = size * 1.1f,
                baseRadius = size * 0.5f,
                travel = 26.dp,
                period = 21f,
                seed = 4.3f,
                from = from,
                to = to,
                gradientAngle = 200f,
                opacity = 0.3f
            )
        }
        FathomBlobShape(
            size = size,
            baseRadius = size * 0.36f,
            travel = 20.dp,
            period = 14f,
            from = from,
            to = to,
            via = via,
            glow = true,
            glowBlur = 26.dp,
            glowOpacity = 0.5f,
            glowOffset = 16.dp,
            amps = drive,
            gain = gain
        )
        content?.invoke(this)
    }
}

@Composable
private fun rememberFakeSpectrum(playing: Boolean): () -> FloatArray {
    val values = remember { FloatArray(8) { 0.18f } }
    LaunchedEffect(playing) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                fakeSpectrum(values, (now - start) / 1_000_000_000f, playing)
            }
        }
    }
    return remember(values) { { values } }
}

private fun fakeSpectrum(values: FloatArray, t: Float, playing: Boolean) {
    val kick = max(0f, sin(t * 2f * PI.toFloat() / 1.72f)).pow(6)
    for (i in values.indices) {
        if (!playing) {
            values[i] *= 0.945f
            continue
        }
        val f1 = 0.62f + i * 0.21f
        val f2 = 1.83f + i * 0.37f
        val v = 0.3f + 0.26f * sin(t * f1) + 0.16f * sin(t * f2 + i * 0.7f) + kick * (if (i < 3) 0.42f else 0.16f)
        values[i] = v.coerceIn(0f, 1f)
    }
}

@Preview
@Composable
private fun FathomBlobVisualiserPreview() {
    FathomTheme {
        FathomBlobVisualiser(modifier = Modifier.padding(48.dp)) {
            FathomAlbumArt(title = "Undertow", artist = "Ilse Fen", size = 168.dp)
        }
    }
}