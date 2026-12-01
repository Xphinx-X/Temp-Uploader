# AGENTS.md — Temp-Uploader

## Build command

```
JAVA_HOME=/path/to/jbr-21.0.11 ANDROID_HOME=~/Android/Sdk ./gradlew assembleRelease
```

Always set `JAVA_HOME` and `ANDROID_HOME` explicitly — the Gradle wrapper won't find them otherwise. Use `--console=plain` for progressive output.

## Signing

Release builds use the debug keystore at `~/.android/debug.keystore` (password: `android`, alias: `androiddebugkey`). No production signing is configured.

## Tech stack (locked)

| Component | Version |
|---|---|
| Gradle | 9.4.1 |
| AGP | 9.2.1 |
| Kotlin | 2.2.10 |
| KSP | 2.3.5 |
| compose-bom | 2025.02.00 |
| material3 | 1.5.0-alpha26 |
| Hilt | 2.59.1 |
| Room | 2.7.0 |
| Ktor | 3.0.3 |
| compileSdk | 37 |
| targetSdk | 36 |
| minSdk | 26 |

Do not downgrade these without verifying compatibility. AGP 9.x requires Gradle 9.x and Hilt 2.59+.

## Architecture: MVI

- **Events**: sealed interfaces (`HomeEvent`, `HistoryEvent`)
- **UiState**: immutable data classes in `*UiState.kt`
- **ViewModel**: `StateFlow<UiState>`, events via `onEvent()`, state via `_state.update {}`
- **Screens**: collect with `collectAsStateWithLifecycle()`, dispatch events to ViewModel

## Key packages

| Path | Purpose |
|---|---|
| `di/NetworkModule.kt` | Ktor client, Room DB, uploader map (Hilt) |
| `data/remote/*Uploader.kt` | 6 upload service implementations |
| `data/local/AppDatabase.kt` | Room DB v2 (migration 1→2 for mimeType) |
| `data/preferences/ThemePreferences.kt` | Theme preferences (ThemeMode, FontOption, dynamicColor, expressiveColors) via DataStore |
| `domain/model/Host.kt` | 6-host enum: GOFILE, BUZZHEAVIER, CATBOX, TMPFILES, WAIFUVAULT, TEMPSH |
| `presentation/ui/components/AppNavigation.kt` | Floating toolbar nav + animated transitions + broadcast pill overlay |
| `presentation/ui/settings/SettingsScreen.kt` | Settings screen with Categories (Appearance, Providers) |
| `presentation/ui/settings/AppearanceScreen.kt` | Theme selector, Font selector, Dynamic Color, Expressive Color Set |
| `presentation/ui/providers/ProvidersScreen.kt` | Expandable cards showing file host details (limits, expiry, etc.) |
| `presentation/ui/theme/Theme.kt` | `MaterialExpressiveTheme` + `MotionScheme.expressive()` + expressive colors |

## Gotchas

- **No tests exist.** Zero unit or instrumented tests.
- **Streaming uploads**: uploads stream from the content URI through `domain/model/UploadSource.kt` (`UriUploadSource` opens a fresh `InputStream` per host). Never add a `readBytes()` path — that caused OOM crashes on files over ~100 MB.
- **Upload progress**: each uploader calls `trackUploadProgress(onProgress)` (Ktor `onUpload`), which reports real 0–100% progress. It requires a known part size; `appendFilePart(source)` supplies it via `ChannelProvider`.
- **Tmpfiles filename rules**: `appendFilePart(..., asciiOnlyName = true)` is used for Tmpfiles. Its API returns `422 Invalid file extension.` for names with non-ASCII/invisible characters, full-width punctuation, no extension, or an extension longer than 5 chars. `safeUploadFileName()` sanitises accordingly and falls back to a MIME-derived extension. Other hosts keep the original Unicode name.
- **Sequential multi-host upload**: Uploads iterate one host at a time, not parallel.
- **Ktor `expectSuccess = false`**: HTTP errors don't throw; each uploader must check response manually.
- **AGP 9.x quirks**: No `kotlinOptions` block (removed), `kotlin-android` plugin conflicts with `compose-compiler` — only use `compose-compiler` plugin.
- **Hilt 2.59+ required** for AGP 9.x support. 2.53.x will crash with "Android BaseExtension not found."
- **Experimental M3 APIs**: `HorizontalFloatingToolbar`, `ShortNavigationBarItem` are alpha — may break on Compose updates.
- **No `README.md`** in project root.
- **Broadcast pill**: standalone overlay (outside toolbar Box), `AnimatedVisibility` with `fadeIn(tween(150))`/`fadeOut(tween(150))`, separate `displayedMessage` state persists text during exit animation. `bottom=38.dp`, `height=64.dp`, `padding(horizontal=102.dp)`, `bodyMedium` + `FontWeight.ExtraBold`. Shows for 1 second.
- **Copy notification "Copied"/"Copied All"** shown via broadcast pill overlay with conditional width.

## Coding conventions

- MVI: UiState in ViewModel, `collectAsStateWithLifecycle`, LazyColumn keys
- Material Expressive: `MaterialExpressiveTheme`, `MotionScheme.expressive()`, `ElevatedCard`, `FilledTonalButton`
- Nunito font via Google Fonts provider (see `Type.kt`, `font_certs.xml`)
- String routes for navigation (not `@Serializable` data objects — they break `NavDestination.route` comparison)
- Floating toolbar nav placed in content area (not Scaffold `bottomBar` slot) to avoid container background

## Commit policy

- **NEVER commit unless the user explicitly says "okay" or "commit"**
- Always wait for user confirmation before running `git commit`
- User will say "okay now commit" or similar when ready

## Known issues & fixes

### Toggle grouping (Appearance settings)
**Error**: Toggles appear as separate cards instead of one continuous group.
**Fix**: Follow Zenith's pattern exactly:
- First item: `RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp)`
- Middle items: `RoundedCornerShape(8.dp)`
- Last item: `RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp)`
- Use `Spacer(modifier = Modifier.height(4.dp))` between each item
- Do NOT use `0.dp` corners — the `8dp` corners with `4dp` spacer create the seamless visual effect
