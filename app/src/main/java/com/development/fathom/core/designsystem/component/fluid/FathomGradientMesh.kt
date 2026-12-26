package com.development.fathom.core.designsystem.component.fluid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import com.development.fathom.core.designsystem.theme.FathomMotion
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.util.lerp
import kotlinx.coroutines.isActive
import kotlin.math.min

@Composable
fun FathomGradientMesh(
    modifier: Modifier = Modifier,
    warmth: () -> Float = { 1f },
    intensity: Float = 1f
) {
    var time by remember { mutableFloatStateOf(0f) }
    val isLight = FathomTheme.colors.isLight
    val current = FathomTheme.colors.current
    val warmColor = FathomTheme.colors.warm

    LaunchedEffect(Unit) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (isActive) {
            withFrameNanos { now ->
                time = (now - start) / 1_000_000_000f
            }
        }
    }

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .graphicsLayer()
            .drawWithCache {
                val box = Rect(
                    left = -0.25f * size.width,
                    top = -0.25f * size.height,
                    right = 1.25f * size.width,
                    bottom = 1.25f * size.height
                )
                val washes = meshWashes(isLight, current, warmColor).map { it.place(box) }
                val seconds = FathomMotion.mesh / 1000f
                onDrawBehind {
                    val p = (time % seconds) / seconds
                    val driftScale = meshKey(MESH_SCALE, p)
                    val warmAlpha = intensity * warmth().coerceIn(0f, 1f)
                    withTransform({
                        translate(meshKey(MESH_X, p) * box.width, meshKey(MESH_Y, p) * box.height)
                        scale(driftScale, driftScale, pivot = center)
                    }) {
                        washes.forEachIndexed { i, wash ->
                            val alpha = if (i == 0) warmAlpha else intensity
                            if (alpha > 0f) {
                                scale(1f, wash.squash, pivot = wash.center) {
                                    drawCircle(wash.brush, radius = wash.radius, center = wash.center, alpha = alpha)
                                }
                            }
                        }
                    }
                }
            }
    )
}

private class MeshWash(
    val color: Color,
    val alpha: Float,
    val x: Float,
    val y: Float,
    val rx: Float,
    val ry: Float,
    val stop: Float
) {
    fun place(box: Rect): PlacedWash {
        val center = Offset(box.left + x * box.width, box.top + y * box.height)
        val radius = rx * box.width
        return PlacedWash(
            center = center,
            radius = radius,
            squash = ry * box.height / radius,
            brush = Brush.radialGradient(
                0f to color.copy(alpha = alpha),
                stop to color.copy(alpha = 0f),
                center = center,
                radius = radius
            )
        )
    }
}

private class PlacedWash(
    val center: Offset,
    val radius: Float,
    val squash: Float,
    val brush: Brush
)

private fun meshWashes(isLight: Boolean, current: Color, warmColor: Color): List<MeshWash> =
    if (isLight) {
        listOf(
            MeshWash(warmColor, 0.16f, 0.88f, 0.04f, 0.50f, 0.42f, 0.70f),
            MeshWash(current, 0.18f, 0.96f, 0.62f, 0.55f, 0.45f, 0.72f),
            MeshWash(current, 0.24f, 0.18f, 0.08f, 0.60f, 0.50f, 0.70f)
        )
    } else {
        listOf(
            MeshWash(warmColor, 0.14f, 0.90f, 0.02f, 0.52f, 0.44f, 0.70f),
            MeshWash(current, 0.16f, 0.98f, 0.60f, 0.58f, 0.48f, 0.72f),
            MeshWash(current, 0.20f, 0.16f, 0.06f, 0.62f, 0.52f, 0.70f)
        )
    }

private val MESH_X = floatArrayOf(0f, -0.03f, 0.025f, 0.035f, 0f)
private val MESH_Y = floatArrayOf(0f, 0.025f, 0.04f, -0.02f, 0f)
private val MESH_SCALE = floatArrayOf(1f, 1.06f, 1.02f, 1.07f, 1f)

private fun meshKey(keys: FloatArray, p: Float): Float {
    val k = min((p * 4f).toInt(), 3)
    val local = p * 4f - k
    return lerp(keys[k], keys[k + 1], FathomMotion.tide.transform(local))
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun FathomGradientMeshPreview() {
    FathomTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FathomTheme.colors.bgBase)
        ) {
            FathomGradientMesh()
        }
    }
}