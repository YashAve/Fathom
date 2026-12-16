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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.development.fathom.R
import com.development.fathom.core.designsystem.component.core.FathomIconButton
import com.development.fathom.core.designsystem.component.core.FathomIconButtonSize
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomRadius
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography

@Composable
fun FathomTrackRow(
    title: String,
    artist: String,
    modifier: Modifier = Modifier,
    duration: String? = null,
    playing: Boolean = false,
    active: Boolean = false,
    enabled: Boolean = false,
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
                        enabled = true,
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
        FathomAlbumArt(title, artist, size = 56.dp)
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
            if (duration != null) {
                Text(
                    duration,
                    style = FathomTypography.labelMedium.copy(
                        color = FathomTheme.colors.fgTertiary,
                        fontFeatureSettings = "tnum"
                    )
                )
            }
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
}

@Preview
@Composable
private fun FathomTrackRowPreview() {
    FathomTheme {
        FathomTrackRow(
            "Salt Lines",
            "Mara Ode",
            playing = true,
            enabled = false
        )
    }
}