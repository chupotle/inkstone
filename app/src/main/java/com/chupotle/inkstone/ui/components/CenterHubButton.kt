package com.chupotle.inkstone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chupotle.inkstone.ui.theme.InkstoneDimens

/**
 * Material 3 squircle Floating Action Button sitting at the intersection of player cards.
 * Uses a crisp paper halo instead of a drop shadow so it separates cleanly from adjacent cards
 * (and inverted tiles) on monochrome e-ink panels. Switches to an inverted close FAB while in
 * Table-Wide Commander Damage mode, and supports long-press for instant e-ink refresh.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CenterHubButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
    isDismissMode: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colorScheme = MaterialTheme.colorScheme
    val containerColor = if (isDismissMode) colorScheme.inverseSurface else colorScheme.surface
    val contentColor = if (isDismissMode) colorScheme.inverseOnSurface else colorScheme.onSurface
    val borderColor = if (isDismissMode) colorScheme.inverseSurface else colorScheme.outline
    val haloShape = RoundedCornerShape(18.dp)
    val fabShape = MaterialTheme.shapes.medium

    Box(
        modifier = modifier
            .size(size)
            .clip(haloShape)
            .background(colorScheme.background)
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = when {
                        isDismissMode -> "Exit commander damage mode"
                        onLongClick != null -> "Open game menu, long press to refresh e-ink"
                        else -> "Open game menu"
                    }
                }
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
            shape = fabShape,
            color = containerColor,
            contentColor = contentColor,
            border = BorderStroke(InkstoneDimens.EmphasizedBorderWidth, borderColor),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isDismissMode) Icons.Rounded.Close else Icons.Rounded.Menu,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(size * 0.44f),
                )
            }
        }
    }
}
