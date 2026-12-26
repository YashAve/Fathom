package com.development.fathom.core.designsystem.component.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Brush.Companion.linearGradient
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isSupported
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.development.fathom.R
import com.development.fathom.core.designsystem.theme.FathomElevation
import com.development.fathom.core.designsystem.theme.FathomFonts
import com.development.fathom.core.designsystem.theme.FathomRadius
import com.development.fathom.core.designsystem.theme.FathomTheme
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
    palette: FathomArtPalette? = null,
    shape: Shape? = null
) {
    /*identifiers and dimensions*/
    val hash = remember(seed) { artHash(seed) }
    val textMeasurer = rememberTextMeasurer()
    val artStyle = style ?: FathomArtStyle.entries[(hash % 7).toInt()]
    val colors = palette ?: FathomArtPalette.entries[((hash shr 3) % 6).toInt()]
    val angle = 140f + hash % 60
    val wavePhase = (hash % 100) / 16f
    val radius = when {
        size <= 48.dp -> FathomRadius.artSm
        size >= 200.dp -> FathomRadius.artLg
        else -> FathomRadius.art
    }
    val large = size >= 200.dp
    val isLight = FathomTheme.colors.isLight
    val shadowAlpha = if (large) {
        if (isLight) FathomElevation.Light.lg else FathomElevation.Dark.lg
    } else {
        if (isLight) FathomElevation.Light.sm else FathomElevation.Dark.sm
    }
    val shadowColor = FathomTheme.colors.shadowTint.copy(alpha = shadowAlpha)
    val description = when {
        title.isEmpty() -> stringResource(R.string.album_cover)
        artist.isEmpty() -> stringResource(R.string.album_cover_title, title)
        else -> stringResource(R.string.album_cover_title_artist, title, artist)
    }

    /*main composable*/
    Spacer(
        modifier = modifier
            .size(size)
            .semantics {
                contentDescription = description
                role = Role.Image
            }
            .shadow(
                elevation = if (large) FathomElevation.sheet else FathomElevation.card,
                shape = shape ?: RoundedCornerShape(radius),
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape ?: RoundedCornerShape(radius))
            .drawWithCache {
                val brush = artGradient(this.size, angle, colors.a, colors.b)
                val s = this.size.width / 100f
                val eclipseBrush = artGradient(
                    Size(60 * s, 60 * s),
                    angle,
                    colors.a,
                    colors.b,
                    topLeft = Offset(14 * s, 22 * s)
                )
                val wavePaths = if (artStyle == FathomArtStyle.Wave) List(5) { i ->
                    wavePath(30f + i * 12, 5f + i * 1.6f, 1.4f + i * 0.25f, wavePhase + i * 0.9f, s)
                } else emptyList()

                val typSplit by lazy {
                    Path().apply {
                        moveTo(0f, 100 * s)
                        lineTo(100 * s, 24 * s)
                        lineTo(100 * s, 100 * s)
                        close()
                    }
                }
                val initialText by lazy {
                    textMeasurer.measure(
                        artInitials(artist.ifEmpty { title }),
                        TextStyle(
                            fontFamily = FathomFonts.spaceGrotesk,
                            fontWeight = FontWeight.W700,
                            fontSize = (34 * s).toSp(),
                            letterSpacing = (-0.04).em
                        )
                    )
                }
                val titleText by lazy {
                    textMeasurer.measure(
                        title.take(16).uppercase(),
                        TextStyle(
                            fontFamily = FathomFonts.jetbrainsMono,
                            fontWeight = FontWeight.W500,
                            fontSize = (6 * s).toSp(),
                            letterSpacing = 0.14.em
                        )
                    )
                }
                val sheen = sheenBrush(this.size)
                val grain = grainPoints(this.size, 3.dp.toPx())
                val dot = 1.dp.toPx()
                val cover = ImageBitmap(
                    width = this.size.width.toInt().coerceAtLeast(1),
                    height = this.size.height.toInt().coerceAtLeast(1)
                )
                CanvasDrawScope().draw(this, layoutDirection, Canvas(cover), this.size) {
                    drawRect(brush)
                    when (artStyle) {
                        FathomArtStyle.Horizon -> drawHorizon(colors, s)
                        FathomArtStyle.Rings -> drawRings(colors, s)
                        FathomArtStyle.Blobstack -> drawBlobStack(colors, s)
                        FathomArtStyle.Eclipse -> drawEclipse(colors, s, eclipseBrush)
                        FathomArtStyle.Wave -> drawWave(colors, s, wavePaths)
                        FathomArtStyle.Grid -> drawGrid(colors, s)
                        FathomArtStyle.Type -> drawType(colors, typSplit, initialText, titleText, s)
                    }
                    drawRect(sheen)
                    if (BlendMode.Softlight.isSupported()) drawPoints(
                        grain,
                        PointMode.Points,
                        Color.White,
                        strokeWidth = dot,
                        cap = StrokeCap.Round,
                        alpha = 0.25f,
                        blendMode = BlendMode.Softlight
                    )
                }
                cover.prepareToDraw()
                onDrawBehind {
                    drawImage(cover)
                }
            })
}

@Preview
@Composable
private fun FathomAlbumArtPreview() {
    FathomTheme {
        Column(
            modifier = Modifier
                .padding(horizontal = 3.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FathomAlbumArt(
                "Undertow",
                "Ilse Fen",
                size = 240.dp,
                modifier = Modifier.padding(24.dp),
                palette = FathomArtPalette.Tide,
                style = FathomArtStyle.Type
            )
            FathomAlbumArt(
                "Undertow",
                "Ilse Fen",
                size = 96.dp,
                palette = FathomArtPalette.Ember,
                style = FathomArtStyle.Wave
            )
            FathomAlbumArt(
                "Salt Lines",
                "Mara Ode",
                size = 96.dp,
                palette = FathomArtPalette.Dusk,
                style = FathomArtStyle.Grid
            )
            FathomAlbumArt(
                "Undertow",
                "Ilse Fen",
                size = 96.dp,
                palette = FathomArtPalette.Night,
                style = FathomArtStyle.Horizon
            )
            FathomAlbumArt(
                "Salt Lines",
                "Mara Ode",
                size = 96.dp,
                palette = FathomArtPalette.Shore,
                style = FathomArtStyle.Rings
            )
            FathomAlbumArt(
                "Undertow",
                "Ilse Fen",
                size = 96.dp,
                palette = FathomArtPalette.Sun,
                style = FathomArtStyle.Blobstack
            )
            FathomAlbumArt(
                "Salt Lines",
                "Mara Ode",
                size = 96.dp,
                palette = FathomArtPalette.Tide,
                style = FathomArtStyle.Eclipse
            )
        }
    }
}


private fun DrawScope.drawHorizon(
    colors: FathomArtPalette,
    s: Float
) {
    /*sun*/
    drawCircle(
        colors.accent,
        radius = 15 * s,
        center = Offset(63 * s, 33 * s),
        alpha = 0.92f
    )
    /*sea*/
    drawRect(
        colors.deep,
        topLeft = Offset(0f, 62 * s),
        size = Size(100 * s, 38 * s),
        alpha = 0.62f
    )
    /*horizon*/
    drawRect(
        colors.accent,
        topLeft = Offset(0f, 61.4f * s),
        size = Size(100 * s, 0.7f * s),
        alpha = 0.5f
    )
    /*ripples*/
    drawOval(
        colors.accent,
        topLeft = Offset(50 * s, 68.9f * s),
        size = Size(26 * s, 2.2f * s),
        alpha = 0.34f
    )
    drawOval(
        colors.accent,
        topLeft = Offset(54 * s, 76.1f * s),
        size = Size(18 * s, 1.8f * s),
        alpha = 0.24f
    )
    drawOval(
        colors.accent,
        topLeft = Offset(57 * s, 83.3f * s),
        size = Size(12 * s, 1.4f * s),
        alpha = 0.16f
    )
}

private fun DrawScope.drawRings(
    colors: FathomArtPalette,
    s: Float
) {
    val ringCenter = Offset(52 * s, 54 * s)
    val ringStroke = Stroke(0.75f * s)
    for (i in 0 until 7) {
        drawCircle(
            colors.accent,
            radius = (46 - i * 6) * s,
            center = ringCenter,
            alpha = 0.18f + i * 0.05f,
            style = ringStroke
        )
    }
    drawCircle(colors.accent, radius = 5.5f * s, center = ringCenter, alpha = 0.9f)
}

private fun DrawScope.drawBlobStack(colors: FathomArtPalette, s: Float) {
    drawCircle(colors.accent, radius = 30 * s, center = Offset(34 * s, 37 * s), alpha = 0.88f)
    drawCircle(colors.deep, radius = 27 * s, center = Offset(66 * s, 66 * s), alpha = 0.9f)
    drawCircle(
        colors.accent,
        radius = 27 * s,
        center = Offset(66 * s, 66 * s),
        alpha = 0.6f,
        style = Stroke(0.8f * s)
    )
    drawLine(
        colors.accent,
        start = Offset(-2 * s, 86 * s),
        end = Offset(102 * s, 60 * s),
        strokeWidth = 0.7f * s,
        alpha = 0.42f
    )
}

private fun DrawScope.drawEclipse(colors: FathomArtPalette, s: Float, circleBrush: Brush) {
    drawRect(colors.deep)
    drawCircle(circleBrush, radius = 30 * s, center = Offset(44 * s, 52 * s))
    drawCircle(colors.deep, radius = 27 * s, center = Offset(62 * s, 40 * s), alpha = 0.92f)
    drawCircle(
        colors.accent,
        radius = 27 * s,
        center = Offset(62 * s, 40 * s),
        alpha = 0.5f,
        style = Stroke(0.6f * s)
    )
}

private fun DrawScope.drawWave(colors: FathomArtPalette, s: Float, paths: List<Path>) {
    for (i in paths.indices) {
        drawPath(
            paths[i],
            colors.accent,
            alpha = 0.5f - i * 0.06f,
            style = Stroke(1f * s, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawGrid(colors: FathomArtPalette, s: Float) {
    for (i in 0 until 49) {
        drawCircle(
            colors.accent,
            radius = 1.1f * s,
            center = Offset((14 + (i % 7) * 12) * s, (14 + (i / 7) * 12) * s),
            alpha = 0.3f
        )
    }
    drawCircle(colors.accent, radius = 13 * s, center = Offset(68 * s, 32 * s), alpha = 0.9f)
    drawLine(
        colors.deep,
        start = Offset(-4 * s, 84 * s),
        end = Offset(104 * s, 26 * s),
        strokeWidth = 2 * s,
        alpha = 0.55f
    )
}

private fun DrawScope.drawType(
    colors: FathomArtPalette,
    split: Path,
    initials: TextLayoutResult,
    title: TextLayoutResult,
    s: Float
) {
    drawPath(split, colors.deep, alpha = 0.5f)
    drawText(
        initials,
        colors.ink,
        topLeft = Offset(8 * s, 46 * s - initials.firstBaseline),
        alpha = 0.92f
    )
    drawText(
        title,
        colors.ink,
        topLeft = Offset(8 * s, 90 * s - title.firstBaseline),
        alpha = 0.62f
    )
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

private fun artGradient(
    size: Size,
    angleDegrees: Float,
    from: Color,
    to: Color,
    topLeft: Offset = Offset.Zero
): Brush {
    val rad = angleDegrees * PI.toFloat() / 180f
    val dx = cos(rad) * 0.5f
    val dy = sin(rad) * 0.5f
    return linearGradient(
        listOf(from, to),
        start = Offset(topLeft.x + size.width * (0.5f - dx), topLeft.y + size.height * (0.5f - dy)),
        end = Offset(topLeft.x + size.width * (0.5f + dx), topLeft.y + size.height * (0.5f + dy))
    )
}

private fun wavePath(yBase: Float, amp: Float, freq: Float, phase: Float, s: Float): Path {
    val path = Path()
    for (i in 0..26) {
        val x = -2f + i * 4f
        val y = yBase + sin(x / 100f * freq * 2f * PI.toFloat() + phase) * amp
        if (i == 0) path.moveTo(x * s, y * s) else path.lineTo(x * s, y * s)
    }
    return path
}

private fun artInitials(text: String): String =
    text.split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2)
        .joinToString("") { it.first().uppercase() }

private fun sheenBrush(size: Size): Brush {
    val rad = 150f * PI.toFloat() / 180f
    val dx = sin(rad)
    val dy = -cos(rad)
    val half = (abs(size.width * dx) + abs(size.height * dy)) / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f
    return Brush.linearGradient(
        0f to Color.White.copy(alpha = 0.30f),
        0.42f to Color.White.copy(alpha = 0f),
        0.42f to Color.Black.copy(alpha = 0f),
        1f to Color.Black.copy(alpha = 0.14f),
        start = Offset(cx - dx * half, cy - dy * half),
        end = Offset(cx + dx * half, cy + dy * half)
    )
}

private fun grainPoints(size: Size, step: Float): List<Offset> {
    val points = ArrayList<Offset>()
    var y = step / 2f
    while (y < size.height) {
        var x = step / 2f
        while (x < size.width) {
            points.add(Offset(x, y))
            x += step
        }
        y += step
    }
    return points
}