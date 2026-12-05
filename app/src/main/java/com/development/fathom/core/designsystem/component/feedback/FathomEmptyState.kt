package com.development.fathom.core.designsystem.component.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.development.fathom.core.designsystem.component.core.FathomButton
import com.development.fathom.core.designsystem.component.core.FathomButtonSize
import com.development.fathom.core.designsystem.component.core.FathomButtonVariant
import com.development.fathom.core.designsystem.component.fluid.FathomBlobShape
import com.development.fathom.core.designsystem.theme.FathomTheme
import com.development.fathom.core.designsystem.theme.FathomTypography

@Composable
fun FathomEmptyState(
    modifier: Modifier = Modifier,
    title: String,
    body: String? = null,
    size: Dp = 120.dp,
    warm: Boolean = false,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp)
            .semantics(mergeDescendants = true) {
                
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FathomBlobShape(
            size = size,
            baseRadius = size * 0.33f,
            travel = size * 0.55f,
            period = 16f,
            jitter = 5f,
            opacity = 0.28f,
            from = if (warm) FathomTheme.colors.warmLight else FathomTheme.colors.currentLight,
            to = if (warm) FathomTheme.colors.warm else FathomTheme.colors.current
        )
        Text(
            text = title,
            style = FathomTypography.titleLarge.copy(color = FathomTheme.colors.fgPrimary),
            textAlign = TextAlign.Center
        )
        if (body != null) {
            Text(
                text = body,
                style = FathomTypography.bodyMedium.copy(color = FathomTheme.colors.fgSecondary),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 240.dp)
            )
        }
        if (action != null) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
            ) {
                action()
            }
        }
    }
}

@Preview
@Composable
private fun FathomEmptyStatePreview() {
    FathomTheme {
        FathomEmptyState(
            title = "Nothing here yet.",
            body = "Add some sound.",
            action = {
                FathomButton(
                    text = "Find music",
                    variant = FathomButtonVariant.Secondary,
                    size = FathomButtonSize.Small,
                    block = false
                )
            }
        )
    }
}