# Audiooo

Audiooo is a native Android music player for **music stored locally on the device**. It is built with
Kotlin and Jetpack Compose and works completely offline: no streaming, no accounts, no servers, no ads,
no tracking.

Phase 1 delivered the foundation (theme, navigation, placeholder screens). Phase 2 delivered the
player itself: library scanning, background playback, favorites and playlists. **Phase 3 adds the
browsing and listening experience**: albums, artists, a reorderable queue and a device equalizer.

## What works now

* **Library scan** — audio files are read from `MediaStore`, cached in Room, and kept in sync without
  losing favorites or play counts. Tracks can be searched by title, artist or album and filtered to
  favorites.
* **Playback** — Media3 ExoPlayer behind a `MediaSessionService`, so music keeps playing with the app
  in the background and through the system notification, lock screen, Bluetooth and Android Auto.
* **Queue controls** — play, pause, next, previous, seek, shuffle and repeat (off / all / one).
* **Now Playing** — large artwork with an ambient glow sampled from the cover itself, title block,
  seek bar, transport controls, favorite toggle, and equalizer and queue shortcuts as quiet pills.
* **Mini player** — appears above the bottom bar whenever a track is loaded.
* **Albums** — every album on the device, sorted alphabetically, with artwork, artist and track count.
  Tapping a tile opens an album screen with the full track list, total running time and Play album.
* **Artists** — artists sorted alphabetically with album and track counts. The artist screen lists the
  artist's albums as a carousel plus every track, with Play artist.
* **Queue** — the full playback queue with the current track pinned on top and the upcoming tracks
  below. Long-press and drag to reorder, tap to jump, remove single tracks or clear the queue.
* **Equalizer** — 5-band device equalizer with presets and bass boost, controlled from the Now Playing
  screen. Effects are bound to the player's audio session; devices without system effects get an
  honest "equalizer unavailable" state instead of a broken screen.
* **Favorites** — stored in Room and surfaced on Home and in the Library filter.
* **Playlists** — create, delete, add tracks (from any track menu), remove tracks, play all.
* **Recently played** — Home lists the last tracks you played, newest first.
* **Artwork** — cover art is read on a background thread from the MediaStore album art provider and,
  when that has nothing, from the picture embedded in the audio file itself, so single tracks and
  hand-copied files show their own cover too. Results are cached in a byte-bounded `LruCache` and
  decoded at the size the tile is drawn at. Tracks without a picture get a deterministic green-grey
  gradient tile. No image library, no remote assets.

## Offline guarantees

* No `INTERNET` permission is declared; the merged manifest is verified to keep it that way.
* Media3 declares `ACCESS_NETWORK_STATE` for streaming data sources; Audiooo strips it with
  `tools:node="remove"` because only local files are ever played.
* No remote images, fonts or other resources; icons are `ImageVector`s defined in code.
* No analytics, crash reporting or advertising SDKs.

Permissions that are declared:

| Permission | Why |
| --- | --- |
| `READ_MEDIA_AUDIO` (API 33+) / `READ_EXTERNAL_STORAGE` (≤ 32) | Read audio files already on the device |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Keep playback running in the background |
| `POST_NOTIFICATIONS` | Show the media notification on Android 13+ |
| `WAKE_LOCK` (from Media3) | Keep the CPU awake while playing |

Verify the permissions of a built APK:

```bash
$ANDROID_HOME/build-tools/37.0.0/aapt2 dump permissions app/build/outputs/apk/debug/app-debug.apk
```

## Requirements

| Tool | Version used |
| --- | --- |
| JDK | 21 (17+ required by AGP 9) |
| Android SDK platform | `android-37.1` (compileSdk 37 + compileSdkMinor 1) |
| Build tools | 37.0.0 |
| Gradle | 9.9.4 (via wrapper) |
| Android Gradle Plugin | 9.5.3 |

## Setup

1. Install a JDK (17 or newer) and the Android SDK with platform 37.1 and build tools 37.0.0:

   ```bash
   sdkmanager --install "platform-tools" "platforms;android-37.1" "build-tools;37.0.0"
   ```

2. Point Gradle at the SDK, either with `ANDROID_HOME` or with a `local.properties` file:

   ```properties
   sdk.dir=/path/to/android-sdk
   ```

3. Build:

   ```bash
   ./gradlew :app:assembleDebug        # debug APK
   ./gradlew :app:assembleRelease      # minified, shrunk release APK
   ./gradlew :app:testDebugUnitTest    # JVM tests (Room, Compose UI, screenshots)
   ./gradlew :app:lintDebug            # Android lint
   ```

The project also opens directly in Android Studio (AGP 9 support required).

## Dependencies

Versions are declared in `gradle/libs.versions.toml`.

| Dependency | Version | Purpose |
| --- | --- | --- |
| Android Gradle Plugin | 9.5.3 | Build |
| Kotlin (KGP) | 2.3.21 | Language |
| KSP | 2.3.15 | Annotation processing (Room) |
| Compose BOM | 2026.12.00 | Compose library versions |
| `androidx.core:core-ktx` | 1.19.1 | Core Kotlin extensions |
| `androidx.activity:activity-compose` | 1.13.0 | Compose host activity |
| `androidx.lifecycle:lifecycle-*` | 2.11.1 | Lifecycle, ViewModel, `collectAsStateWithLifecycle` |
| `androidx.navigation:navigation-compose` | 2.10.2 | Navigation |
| `androidx.compose.material3:material3` | via BOM | Material 3 components |
| `androidx.media3:media3-exoplayer` | 1.11.1 | Local audio playback |
| `androidx.media3:media3-session` | 1.11.1 | `MediaSessionService` + `MediaController` |
| `androidx.room:room-runtime`, `room-ktx` | 2.8.5 | Local database for tracks, favorites, playlists |
| JUnit 4 / Robolectric / Compose UI test | 4.13.2 / 4.18.1 / BOM | JVM tests only |

Kotlin is pinned to 2.3.21 because that is the newest Kotlin release supported by the current stable
KSP, which Room requires. AGP 9 compiles Kotlin itself, so the `org.jetbrains.kotlin.android` plugin is
intentionally absent.

## Architecture

```
app/src/main/java/com/audiooo/player/
├── AudioooApplication.kt        # Creates the AppContainer
├── MainActivity.kt              # Entry point, edge-to-edge, permission gate
├── di/AppContainer.kt           # Manual dependency graph (db, repository, playback)
├── data/
│   ├── model/                   # Track, Album, Artist, Playlist
│   ├── library/MediaStoreScanner.kt   # Reads local audio metadata
│   ├── database/                # Room entities, DAOs, AudioooDatabase
│   └── repository/MusicRepository.kt  # Single source of truth for the library
├── playback/
│   ├── PlaybackService.kt       # MediaSessionService + ExoPlayer + equalizer session commands
│   ├── PlayerConnection.kt      # MediaController wrapper exposing StateFlow
│   ├── PlaybackUiState.kt       # UI-facing playback snapshot
│   ├── QueueState.kt            # Immutable queue snapshot with pure reorder helpers
│   ├── MediaItems.kt            # Track <-> MediaItem mapping
│   └── equalizer/               # EqualizerEffect/BassBoostEffect, controller, state, protocol
└── ui/
    ├── AudioooApp.kt            # Scaffold, mini player, bottom bar, nav host
    ├── theme/                   # Colors, typography, shapes, Material 3 theme
    ├── navigation/              # Destinations, bottom navigation, NavHost, routes
    ├── components/              # Design-system components, artwork, permission gate
    ├── viewmodel/               # Home, Library, Album/Artist detail, Playlists, NowPlaying, Queue, Equalizer
    └── screens/                 # Home, Library, Album, Artist, Playlists, NowPlaying, Queue, Equalizer
```

Data flow: `MediaStore` → `MediaStoreScanner` → `MusicRepository` (Room) → `Flow` → `ViewModel` →
stateless screen. Playback commands go `ViewModel` → `PlayerConnection` → `MediaController` →
`PlaybackService` (ExoPlayer), and player events come back as `PlaybackUiState` and `QueueState`.

The equalizer runs inside the playback service because Android audio effects need the player's audio
session id. The UI talks to it through Media3 custom session commands (`EqualizerProtocol`), so the
service stays the single owner of audio state and the UI keeps no platform effect handles.

Library sync preserves user data: new files are inserted, changed metadata is updated, deleted files
are removed, and favorites, play counts and playlists survive every scan.

## Design system

The UI follows an "Obsidian + Minimal Premium" direction: near-black canvas, one accent, generous
spacing, and hierarchy carried by type weight and size rather than borders and gradients.

| Token | Value | Use |
| --- | --- | --- |
| `ObsidianBlack` | `#000000` | The only background colour (AMOLED) |
| `ObsidianSurface` | `#101010` | Cards, search field, mini player |
| `ObsidianSurfaceSecondary` | `#151515` | Nested surfaces, segmented control |
| `ObsidianSurfaceElevated` | `#1A1A1A` | Raised elements |
| `ObsidianBorder` | `#262626` | Hairlines and dividers |
| `ObsidianTextPrimary` | `#FFFFFF` | Titles, track names |
| `ObsidianTextSecondary` | `#9A9A9A` | Artists, metadata, labels |
| `ObsidianTextMuted` | `#6B6B6B` | Non-essential hints |
| `Accent` | `#21C987` | Playing state, primary action, active filter |
| `AccentContainer` | `#102A20` | Tinted chip / active row background |

Rules the screens follow:

* One dominant accent moment per screen. Everything else is white, grey, or surface.
* Type scale: `displaySmall` greeting, `headlineMedium` screen titles, `titleMedium` section
  headers, `titleSmall` row titles, `bodySmall` secondary lines.
* Spacing comes from `AudioooSpacing` (2/4/8/12/16/20/24/32 dp) and `AudioooDimens` (row heights,
  artwork sizes, control sizes). No arbitrary padding values in screens.
* Shapes: 8 dp small controls, 10 dp chips and buttons, 12-16 dp artwork, 18 dp cards.
* Motion is limited to short fades, `animateColorAsState` on press/selection and on the player glow,
  and a scale-down on the play button. No continuous or decorative animation.
* The theme is dark-only by design: `AudioooTheme` never follows the system light theme.
* Artwork without embedded images gets a deterministic, very low-saturation green-grey gradient with a
  soft corner highlight, so the grid still looks composed without faking cover art.

### Component library

`ui/components` holds the shared vocabulary: `AudioooTopBar`, `AudioooScreenTitle`,
`AudioooSectionHeader`, `AudioooSearchBar`, `AudioooSegmentedTab`, `AudioooFilterChip`,
`AudioooPrimaryButton`, `AudioooSecondaryButton`, `AudioooIconButton`, `AudioooTrackRow`,
`AudioooArtistRow`, `AudioooAlbumCard`, `AudioooArtworkTile`, `AudioooDetailHero`,
`AudioooEmptyState`, `AudioooInlineNote`, `AudioooSlider`, `AudioooMiniPlayer`,
`AudioooPlaybackControls`, `AlbumArtwork`, plus the icon set in `AudioooIcons`.

## Tests

All tests run on the JVM; no emulator is required.

| Test | Covers |
| --- | --- |
| `MusicRepositoryTest` (6) | favorites, playlist ordering and de-duplication, remove/delete semantics, recently played order |
| `AlbumArtistRepositoryTest` (6) | album grouping and alphabetical order, track numbering, artist aggregation, artist/album filtering |
| `QueueStateTest` (11) | reorder/remove/clear maths, current-track tracking, `MediaItem` round trip |
| `QueueDragStateTest` (8) | drag distance to slot maths, edge clamping, commit and cancel |
| `EqualizerControllerTest` (9) | unsupported-device fallback, enable, clamping, presets, bass boost, release |
| `AudioooAppTest` (2) | start destination and bottom-bar navigation |
| `AudioooScreenshotTest` (1) | app shell screenshots (empty library) |
| `ScreenScreenshotTest` (13) | populated Home, Library (songs/albums/artists), Album, Artist, Queue, Equalizer, Playlists, Playlist detail, Now Playing, mini player |
| `ArtworkLoaderTest` (4) | embedded-picture decode sizing, sample-size halving, artwork accent clamping and the black-cover fallback |
| `GreetingTest` (4) | time-of-day greeting buckets |

Screenshots are written to `app/build/screenshots/` and are useful for reviewing layout changes.
`TestAudioooApplication` disables the media session connection because Robolectric cannot host the
real playback service.

## Verification report

Performed in this environment (Debian 13, JDK 21, no emulator available):

```
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
BUILD SUCCESSFUL
64 tests, 0 failures
0 lint errors (1 informational "newer plugin available" warning)
no INTERNET permission in the merged manifest
```

Version: `1.4.0` (`versionCode` 6).

Artifacts:

* `app/build/outputs/apk/debug/app-debug.apk`
* `app/build/outputs/apk/release/app-release-unsigned.apk` (minified and resource-shrunk; sign it
  with your own keystore before distribution)

## Next phase ideas

* Sleep timer and playback speed.
* MediaStore `ContentObserver` so new files appear without a manual refresh.
* Sorting options for albums and artists (recently added, most played).
* Widget and quick settings tile.
