# VELA TV

**VELA TV** is a native Android TV / Google TV media center featuring a dark frosted-glass design system, D-pad remote-first navigation, Stremio-compatible manifest add-on support, local multi-profile libraries, and built-in **AndroidX Media3 ExoPlayer** playback.

> VELA TV is a client-only application. It does not host, upload, distribute, or bundle copyrighted media or unauthorized third-party add-ons.

---

## Features

- **Frosted-Glass Android TV UI** — Deep midnight canvas (`#090D15`), translucent `#1A2739` glass surfaces, subtle specular borders, customizable accent colors (`#75DED2` / `#8CA8FF`), smooth D-pad focus scaling, and local `Space Grotesk` + `Plus Jakarta Sans` + `JetBrains Mono` typography.
- **4-Step First-Launch Onboarding** — Welcome screen, Essential vs. Advanced experience modes, local viewer profiles with optional PIN protection, and manifest URL setup.
- **Stremio-Compatible Add-on Protocol** — Full HTTP JSON support for `manifest.json`, `/catalog`, `/meta`, `/stream`, and `/subtitles`, including configured path/query URLs, resource objects, `idPrefixes`, pagination (`skip`), genre/sort filters, and priority ordering.
- **Dynamic Home, Search & Discover** — Auto-rotating cinematic Hero banner, Continue Watching row, live catalog rows generated solely from installed add-ons, debounced progressive search with optional voice search, and adaptive Discover filters.
- **Built-in Media3 Player** — Real HLS, DASH, and HTTP(S) playback with frosted-glass controls, remote media-key mapping, external add-on subtitle sideloading, audio track selection, speed & aspect ratio controls, stream switching, episode navigation, and automatic progress persistence.
- **Per-Profile Library & Settings** — Room-backed Watchlist, Favorites, Watched, Watch History, Custom Collections, and DataStore-backed Appearance, Layout, Playback, Subtitle, and Advanced Diagnostics settings.

---

## Project Structure

```text
app/src/main/java/
├── com/example/MainActivity.kt              # Single-activity TV entry point
└── com/velamedia/tv/
    ├── app/VelaApplication.kt               # Dependency container & Coil cache
    ├── core/
    │   ├── models/                          # Add-on, media, library & settings models
    │   ├── network/                         # Stremio protocol parser & OkHttp client
    │   ├── storage/                         # Room entities, DAOs, DB & DataStore
    │   └── theme/                           # Frosted-glass tokens & typography
    ├── data/
    │   ├── addons/                          # Add-on install/refresh/priority repo
    │   ├── catalog/                         # Dynamic rows, discover, search, meta, streams
    │   ├── library/                         # Watchlist, progress, collections, history
    │   └── profiles/                        # Multi-profile CRUD & hashed PINs
    └── ui/
        ├── components/                      # GlassPanel, GlassCard, GlassNavigationRail, etc.
        ├── onboarding/                      # 4-step first-launch experience
        ├── home/                            # Hero banner & dynamic catalog rows
        ├── search/                          # Debounced search & voice input
        ├── discover/                        # Filterable paginated catalog browser
        ├── details/                         # Immersive metadata & episode browser
        ├── streams/                         # Multi-addon stream selector
        ├── player/                          # AndroidX Media3 ExoPlayer & overlays
        ├── library/                         # Personal library & custom collections
        ├── addons/                          # Manifest installer & manager
        └── settings/                        # Complete persistent settings
```

---

## Automatic APK Builds with GitHub Actions

This repository includes `.github/workflows/android-tv-build.yml`, which automatically builds an installable Android TV APK on every push to `main`, `master`, or `develop`, on pull requests, and on manual trigger.

### How to get your APK (no coding required)

1. **Connect Google AI Studio to GitHub** and push/sync this project to a GitHub repository.
2. Open your repository on GitHub and click the **Actions** tab.
3. Select the **Android TV APK Build** workflow run (or click **Run workflow** to trigger it manually).
4. Once it completes with a green checkmark, scroll down to **Artifacts** and download **`VELA-TV-AndroidTV-APK`**.
5. Unzip the downloaded file to find the `.apk`, transfer it to your Google TV / Android TV device (or install via a file manager / sideload tool), and launch **VELA TV** from your TV apps row.

### Optional: Signed Release APKs

To automatically build signed release APKs in GitHub Actions, add these **Repository Secrets** in GitHub (**Settings → Secrets and variables → Actions**):

| Secret Name | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded contents of your `.jks` keystore (`upload` alias) |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_PASSWORD` | Key password for the `upload` alias |

When those secrets are present, GitHub Actions uploads **`VELA-TV-AndroidTV-Release-APK`**. Pushing a version tag (for example `v1.0.0`) automatically publishes the signed APK to **GitHub Releases**.

Debug APK builds always succeed even when release secrets are not configured.

---

## Building Locally

Requirements: **JDK 21+**, **Android Studio**, and Android SDK matching `compileSdk = 37` (`minSdk = 24`).

```bash
./gradlew --no-daemon clean :app:assembleDebug
```

The output APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```
