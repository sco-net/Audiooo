package com.audiooo.player.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.audiooo.player.R
import com.audiooo.player.ui.components.AudioooIcons
import com.audiooo.player.ui.components.AudioooSectionHeader
import com.audiooo.player.ui.components.AudioooTopBar
import com.audiooo.player.ui.theme.AudioooSpacing
import com.audiooo.player.ui.theme.AudioooTheme
import com.audiooo.player.ui.viewmodel.SettingsUiState
import com.audiooo.player.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenDownloads: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        state = state,
        versionName = rememberVersionName(),
        onBack = onBack,
        onRescan = viewModel::rescan,
        onOpenEqualizer = onOpenEqualizer,
        onOpenDownloads = onOpenDownloads,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    versionName: String,
    onBack: () -> Unit,
    onRescan: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenDownloads: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = AudioooSpacing.screenHorizontal,
            end = AudioooSpacing.screenHorizontal,
            top = AudioooSpacing.sm,
            bottom = AudioooSpacing.xxxl,
        ),
        verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xs),
    ) {
        item(key = "top-bar") {
            AudioooTopBar(
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.settings_subtitle),
                onBack = onBack,
                backDescription = stringResource(R.string.action_back),
            )
        }

        item(key = "library-title") {
            AudioooSectionHeader(
                title = stringResource(R.string.settings_library),
                modifier = Modifier.padding(top = AudioooSpacing.lg),
            )
        }
        item(key = "rescan") {
            SettingsRow(
                icon = AudioooIcons.Refresh,
                title = stringResource(R.string.settings_rescan),
                subtitle = if (state.isScanning) {
                    stringResource(R.string.settings_scanning)
                } else {
                    librarySummary(state)
                },
                onClick = onRescan,
                showChevron = false,
                trailing = if (state.isScanning) {
                    {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    null
                },
            )
        }
        item(key = "equalizer") {
            SettingsRow(
                icon = AudioooIcons.Equalizer,
                title = stringResource(R.string.settings_equalizer),
                subtitle = stringResource(R.string.settings_equalizer_subtitle),
                onClick = onOpenEqualizer,
            )
        }

        item(key = "storage-title") {
            AudioooSectionHeader(
                title = stringResource(R.string.settings_storage),
                modifier = Modifier.padding(top = AudioooSpacing.lg),
            )
        }
        item(key = "downloads") {
            SettingsRow(
                icon = AudioooIcons.Download,
                title = stringResource(R.string.settings_downloads),
                subtitle = pluralStringResource(
                    R.plurals.song_count,
                    state.downloadsCount,
                    state.downloadsCount,
                ),
                onClick = onOpenDownloads,
            )
        }

        item(key = "privacy-title") {
            AudioooSectionHeader(
                title = stringResource(R.string.settings_privacy),
                modifier = Modifier.padding(top = AudioooSpacing.lg),
            )
        }
        item(key = "privacy") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(AudioooSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AudioooSpacing.xs),
            ) {
                Text(
                    text = stringResource(R.string.settings_offline_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.settings_offline_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "about-title") {
            AudioooSectionHeader(
                title = stringResource(R.string.settings_about),
                modifier = Modifier.padding(top = AudioooSpacing.lg),
            )
        }
        item(key = "version") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AudioooSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.settings_version, versionName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun librarySummary(state: SettingsUiState): String {
    val songs = pluralStringResource(R.plurals.song_count, state.trackCount, state.trackCount)
    val albums = pluralStringResource(R.plurals.album_count, state.albumCount, state.albumCount)
    return "$songs · $albums"
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showChevron: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = AudioooSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AudioooSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        when {
            trailing != null -> trailing()
            showChevron -> Icon(
                imageVector = AudioooIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun rememberVersionName(): String {
    val context = LocalContext.current
    return remember(context) { context.versionName() }
}

@Suppress("DEPRECATION")
private fun Context.versionName(): String =
    runCatching { packageManager.getPackageInfo(packageName, 0).versionName }
        .getOrNull()
        .orEmpty()

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 800)
@Composable
private fun SettingsScreenPreview() {
    AudioooTheme {
        SettingsScreen(
            state = SettingsUiState(trackCount = 128, albumCount = 14, downloadsCount = 6),
            versionName = "1.4.0",
            onBack = {},
            onRescan = {},
            onOpenEqualizer = {},
            onOpenDownloads = {},
        )
    }
}
