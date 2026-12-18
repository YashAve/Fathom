package com.development.fathom.core.designsystem.component.media

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.development.fathom.R
import com.development.fathom.core.designsystem.component.core.FathomIconButton
import com.development.fathom.core.designsystem.component.core.FathomIconButtonSize
import com.development.fathom.core.designsystem.component.fluid.FathomPlayPauseGlyph
import com.development.fathom.core.designsystem.theme.FathomElevation
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomRadius
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography

@Composable
fun FathomMiniPlayer(
    title: String,
    artist: String,
    modifier: Modifier = Modifier,
    playing: Boolean = false,
    progress: Float,
    onToggle: () -> Unit = { },
    onNext: (() -> Unit)? = null,
    onExpand: () -> Unit = { }
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState().value
    val isLight = FathomTheme.colors.isLight
    val label = stringResource(R.string.mini_player_label, title, artist)
    val currentLight = FathomTheme.colors.currentLight
    val current = FathomTheme.colors.current
    val currentDeep = FathomTheme.colors.currentDeep

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(FathomMotion.base, easing = FathomMotion.settle)
    )
    val p by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(FathomMotion.slow, easing = FathomMotion.glide)
    )
    val shadow =
        FathomTheme.colors.shadowTint.copy(if (isLight) FathomElevation.Light.md else FathomElevation.Dark.md)
    val glass =
        Brush.verticalGradient(
            listOf(FathomTheme.colors.glassTop, FathomTheme.colors.glassBottom)
        )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = true,
                onClick = onExpand,
                role = Role.Button
            )
            .semantics {
                contentDescription = label
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = FathomElevation.float,
                shape = RoundedCornerShape(FathomRadius.md),
                ambientColor = shadow,
                spotColor = shadow
            )
            .clip(RoundedCornerShape(FathomRadius.md))
            .background(glass)
            .drawBehind {
                val h = 2.5.dp.toPx()
                val px = p * size.width
                val y = size.height - h
                val brush = Brush.horizontalGradient(
                    listOf(currentLight, current, currentDeep),
                    startX = 0f,
                    endX = px
                )
                drawRect(
                    color = current.copy(alpha = 0.14f),
                    topLeft = Offset(0f, y)
                )
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(0f, y),
                    size = Size(px, h),
                    cornerRadius = CornerRadius(h / 2f)
                )
            }
            .border(
                width = 1.dp, color = FathomTheme.colors.borderSubtle, shape = RoundedCornerShape(
                    FathomRadius.md
                )
            )
            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FathomAlbumArt(title, artist, size = 48.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = FathomTypography.bodyMedium.copy(
                    fontWeight = FontWeight.W500,
                    lineHeight = 1.3.em,
                    color = FathomTheme.colors.fgPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = artist,
                style = FathomTypography.bodySmall.copy(
                    fontWeight = FontWeight.W400,
                    lineHeight = 1.35.em,
                    color = FathomTheme.colors.fgTertiary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        FathomMiniPlayerButton(playing = playing, onToggle = onToggle)
        if (onNext != null) {
            FathomIconButton(
                icon = Icons.Outlined.SkipNext,
                label = stringResource(R.string.next_track),
                size = FathomIconButtonSize.Small,
                iconSize = 25.dp,
                onClick = onNext
            )
        }
    }
}


@Composable
private fun FathomMiniPlayerButton(
    modifier: Modifier = Modifier,
    playing: Boolean,
    onToggle: () -> Unit
) {
    val isLight = FathomTheme.colors.isLight
    val glow =
        FathomTheme.colors.current.copy(alpha = if (isLight) FathomElevation.GlowAlpha.current else FathomElevation.GlowAlpha.currentDark)
    val description = stringResource(if (playing) R.string.pause else R.string.play)
    val currentLight = FathomTheme.colors.currentLight
    val current = FathomTheme.colors.current
    val currentDeep = FathomTheme.colors.currentDeep

    Box(
        modifier = modifier
            .size(40.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = true,
                onClick = onToggle,
                role = Role.Button
            )
            .semantics { contentDescription = description }
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = glow,
                spotColor = glow
            )
            .clip(CircleShape)
            .drawWithCache {
                val brush = Brush.linearGradient(
                    Pair(0f, currentLight),
                    Pair(0.52f, current),
                    Pair(1f, currentDeep),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
                onDrawBehind {
                    drawCircle(brush)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        FathomPlayPauseGlyph(playing = playing, size = 18.dp, color = FathomTheme.colors.currentOn)
    }
}

@Preview
@Composable
private fun FathomMiniPlayerPreview() {
    FathomTheme {
        Box(
            modifier = Modifier
                .background(FathomTheme.colors.currentWash)
                .padding(16.dp)
        ) {
            FathomMiniPlayer(
                "Undertow",
                "Ilse Fen",
                playing = true,
                progress = 0.35f,
                onNext = { }
            )
        }
    }
}