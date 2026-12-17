package com.development.fathom.core.designsystem.component.media

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.development.fathom.R
import com.development.fathom.core.designsystem.component.core.FathomIconButton
import com.development.fathom.core.designsystem.component.core.FathomIconButtonSize
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomRadius
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography
import com.development.fathom.core.util.lerp
import kotlinx.coroutines.isActive

@Composable
fun FathomTrackRow(
    title: String,
    artist: String,
    modifier: Modifier = Modifier,
    index: Int? = null,
    showIndex: Boolean = false,
    artSize: Dp = 56.dp,
    duration: String? = null,
    playing: Boolean = false,
    active: Boolean = false,
    enabled: Boolean = true,
    paused: Boolean = false,
    art: (@Composable () -> Unit)? = { FathomAlbumArt(title, artist, size = artSize) },
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onMore: (() -> Unit)? = null
) {
    val highlight = active || playing
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState().value

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.99f else 1f,
        animationSpec = tween(FathomMotion.quick, easing = FathomMotion.settle)
    )
    val background by animateColorAsState(
        targetValue = when {
            pressed -> FathomTheme.colors.bgPress
            highlight -> FathomTheme.colors.currentWash
            else -> Color.Transparent
        },
        animationSpec = tween(FathomMotion.base, easing = FathomMotion.glide)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                        role = Role.Button
                    )
                } else Modifier
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(RoundedCornerShape(FathomRadius.md))
            .drawBehind {
                drawRect(background)
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showIndex && index != null) {
            Text(
                text = index.toString().padStart(2, '0'),
                style = FathomTypography.labelMedium.copy(color = FathomTheme.colors.fgTertiary),
                modifier = Modifier.width(22.dp),
                textAlign = TextAlign.End
            )
        }
        art?.invoke()
        Column(
            modifier = Modifier
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = FathomTypography.bodyLarge.copy(
                    fontWeight = if (highlight) FontWeight.W600 else FontWeight.W500,
                    lineHeight = 1.3.em,
                    color = if (highlight) FathomTheme.colors.textAccent else FathomTheme.colors.fgPrimary
                )
            )
            Text(
                artist,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = FathomTypography.bodySmall.copy(
                    fontWeight = FontWeight.W400,
                    lineHeight = 1.4.em,
                    color = FathomTheme.colors.fgTertiary
                )
            )
        }
        if (playing) {
            Equaliser(paused = paused)
        } else {
            if (duration != null) {
                Text(
                    duration,
                    style = FathomTypography.labelMedium.copy(
                        color = FathomTheme.colors.fgTertiary,
                        fontFeatureSettings = "tnum"
                    )
                )
            }
        }
        trailing?.invoke()
        if (onMore != null) {
            FathomIconButton(
                icon = Icons.Outlined.MoreVert,
                label = stringResource(R.string.more_options_for, title),
                size = FathomIconButtonSize.Small,
                onClick = onMore
            )
        }
    }
}

@Composable
private fun Equaliser(modifier: Modifier = Modifier, paused: Boolean) {
    var time by remember { mutableFloatStateOf(0f) }
    var reducedMotion by remember { mutableStateOf(false) }
    val label = stringResource(R.string.now_playing)
    val current = FathomTheme.colors.current

    LaunchedEffect(paused) {
        reducedMotion = coroutineContext[MotionDurationScale]?.scaleFactor == 0f
        if (reducedMotion || paused) return@LaunchedEffect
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
            .size(width = 14.dp, height = 16.dp)
            .semantics {
                contentDescription = label
            }
            .drawWithCache {
                val barWidth = 3.dp.toPx()
                val step = 5.5.dp.toPx()
                val corner = CornerRadius(barWidth / 2f)
                onDrawBehind {
                    for (i in 0 until 3) {
                        val t = (time - EQ_DELAYS[i]).coerceAtLeast(0f)
                        val scale =
                            if (reducedMotion) 1f else eqScale((t % EQ_DURATIONS[i]) / EQ_DURATIONS[i])
                        val h = size.height * scale
                        drawRoundRect(
                            current,
                            topLeft = Offset(i * step, size.height - h),
                            size = Size(barWidth, h),
                            cornerRadius = corner
                        )
                    }
                }
            })
}

@Preview
@Composable
private fun FathomTrackRowPreview() {
    FathomTheme {
        FathomTrackRow(
            "Salt Lines",
            "Mara Ode",
            duration = "5:01",
            index = 3,
            showIndex = true,
            art = null,
            onMore = { }
        )
    }
}

private fun eqScale(p: Float): Float = when {
    p < 0.3f -> lerp(0.35f, 1f, FathomMotion.tide.transform(p / 0.3f))
    p < 0.6f -> lerp(1f, 0.55f, FathomMotion.tide.transform((p - 0.3f) / 0.3f))
    else -> lerp(0.55f, 0.35f, FathomMotion.tide.transform((p - 0.6f) / 0.4f))
}

private val EQ_DURATIONS = floatArrayOf(1.15f, 0.94f, 1.32f)
private val EQ_DELAYS = floatArrayOf(0f, 0.18f, 0.38f)