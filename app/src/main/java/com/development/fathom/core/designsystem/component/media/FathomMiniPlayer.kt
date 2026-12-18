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
import androidx.compose.ui.draw.shadow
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
    progress: Float = 0f,
    onToggle: () -> Unit = { },
    onNext: (() -> Unit)? = null,
    onExpand: () -> Unit = { }
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.collectIsPressedAsState().value
    val isLight = FathomTheme.colors.isLight
    val label = stringResource(R.string.mini_player_label, title, artist)

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(FathomMotion.base, easing = FathomMotion.settle)
    )
    val shadow =
        FathomTheme.colors.shadowTint.copy(if (isLight) FathomElevation.Light.md else FathomElevation.Dark.md)
    val glass = Brush.linearGradient(
        Pair(0f, FathomTheme.colors.glassTop),
        Pair(1f, FathomTheme.colors.glassBottom)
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
        if (onNext != null) {
            FathomIconButton(
                icon = Icons.Outlined.SkipNext,
                label = stringResource(R.string.next_track),
                size = FathomIconButtonSize.Small,
                onClick = onNext
            )
        }
    }
}

@Preview
@Composable
private fun FathomMiniPlayerPreview() {
    FathomTheme {
        Box(modifier = Modifier
            .background(FathomTheme.colors.currentWash)
            .padding(16.dp)) {
            FathomMiniPlayer(
                "Undertow",
                "Ilse Fen",
                onNext = { }
            )
        }
    }
}