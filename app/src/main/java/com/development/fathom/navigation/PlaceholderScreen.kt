package com.development.fathom.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.development.fathom.core.designsystem.theme.FathomTheme

@Composable
fun PlaceholderScreen(
    name: String,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .then(
                if (onClick != null) Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = true,
                        onClick = onClick,
                        role = Role.Button
                    ) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(text = name, color = FathomTheme.colors.fgPrimary)
    }
}