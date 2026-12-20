package com.audiooo.player.ui.screens.equalizer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.playback.equalizer.EqualizerBand
import com.audiooo.player.playback.equalizer.EqualizerState
import com.audiooo.player.ui.components.AudioooEmptyState
import com.audiooo.player.ui.components.AudioooFilterChip
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooSectionHeader
import com.audiooo.player.ui.components.AudioooSlider
import com.audiooo.player.ui.components.AudioooTopBar
import com.audiooo.player.ui.components.AudioooSecondaryButton
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.util.formatDecibels
import com.audiooo.player.ui.util.formatFrequency
import com.audiooo.player.ui.viewmodel.EqualizerViewModel

@Composable
fun EqualizerRoute(
    onBack: () -> Unit,
    viewModel: EqualizerViewModel = viewModel(factory = EqualizerViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    EqualizerScreen(
        state = state,
        onBack = onBack,
        onEnabledChange = viewModel::setEnabled,
        onBandChange = viewModel::setBandLevel,
        onPresetSelected = viewModel::setPreset,
        onBassChange = viewModel::setBassStrength,
        onRetry = viewModel::refresh,
    )
}

@Composable
fun EqualizerScreen(
    state: EqualizerState,
    onBack: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    onPresetSelected: (Int) -> Unit,
    onBassChange: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        AudioooTopBar(
            onBack = onBack,
            backDescription = stringResource(R.string.action_back),
            title = stringResource(R.string.equalizer_title),
            subtitle = stringResource(R.string.equalizer_subtitle),
            modifier = Modifier.padding(start = AudioooSpacing.xs, end = AudioooSpacing.sm),
        )

        if (!state.available) {
            Column(
                modifier = Modifier.padding(
                    horizontal = AudioooSpacing.screenHorizontal,
                    vertical = AudioooSpacing.sm,
                ),
                verticalArrangement = Arrangement.spacedBy(AudioooSpacing.lg),
            ) {
                AudioooEmptyState(
                    icon = AudioooIcons.Equalizer,
                    title = stringResource(R.string.equalizer_unavailable_title),
                    message = state.unavailableReason
                        ?: stringResource(R.string.equalizer_unavailable_body),
                )
                AudioooSecondaryButton(
                    text = stringResource(R.string.equalizer_retry),
                    onClick = onRetry,
                    fillWidth = true,
                )
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = AudioooSpacing.screenHorizontal,
                end = AudioooSpacing.screenHorizontal,
                top = AudioooSpacing.md,
                bottom = AudioooSpacing.xxxl,
            ),
            verticalArrangement = Arrangement.spacedBy(AudioooSpacing.lg),
        ) {
            item(key = "enabled") {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AudioooSpacing.lg, vertical = AudioooSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.equalizer_enable),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = stringResource(
                                    if (state.enabled) {
                                        R.string.equalizer_on
                                    } else {
                                        R.string.equalizer_off
                                    },
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.enabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        Switch(
                            checked = state.enabled,
                            onCheckedChange = onEnabledChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                            ),
                        )
                    }
                }
            }

            if (state.presets.isNotEmpty()) {
                item(key = "presets") {
                    Column(verticalArrangement = Arrangement.spacedBy(AudioooSpacing.sm)) {
                        AudioooSectionHeader(
                            title = stringResource(R.string.equalizer_presets),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.sm)) {
                            state.presets.forEachIndexed { index, preset ->
                                AudioooFilterChip(
                                    label = preset,
                                    selected = state.currentPreset == index,
                                    onClick = { onPresetSelected(index) },
                                    enabled = state.enabled,
                                )
                            }
                        }
                        if (state.currentPreset == EqualizerState.NO_PRESET) {
                            Text(
                                text = stringResource(R.string.equalizer_custom),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item(key = "bands-header") {
                AudioooSectionHeader(title = stringResource(R.string.equalizer_bands))
            }

            state.bands.forEach { band ->
                item(key = "band-${band.index}") {
                    BandSlider(
                        band = band,
                        range = state.levelRangeMb.takeIf { it.first != 0 || it.last != 0 }
                            ?: DEFAULT_LEVEL_RANGE,
                        enabled = state.enabled,
                        onCommit = { level -> onBandChange(band.index, level) },
                    )
                }
            }

            if (state.bassBoostSupported) {
                item(key = "bass") {
                    BassSlider(
                        strength = state.bassBoostStrength,
                        enabled = state.enabled,
                        onCommit = onBassChange,
                    )
                }
            }

            if (!state.enabled) {
                item(key = "hint") {
                    Text(
                        text = stringResource(R.string.equalizer_disabled_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun BandSlider(
    band: EqualizerBand,
    range: IntRange,
    enabled: Boolean,
    onCommit: (Int) -> Unit,
) {
    var level by remember(band.index, band.levelMb) { mutableIntStateOf(band.levelMb) }

    Column(verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xxs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatFrequency(band.frequencyHz),
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.width(64.dp),
            )
            AudioooSlider(
                value = level.toFloat(),
                onValueChange = { level = it.toInt() },
                valueRange = range.first.toFloat()..range.last.toFloat(),
                onValueChangeFinished = { onCommit(level) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formatDecibels(level),
                style = MaterialTheme.typography.labelMedium,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
                textAlign = TextAlign.End,
                modifier = Modifier.width(58.dp),
            )
        }
    }
}

@Composable
private fun BassSlider(
    strength: Int,
    enabled: Boolean,
    onCommit: (Int) -> Unit,
) {
    var value by remember(strength) { mutableIntStateOf(strength) }

    Column(verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xs)) {
        AudioooSectionHeader(title = stringResource(R.string.equalizer_bass))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AudioooSlider(
                value = value.toFloat(),
                onValueChange = { value = it.toInt() },
                valueRange = 0f..EqualizerState.MAX_BASS_STRENGTH.toFloat(),
                onValueChangeFinished = { onCommit(value) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${value / 10}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .padding(start = AudioooSpacing.md)
                    .width(42.dp),
            )
        }
    }
}

private val DEFAULT_LEVEL_RANGE = -1500..1500

@Preview(showBackground = true, backgroundColor = 0xFF080A09)
@Composable
private fun EqualizerScreenPreview() {
    AudioooTheme {
        EqualizerScreen(
            state = EqualizerState(
                available = true,
                enabled = true,
                bands = listOf(
                    EqualizerBand(0, 60, 300),
                    EqualizerBand(1, 230, 100),
                    EqualizerBand(2, 910, 0),
                    EqualizerBand(3, 3600, -100),
                    EqualizerBand(4, 14000, 200),
                ),
                levelRangeMb = -1500..1500,
                presets = listOf("Normal", "Bass", "Vocal"),
                currentPreset = 1,
                bassBoostSupported = true,
                bassBoostStrength = 400,
            ),
            onBack = {},
            onEnabledChange = {},
            onBandChange = { _, _ -> },
            onPresetSelected = {},
            onBassChange = {},
            onRetry = {},
        )
    }
}
