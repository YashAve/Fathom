package com.development.fathom.core.designsystem.component.feedback

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.development.fathom.R
import com.development.fathom.core.designsystem.component.fluid.FathomBlobShape
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomRadius
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography

enum class FathomLoadingStateVariant { Rows, Pulse }

@Composable
fun FathomLoadingState(
    modifier: Modifier = Modifier,
    count: Int = 5,
    variant: FathomLoadingStateVariant = FathomLoadingStateVariant.Rows,
    message: String = stringResource(R.string.loading_message)
) {
    val busy = modifier.clearAndSetSemantics {
        contentDescription = message
        progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        liveRegion = LiveRegionMode.Polite
    }

    val shimmer by rememberInfiniteTransition().animateFloat(
        0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing))
    )

    when (variant) {
        FathomLoadingStateVariant.Rows -> {
            Column(
                modifier = busy,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(count) { i ->
                    val phase = { (shimmer - i * 110f / 2400f).mod(1f) }
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SkeletonBar(
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(FathomRadius.art),
                            phase
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SkeletonBar(
                                modifier = Modifier
                                    .fillMaxWidth(0.62f - i * 0.02f)
                                    .height(14.dp),
                                CircleShape,
                                phase
                            )
                            SkeletonBar(
                                modifier = Modifier
                                    .fillMaxWidth(0.38f - i * 0.04f)
                                    .height(10.dp),
                                CircleShape,
                                phase
                            )
                        }
                    }
                }
            }
        }

        FathomLoadingStateVariant.Pulse -> {
            Column(
                modifier = busy
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FathomBlobShape(
                    size = 104.dp,
                    baseRadius = 34.dp,
                    travel = 7.dp,
                    period = 9f,
                    jitter = 6f,
                    opacity = 0.34f
                )
                Text(
                    text = message,
                    style = FathomTypography.bodyMedium.copy(color = FathomTheme.colors.fgTertiary),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SkeletonBar(
    modifier: Modifier = Modifier,
    shape: Shape,
    phase: () -> Float
) {
    val bgSunken = FathomTheme.colors.bgSunken
    val currentWash = FathomTheme.colors.currentWash

    Spacer(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val brush = Brush.horizontalGradient(
                    0f to bgSunken,
                    0.45f to currentWash,
                    0.9f to bgSunken,
                    startX = 0f,
                    endX = 2.2f * size.width,
                    tileMode = TileMode.Repeated
                )
                onDrawBehind {
                    drawShimmer(brush = brush, phase())
                }
            })
}

private fun DrawScope.drawShimmer(brush: Brush, phase: Float) {
    val offset = -4.4f * size.width * FathomMotion.tide.transform(phase)
    translate(left = offset) {
        drawRect(brush, topLeft = Offset(-offset, 0f), size = size)
    }
}

@Preview
@Composable
private fun FathomLoadingStateRowsPreview() {
    FathomTheme {
        FathomLoadingState(count = 4)
    }
}

@Preview
@Composable
private fun FathomLoadingStatePulsePreview() {
    FathomTheme {
        FathomLoadingState(variant = FathomLoadingStateVariant.Pulse)
    }
}