package com.development.fathom.core.designsystem.component.core

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.development.fathom.core.designsystem.theme.FathomElevation
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomRadius
import com.development.fathom.core.designsystem.theme.FathomTheme

enum class FathomIconButtonSize(val target: Dp, val iconSize: Dp) {
    Small(40.dp, 19.dp),
    Medium(48.dp, 22.dp),
    Large(56.dp, 26.dp)
}

enum class FathomIconButtonVariant { Plain, Tonal, Filled, Raised }

@Preview
@Composable
fun FathomIconButton(
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Search,
    label: String = "Fathom",
    variant: FathomIconButtonVariant = FathomIconButtonVariant.Plain,
    size: FathomIconButtonSize = FathomIconButtonSize.Medium,
    iconSize: Dp = size.iconSize,
    active: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit = { }
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val currentLight = FathomTheme.colors.currentLight
    val current = FathomTheme.colors.current
    val currentDeep = FathomTheme.colors.currentDeep

    val content = when (variant) {
        FathomIconButtonVariant.Plain -> FathomTheme.colors.fgSecondary
        FathomIconButtonVariant.Tonal -> FathomTheme.colors.textAccent
        FathomIconButtonVariant.Filled -> FathomTheme.colors.currentOn
        FathomIconButtonVariant.Raised -> FathomTheme.colors.fgPrimary
    }

    val glow = when (variant) {
        FathomIconButtonVariant.Filled -> Modifier.shadow(
            10.dp,
            RoundedCornerShape(FathomRadius.button),
            ambientColor = FathomTheme.colors.current.copy(FathomElevation.GlowAlpha.current),
            spotColor = FathomTheme.colors.current.copy(FathomElevation.GlowAlpha.current)
        )

        FathomIconButtonVariant.Raised -> Modifier.shadow(
            FathomElevation.card,
            RoundedCornerShape(FathomRadius.button)
        )

        else -> Modifier
    }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = tween(FathomMotion.quick, easing = FathomMotion.settle)
    )

    val contentColor by animateColorAsState(
        targetValue = if (active && variant != FathomIconButtonVariant.Filled) FathomTheme.colors.textAccent else content,
        tween(FathomMotion.base, easing = FathomMotion.glide)
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (isPressed && variant != FathomIconButtonVariant.Filled) FathomTheme.colors.bgPress
        else if (variant == FathomIconButtonVariant.Tonal) FathomTheme.colors.currentWash
        else if (variant == FathomIconButtonVariant.Raised) FathomTheme.colors.bgRaised
        else Color.Transparent,
        animationSpec = tween(FathomMotion.base, easing = FathomMotion.glide)
    )

    Box(
        modifier = modifier
            .size(size.target)
            .then(glow)
            .clip(RoundedCornerShape(FathomRadius.button))
            .then(
                when (variant) {
                    FathomIconButtonVariant.Filled -> Modifier.drawWithCache {
                        val brush = Brush.linearGradient(
                            Pair(0f, currentLight),
                            Pair(0.52f, current),
                            Pair(1f, currentDeep),
                            end = Offset(this.size.width, this.size.height)
                        )
                        onDrawBehind {
                            drawRoundRect(
                                brush,
                                cornerRadius = CornerRadius(FathomRadius.button.toPx())
                            )
                        }
                    }

                    else -> Modifier.background(backgroundColor)
                })
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                indication = null,
                interactionSource = interactionSource,
                enabled = enabled,
                onClick = { onClick() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            label,
            modifier = Modifier
                .size(iconSize),
            tint = contentColor
        )
    }
}