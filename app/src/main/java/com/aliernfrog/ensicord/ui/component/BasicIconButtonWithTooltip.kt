package com.aliernfrog.ensicord.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import io.github.aliernfrog.shared.ui.component.PlainTextTooltipContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicIconButtonWithTooltip(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tooltipPositioning: TooltipAnchorPosition = TooltipAnchorPosition.Above,
    containerSize: DpSize = IconButtonDefaults.smallContainerSize(),
    iconSize: Dp = IconButtonDefaults.smallIconSize,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = contentColorFor(containerColor),
) {
    PlainTextTooltipContainer(
        tooltipText = contentDescription,
        positioning = tooltipPositioning,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(containerSize)
                .clip(CircleShape)
                .background(containerColor)
                .background(
                    if (enabled) Color.Transparent else contentColor.copy(alpha = 0.1f)
                )
                .then(
                    if (enabled) Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = contentColor),
                        onClick = onClick
                    ) else Modifier
                )
        ) {
            Icon(
                painter = icon,
                contentDescription = contentDescription,
                tint = contentColor.copy(
                    alpha = if (enabled) 1f else 0.7f
                ),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}