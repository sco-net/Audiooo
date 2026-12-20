package com.audiooo.player.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import kotlin.math.abs

/**
 * Slim, quiet slider used by the seek bar and the equalizer. A 3dp track with a
 * small accent thumb: no stop indicators, no bar thumb, nothing that competes
 * with the artwork.
 */
@Composable
fun AudioooSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    var dragging by remember { mutableStateOf(false) }
    val thumbRadius by animateFloatAsState(
        targetValue = if (dragging) 7f else 5.5f,
        animationSpec = tween(120),
        label = "thumbRadius",
    )

    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.outline
    val thumbColor = if (enabled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    fun valueFor(x: Float, width: Int): Float {
        if (width <= 0) return valueRange.start
        val ratio = (x / width).coerceIn(0f, 1f)
        return valueRange.start + ratio * span
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = fraction,
                    range = 0f..1f,
                )
                if (enabled) {
                    setProgress { target ->
                        onValueChange(valueRange.start + target.coerceIn(0f, 1f) * span)
                        onValueChangeFinished?.invoke()
                        true
                    }
                }
            }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    dragging = false
                    onValueChange(valueFor(offset.x, size.width))
                    onValueChangeFinished?.invoke()
                }
            }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        onValueChange(valueFor(offset.x, size.width))
                    },
                    onDragEnd = {
                        dragging = false
                        onValueChangeFinished?.invoke()
                    },
                    onDragCancel = { dragging = false },
                ) { change, _ ->
                    change.consume()
                    onValueChange(valueFor(change.position.x, size.width))
                }
            },
    ) {
        val centerY = size.height / 2f
        val trackHeight = 3.dp.toPx()
        val radius = trackHeight / 2f
        val thumbX = (fraction * size.width).coerceIn(thumbRadius.dp.toPx(), size.width - thumbRadius.dp.toPx())
            .takeIf { size.width > 0f } ?: 0f

        drawRoundRect(
            color = inactiveColor,
            topLeft = Offset(0f, centerY - radius),
            size = Size(size.width, trackHeight),
            cornerRadius = CornerRadius(radius, radius),
        )
        if (fraction > 0f) {
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(0f, centerY - radius),
                size = Size(thumbX.coerceAtLeast(0f), trackHeight),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
        if (enabled && abs(size.width) > 0f) {
            drawCircle(
                color = thumbColor,
                radius = thumbRadius.dp.toPx(),
                center = Offset(thumbX, centerY),
            )
        }
    }
}
