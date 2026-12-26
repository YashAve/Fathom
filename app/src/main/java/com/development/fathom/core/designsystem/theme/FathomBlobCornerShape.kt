package com.development.fathom.core.designsystem.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

class FathomBlobCornerShape(
    private val horizontal: FloatArray,
    private val vertical: FloatArray
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = w,
                bottom = h,
                topLeftCornerRadius = CornerRadius(horizontal[0] * w, vertical[0] * h),
                topRightCornerRadius = CornerRadius(horizontal[1] * w, vertical[1] * h),
                bottomRightCornerRadius = CornerRadius(horizontal[2] * w, vertical[2] * h),
                bottomLeftCornerRadius = CornerRadius(horizontal[3] * w, vertical[3] * h)
            )
        )
    }
}

object FathomBlobCorners {
    val blob1: Shape = FathomBlobCornerShape(floatArrayOf(0.62f, 0.38f, 0.46f, 0.54f), floatArrayOf(0.55f, 0.43f, 0.57f, 0.45f))
    val blob2: Shape = FathomBlobCornerShape(floatArrayOf(0.42f, 0.58f, 0.63f, 0.37f), floatArrayOf(0.48f, 0.62f, 0.38f, 0.52f))
    val blob3: Shape = FathomBlobCornerShape(floatArrayOf(0.57f, 0.43f, 0.38f, 0.62f), floatArrayOf(0.62f, 0.40f, 0.60f, 0.38f))
    val blob4: Shape = FathomBlobCornerShape(floatArrayOf(0.48f, 0.52f, 0.55f, 0.45f), floatArrayOf(0.40f, 0.58f, 0.42f, 0.60f))
}