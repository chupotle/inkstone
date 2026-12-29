package com.chupotle.inkstone.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.chupotle.inkstone.ui.theme.EInkPalette

/**
 * Central Lotus-style hub button sitting at the intersection of player tiles.
 * Switches to an inverted close (✕) button while in Table-Wide Commander Damage mode.
 * Supports an optional long-press gesture for instant e-ink screen refresh.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CenterHubButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    isDismissMode: Boolean = false,
    onLongClick: (() -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg = if (isDismissMode) EInkPalette.Ink else EInkPalette.Paper
    val fg = if (isDismissMode) EInkPalette.Paper else EInkPalette.Ink

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(width = 3.5.dp, color = EInkPalette.Ink, shape = CircleShape)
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
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.46f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = 3.dp.toPx()

            if (isDismissMode) {
                val pad = w * 0.14f
                drawLine(
                    color = fg,
                    start = Offset(pad, pad),
                    end = Offset(w - pad, h - pad),
                    strokeWidth = stroke,
                    cap = StrokeCap.Square,
                )
                drawLine(
                    color = fg,
                    start = Offset(w - pad, pad),
                    end = Offset(pad, h - pad),
                    strokeWidth = stroke,
                    cap = StrokeCap.Square,
                )
            } else {
                // Crisp diamond emblem
                val diamond = Path().apply {
                    moveTo(w / 2f, 0f)
                    lineTo(w, h / 2f)
                    lineTo(w / 2f, h)
                    lineTo(0f, h / 2f)
                    close()
                }
                drawPath(diamond, color = fg, style = Stroke(width = stroke))
                drawCircle(
                    color = fg,
                    radius = w * 0.14f,
                    center = Offset(w / 2f, h / 2f),
                )
            }
        }
    }
}
