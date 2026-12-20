package com.audiooo.player.ui.screens.collection

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import com.audiooo.player.R
import com.audiooo.player.ui.components.AudioooIcons

/** Library subsets that open as their own list screen. */
enum class CollectionKind(
    val routeKey: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val emptyRes: Int,
    val icon: ImageVector,
) {
    Favorites(
        routeKey = "favorites",
        titleRes = R.string.collection_favorites_title,
        emptyRes = R.string.collection_empty_favorites,
        icon = AudioooIcons.Favorite,
    ),
    Recent(
        routeKey = "recent",
        titleRes = R.string.collection_recent_title,
        emptyRes = R.string.collection_empty_recent,
        icon = AudioooIcons.History,
    ),
    Downloads(
        routeKey = "downloads",
        titleRes = R.string.collection_downloads_title,
        emptyRes = R.string.collection_empty_downloads,
        icon = AudioooIcons.Download,
    ),
    ;

    companion object {
        fun fromRouteKey(value: String?): CollectionKind? =
            entries.firstOrNull { it.routeKey == value }
    }
}
