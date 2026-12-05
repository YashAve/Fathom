package com.development.fathom.core.designsystem.component.fluid

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.development.fathom.R
import com.development.fathom.core.designsystem.theme.FathomElevation
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.util.lerp

/**
 * Displays a circular play/pause action button with press scale animation, ambient shadow glow,
 * and a directional gradient background.
 *
 * The design only supports two variants (`primary` and `warm`), so a [Boolean] flag is used
 * instead of an enum (matching `FathomEmptyState`).
 *
 * Press Animation:
 * - Scale animates from `1f` to `0.94f` while pressed using
 *   `tween(FathomMotion.quick, easing = FathomMotion.settle)` (matching `FathomButton`'s scale
 *   logic, adjusted from `0.972f` to `0.94f`).
 *
 * Root `Box` structure (`contentAlignment = Alignment.Center`) with modifier chain in order:
 * 1. `modifier.size(size)`
 * 2. `.clickable(interactionSource, indication = null, onClick = onToggle)`
 * 3. `.graphicsLayer { scaleX = scale; scaleY = scale }`
 * 4. `.shadow(elevation, CircleShape, ambientColor = glow, spotColor = glow)`:
 *    - **Primary** (`warm = false`): `elevation = 18.dp` (matching `--fa-glow-current-lg`),
 *      `glow = current.copy(alpha = if (isLight) GlowAlpha.currentLg else GlowAlpha.currentDarkLg)`
 *    - **Warm** (`warm = true`): `elevation = 10.dp` (matching `--fa-glow-warm`),
 *      `glow = warm.copy(alpha = if (isLight) GlowAlpha.warm else GlowAlpha.warmDark)`
 * 5. `.clip(CircleShape)`
 * 6. `.drawWithCache` linear gradient (`start = Offset.Zero`, `end = Offset(size.width, size.height)`,
 *    matching CSS `135deg` corner-to-corner on a square):
 *    - **Primary**: `currentLight` at `0f`, `current` at `0.52f`, `currentDeep` at `1f`
 *    - **Warm**: `warmLight` at `0f`, `warm` at `1f`
 *
 * Content:
 * - `FathomPlayPauseGlyph(playing, size = size * 0.42f, color = if (warm) Color.White else currentOn)`
 *
 * Previews & Next Steps:
 * - Include previews for: paused (primary), playing (primary), and warm states.
 * - **Step 3 (Upcoming):** Add outer beat ripples behind the circle (requiring overflow handling
 *   since they exceed the `Box` bounds) and `"Play"`/`"Pause"` accessibility labels for TalkBack.
 *
 * @param playing Whether media/session is currently playing, toggling the inner glyph state.
 * @param onToggle Callback invoked when the button is clicked.
 * @param modifier The [Modifier] to be applied to the circular button container.
 * @param size The diameter of the circular button. Defaults to `76.dp`.
 * @param warm Whether to apply the warm color palette and elevation instead of the primary theme.
 */

@Composable
fun FathomPlayButton(
    modifier: Modifier = Modifier,
    onToggle: () -> Unit = { },
    playing: Boolean,
    size: Dp = 76.dp,
    warm: Boolean,
    ripples: Boolean
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState().value
    val currentLight = FathomTheme.colors.currentLight
    val current = FathomTheme.colors.current
    val currentDeep = FathomTheme.colors.currentDeep
    val warmLight = FathomTheme.colors.warmLight
    val warmColor = FathomTheme.colors.warm
    val description = stringResource(if (playing) R.string.pause else R.string.play)

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(FathomMotion.quick, easing = FathomMotion.settle)
    )
    val glow = if (warm) {
        warmColor.copy(if (FathomTheme.colors.isLight) FathomElevation.GlowAlpha.warm else FathomElevation.GlowAlpha.warmDark)
    } else {
        current.copy(if (FathomTheme.colors.isLight) FathomElevation.GlowAlpha.currentLg else FathomElevation.GlowAlpha.currentDark)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (ripples) FathomRippleEmitter(
            modifier = Modifier.requiredSize(size * 1.05f),
            size = size * 1.05f,
            count = 3,
            durationMillis = 1900,
            staggerMillis = 520,
            strokeWidth = 1.5.dp,
            variant = FathomRippleVariant.Beat,
            color = if (warm) warmColor else current,
            playing = playing
        )
        Box(
            modifier = Modifier
                .size(size)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onToggle,
                    role = Role.Button
                )
                .semantics{
                    contentDescription = description
                }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .shadow(
                    elevation = if (warm) 10.dp else 18.dp,
                    shape = CircleShape,
                    ambientColor = glow,
                    spotColor = glow
                )
                .clip(CircleShape)
                .drawWithCache {
                    val gradients = if (warm) {
                        arrayOf(
                            0f to warmLight,
                            1f to warmColor
                        )
                    } else {
                        arrayOf(
                            0f to currentLight,
                            0.52f to current,
                            1f to currentDeep
                        )
                    }
                    val brush = Brush.linearGradient(
                        colorStops = gradients,
                        start = Offset.Zero,
                        end = Offset(this.size.width, this.size.height)
                    )
                    onDrawBehind {
                        drawCircle(
                            radius = size.toPx(),
                            brush = brush
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            FathomPlayPauseGlyph(
                playing = playing,
                size = size * 0.42f,
                color = if (warm) Color.White else FathomTheme.colors.currentOn
            )
        }
    }
}

@Composable
fun FathomPlayPauseGlyph(
    playing: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    color: Color = FathomTheme.colors.currentOn
) {
    val t by animateFloatAsState(
        targetValue = if (playing) 1f else 0f,
        animationSpec = tween(340, easing = FathomMotion.morph)
    )

    Spacer(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val scale = this.size.minDimension / 24f
                val left = Path()
                val right = Path()
                val outline = Stroke(width = 1.4f * scale, join = StrokeJoin.Round)
                onDrawBehind {
                    morphQuad(left, PLAY_L, PAUSE_L, t, scale)
                    morphQuad(right, PLAY_R, PAUSE_R, t, scale)
                    drawPath(left, color)
                    drawPath(left, color, style = outline)
                    drawPath(right, color)
                    drawPath(right, color, style = outline)
                }
            })
}

@Preview
@Composable
private fun FathomPlayButtonPreview() {
    var playing by remember { mutableStateOf(false) }
    FathomTheme {
        FathomPlayButton(
            playing = playing,
            onToggle = {
                playing = !playing
            },
            warm = false,
            ripples = true
        )
    }
}

private val PLAY_L = floatArrayOf(9f, 5.6f, 14f, 8.8f, 14f, 15.2f, 9f, 18.4f)
private val PLAY_R = floatArrayOf(14f, 8.8f, 19f, 12f, 19f, 12f, 14f, 15.2f)
private val PAUSE_L = floatArrayOf(8.5f, 6f, 11.4f, 6f, 11.4f, 18f, 8.5f, 18f)
private val PAUSE_R = floatArrayOf(13.1f, 6f, 16f, 6f, 16f, 18f, 13.1f, 18f)

private fun morphQuad(path: Path, from: FloatArray, to: FloatArray, t: Float, scale: Float) {
    path.rewind()
    for (i in 0 until 4) {
        val x = lerp(from[i * 2], to[i * 2], t) * scale
        val y = lerp(from[i * 2 + 1], to[i * 2 + 1], t) * scale
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
}