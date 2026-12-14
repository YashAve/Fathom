package com.development.fathom.core.designsystem.component.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Brush.Companion.linearGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.development.fathom.core.designsystem.theme.FathomRadius
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FathomAlbumArt(
    title: String,
    artist: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    seed: String = title + artist,
    style: FathomArtStyle? = null,
    palette: FathomArtPalette? = null
) {
    /*identifiers and dimensions*/
    val hash = remember(seed) { artHash(seed) }
    val artStyle = style ?: FathomArtStyle.entries[(hash % 7).toInt()]
    val colors = palette ?: FathomArtPalette.entries[((hash shr 3) % 6).toInt()]
    val angle = 140f + hash % 60
    val radius = when {
        size <= 48.dp -> FathomRadius.artSm
        size >= 200.dp -> FathomRadius.artLg
        else -> FathomRadius.art
    }

    /*main composable*/
    Spacer(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(radius))
            .drawWithCache {
                val brush = artGradient(this.size, angle, colors.a, colors.b)
                onDrawBehind {
                    drawRect(brush)
                }
            })
}

@Preview
@Composable
private fun FathomAlbumArtPreview() {
    Row(modifier = Modifier
        .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FathomAlbumArt("Undertow", "Ilse Fen")
        FathomAlbumArt("Salt Lines", "Mara Ode")
        FathomAlbumArt("Low Tide", "Sora Wen")
    }
}

enum class FathomArtStyle { Horizon, Rings, Blobstack, Type, Wave, Grid, Eclipse }

enum class FathomArtPalette(
    val a: Color,
    val b: Color,
    val accent: Color,
    val deep: Color,
    val ink: Color
) {
    Tide(
        Color(0xFF7BE0C4),
        Color(0xFF17847F),
        Color(0xFFE4F7F3),
        Color(0xFF0B3F45),
        Color(0xFF04211F)
    ),
    Ember(
        Color(0xFFFFB8A2),
        Color(0xFFC2503F),
        Color(0xFFFFEDE7),
        Color(0xFF4A1D2A),
        Color(0xFF33101A)
    ),
    Dusk(
        Color(0xFF7BE0C4),
        Color(0xFF274B7A),
        Color(0xFFE9F5F2),
        Color(0xFF10203D),
        Color(0xFF0A1730)
    ),
    Night(
        Color(0xFF1B3E3A),
        Color(0xFF04100F),
        Color(0xFF4FD9CE),
        Color(0xFF020A09),
        Color(0xFFE9F5F2)
    ),
    Shore(
        Color(0xFFFBFDFC),
        Color(0xFF7BE0C4),
        Color(0xFF10201D),
        Color(0xFF17847F),
        Color(0xFF10201D)
    ),
    Sun(
        Color(0xFFFFD9A2),
        Color(0xFFC2503F),
        Color(0xFFFFF7E8),
        Color(0xFF6B2536),
        Color(0xFF40131C)
    )
}

private fun artHash(key: String): Long {
    var h = 2166136261.toInt()
    for (c in key) {
        h = h xor c.code
        h *= 16777619
    }
    return abs(h.toLong())
}

private fun artGradient(size: Size, angleDegrees: Float, from: Color, to: Color): Brush {
    val rad = angleDegrees * PI.toFloat() / 180f
    val dx = cos(rad) * 0.5f
    val dy = sin(rad) * 0.5f
    return linearGradient(
        listOf(from, to),
        start = Offset(size.width * (0.5f - dx), size.height * (0.5f - dy)),
        end = Offset(size.width * (0.5f + dx), size.height * (0.5f + dy))
    )
}