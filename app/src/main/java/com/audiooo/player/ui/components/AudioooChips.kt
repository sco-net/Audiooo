package com.audiooo.player.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.Accent
import com.audiooo.player.ui.theme.AccentContainer

/** Segmented control used for the Library tabs. */
@Composable
fun AudioooSegmentedTabs(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small,
            )
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** One segment of [AudioooSegmentedTabs]. */
@Composable
fun RowScope.AudioooSegmentedTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        },
        animationSpec = tween(160),
        label = "segmentBackground",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onBackground
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(160),
        label = "segmentLabel",
    )
    Row(
        modifier = Modifier
            .weight(1f)
            .height(34.dp)
            .background(color = background, shape = MaterialTheme.shapes.extraSmall)
            .clickable(onClick = onClick)
            .semantics { role = Role.Tab },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = labelColor,
        )
    }
}

/** Quiet pill filter. Accent tint marks the active filter. */
@Composable
fun AudioooFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val background by animateColorAsState(
        targetValue = when {
            selected -> AccentContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(160),
        label = "chipBackground",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 1.dp else 0.dp,
        animationSpec = tween(160),
        label = "chipBorder",
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            selected -> Accent
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(160),
        label = "chipLabel",
    )
    Row(
        modifier = modifier
            .height(32.dp)
            .background(color = background, shape = MaterialTheme.shapes.small)
            .border(
                width = borderWidth,
                color = if (selected) Accent.copy(alpha = 0.4f) else androidx.compose.ui.graphics.Color.Transparent,
                shape = MaterialTheme.shapes.small,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = AudioooSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = labelColor,
        )
    }
}
