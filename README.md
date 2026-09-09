# Tempload

A fast, anonymous file uploader for Android that supports multiple free file hosting services simultaneously.

## Screenshots

| Home | History | Appearance |
|:---:|:---:|:---:|
| ![Home](assets/screenshots/HomePage.jpg) | ![History](assets/screenshots/HistoryPage.jpg) | ![Appearance](assets/screenshots/AppearancePage.jpg) |

## Features

- **Multi-host upload** — Upload files to multiple services at once
- **7 file hosts supported:**
  - Gofile
  - Buzzheavier
  - Catbox
  - Tmpfiles
  - WaifuVault
  - Temp.sh
  - VikingFile
- **Material Expressive UI** — Modern design, animated transitions, and floating navigation
- **AMOLED mode** — Pure black background with elevated card surfaces
- **Dynamic Color** — Android 12+ wallpaper-based theming
- **Expressive Colors** — Enhanced container contrast for better visibility
- **Upload history** — Track all your uploads with copy-to-clipboard support
- **No registration required** — Fully anonymous uploads

## Tech Stack

| Component | Version |
|---|---|
| Kotlin | 2.2.10 |
| Jetpack Compose | BOM 2025.02.00 |
| Material 3 | 1.5.0-alpha26 |
| Hilt | 2.59.1 |
| Room | 2.7.0 |
| Ktor | 3.0.3 |
| Gradle | 9.4.1 |
| AGP | 9.2.1 |

## Build

```bash
JAVA_HOME=/path/to/jbr-21.0.11 ANDROID_HOME=~/Android/Sdk ./gradlew assembleRelease
```

## Signing

Release builds use the debug keystore. No production signing is configured.

## Project Structure

```
app/src/main/kotlin/com/tempuploader/
├── data/
│   ├── local/          # Room database
│   ├── preferences/    # Theme preferences (DataStore)
│   └── remote/         # Upload service implementations
├── di/                 # Hilt dependency injection
├── domain/
│   └── model/          # Host enum, data models
└── presentation/
    └── ui/
        ├── components/ # Navigation, broadcast pill
        ├── history/    # Upload history screen
        ├── home/       # Main upload screen
        ├── providers/  # File host details
        ├── settings/   # Appearance settings
        └── theme/      # Material Expressive theme
```

---

**Note:** This Project is Created by the Help/Use of AI.
