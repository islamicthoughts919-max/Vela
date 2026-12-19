# VELA TV — Premium Frosted Glass Android TV Media Center

## Google AI Studio Master Build Prompt

**Platform:** Native Android TV / Google TV  
**Technology:** Kotlin, Jetpack Compose, AndroidX TV Material 3, Media3  
**Add-on compatibility:** Stremio-compatible manifest protocol  
**Build delivery:** GitHub Actions APK artifacts

---

## 1. Role and expectations

Act as a senior Android TV application architect, Kotlin engineer, Jetpack Compose TV specialist, media playback engineer and premium UI/UX designer.

Build a complete, functional, production-oriented native Android TV media application inspired by the functionality and user experience of Nuvio.

This is not a UI mockup, landing page, web application or static prototype. It must be a real Android application with working navigation, data models, source integration, media playback, persistent settings and a complete Gradle project.

The application must be designed primarily for Google TV and Android TV devices.

Use the Android platform option in Google AI Studio. Do not generate a React, Flutter, Expo, HTML or WebView application.

The application should have a premium dark frosted-glass visual identity that looks substantially more sophisticated than an ordinary streaming application.

Build the complete application, not just its first screen.

### Product identity

- Working application name: **VELA TV**
- Application package: `com.velamedia.tv`
- Category: Android TV media discovery and playback client.

Core concept:

Create a universal media center where users can install compatible add-ons through manifest URLs, discover movies and television shows, browse catalogs, search content, view detailed metadata, select available streams and watch content using a built-in media player.

The application must not host, upload, distribute or bundle copyrighted media. It must only work with sources and services added by the user or otherwise authorized for use.

Do not copy Nuvio's logo, branding, artwork or exact screen designs. Develop an original visual identity and implementation.

### Product priorities

1. Premium frosted-glass interface.
2. Excellent Android TV remote-control experience.
3. Functional manifest-based add-on architecture.
4. Real catalog and metadata integration.
5. Reliable built-in video playback.
6. Library and watch-progress management.
7. Good performance on ordinary Google TV hardware.
8. Complete settings and customization.
9. Maintainable project architecture.
10. Reliable GitHub-based APK generation.

---

## 2. Technology stack

Use a native Android development stack.

Required technologies:

- Kotlin.
- Jetpack Compose.
- AndroidX TV Material 3.
- AndroidX TV Foundation.
- Navigation Compose.
- AndroidX Media3 ExoPlayer.
- Kotlin Coroutines and Flow.
- Retrofit or Ktor for networking.
- Kotlin Serialization or Moshi for JSON.
- Coil for asynchronous image loading.
- Room for structured local storage.
- DataStore for preferences.
- Android ViewModel architecture.

Use current stable and mutually compatible dependency versions.

Use a clean, modular architecture with separation between:

- UI and presentation.
- Navigation.
- Data models.
- Repositories.
- Networking.
- Add-on protocol.
- Media playback.
- Local database.
- User preferences.
- Integrations.

Use StateFlow for application state and lifecycle-aware collection.

Do not put networking, database operations or playback business logic directly inside composable functions.

Use a single-activity architecture with well-organized application modules and packages.

Avoid unnecessary dependencies and experimental libraries unless genuinely required.

The project must remain compatible with Android Studio and standard Gradle builds.

---

## 3. Visual design system — frosted glass

This is one of the most important requirements.

Create an exceptional premium interface inspired by high-end translucent operating-system interfaces.

The overall design should feel like a combination of a premium smart-TV interface, modern streaming platform and sophisticated glassmorphism design system.

### Visual characteristics

Use:

- Deep charcoal and midnight-blue backgrounds.
- Translucent frosted-glass panels.
- Carefully controlled background blur.
- Subtle white glass borders.
- Soft ambient shadows.
- Layered depth.
- Elegant gradients.
- Smooth transitions.
- Premium typography.
- Large cinematic artwork.
- Restrained teal and cyan accent lighting.

Suggested palette:

| Token | Value |
|---|---|
| Background | `#090D15` |
| Secondary background | `#101725` |
| Primary glass surface | Translucent `#1A2739` |
| Glass border | White at approximately 12% opacity |
| Primary accent | `#75DED2` |
| Secondary accent | `#8CA8FF` |
| Primary text | `#F5F7FB` |
| Secondary text | `#9AA7B8` |

Treat these as design tokens rather than isolated values.

### Glass component design

Create reusable components:

- `GlassNavigationRail`
- `GlassPanel`
- `GlassCard`
- `GlassButton`
- `GlassDialog`
- `GlassSettingsPanel`
- `GlassPlayerControls`
- `GlassSearchField`
- `GlassToast`
- `GlassModalSheet`

Glass surfaces should have realistic translucency and depth.

Do not apply expensive blur to every component. Use background blur selectively on major surfaces, with a translucent solid-color fallback on weaker hardware.

Avoid excessive gradients, excessive glow, random floating objects and unnecessary decorative elements.

### Focus animations

Android TV focus states are extremely important.

Whenever the remote control focuses on an item:

- Slightly scale up the focused element.
- Add a refined accent border.
- Increase elevation subtly.
- Animate over approximately 150–220 milliseconds.
- Maintain a stable layout without neighboring cards jumping.
- Provide a clearly visible focus indicator.

Every interactive component must have:

- Default state.
- Focused state.
- Selected state.
- Pressed state.
- Disabled state.
- Loading state where appropriate.

All animations must remain smooth on regular Android TV hardware.

### Typography

Use premium, clean sans-serif typography.

Use large readable headings and sufficiently large labels for television viewing from a distance.

Do not use tiny text or overcrowded layouts.

Support 1280x720, 1920x1080 and 4K television resolutions.

---

## 4. Android TV application foundation

Build specifically for Android TV and Google TV.

Requirements:

- Landscape-first interface.
- Android TV launcher support.
- Proper TV application manifest.
- Leanback launcher category.
- TV banner artwork.
- High-resolution launcher icon.
- Touchscreen not required.
- D-pad navigation.
- Select/OK button support.
- Back button handling.
- Menu button handling where supported.
- Media remote key handling.
- Correct focus restoration after navigating back.
- Appropriate overscan-safe margins.

Implement the required `AndroidManifest.xml` declarations, including the Android TV launcher intent and Leanback hardware feature declarations.

The application must appear in the installed applications list on a Google TV device.

Do not create a mobile-style bottom navigation interface.

All major functionality must be reachable using a standard television remote.

---

## 5. First-launch experience

Create an elegant onboarding experience.

### Screen 1: Welcome

Display:

- Original VELA TV logo.
- Premium animated background.
- Short product description.
- Continue button.

### Screen 2: Experience mode

Offer two modes:

**Essential Mode**
- Simple navigation.
- Basic settings.
- Straightforward source installation.
- Recommended playback settings.

**Advanced Mode**
- Full settings.
- Detailed customization.
- Integration controls.
- Catalog management.
- Playback engine options where supported.

Essential Mode should be the default.

Users must be able to switch modes later without losing their settings or data.

### Screen 3: Profiles

Allow the user to:

- Create a profile.
- Rename a profile.
- Select a profile.
- Delete a profile with confirmation.
- Configure an optional profile PIN.

Store profiles locally.

Keep favorites, progress, watch history and settings associated with the correct profile.

### Screen 4: Add your first source

Explain that the application requires a compatible add-on or authorized media source.

Provide:

- Enter manifest URL.
- Install add-on.
- Validate add-on.
- View installation status.
- Continue without an add-on.

Do not require account sign-in to use basic local functionality.

---

## 6. Main navigation

Create a beautiful floating frosted-glass vertical navigation rail on the left side.

Navigation sections:

1. Home
2. Search
3. Discover
4. Library
5. Add-ons
6. Settings

The navigation rail should have:

- Original application logo.
- Icon and label combinations.
- Animated focus states.
- Active navigation indicator.
- Collapsed and expanded visual states where appropriate.

When navigating between screens, maintain the user's position and restore focus appropriately.

The content area should occupy the remaining television screen.

---

## 7. Home screen

The home screen is the application's primary experience.

It should look like a premium streaming service, with content dynamically supplied by the installed add-ons.

### Hero section

Create a cinematic featured-content area.

Display:

- Full-width backdrop image.
- Dark cinematic gradient overlay.
- Content title.
- Release year.
- Genre.
- Rating, when available.
- Short synopsis.
- Content type.
- Watch Now button.
- More Information button.
- Add to Library button.

Support rotating featured content when available.

Avoid hard-coded titles in the production implementation.

### Dynamic content rows

Generate rows dynamically from installed add-on catalogs.

Examples:

- Continue Watching.
- Popular Movies.
- Popular TV Shows.
- Recently Added.
- Trending.
- Recommended.
- Action Movies.
- Comedy.
- Drama.
- Anime.
- Featured Collections.
- Your Watchlist.

Only create a row if the corresponding catalog actually exists.

Each content card should contain:

- Poster image.
- Title.
- Release year.
- Content type.
- Rating if supplied.
- Viewing progress if available.
- Subtle card elevation.
- Focus animation.

Support different poster ratios where configured.

Implement horizontal navigation using TV-friendly focus handling.

Avoid duplicated content where possible.

Support lazy image loading, caching and poster fallbacks.

### Continue Watching

Display the user's partially watched content.

Show:

- Poster.
- Title.
- Season and episode where applicable.
- Playback progress.
- Resume position.
- Remaining duration if available.

Selecting an item should resume playback from the saved position.

---

## 8. Add-on system — critical requirement

Implement a real manifest-based add-on architecture.

Do not use M3U playlists as the primary source mechanism.

Use a Stremio-compatible add-on protocol, with manifest discovery and JSON-based catalog, metadata, stream and subtitle resources.

Protocol reference:

`https://nuvio.tv/docs/addon-protocol`

### Add-on installation

Create an Add-ons screen.

Support installation using a complete HTTPS manifest URL, normally ending in:

`/manifest.json`

Example:

`https://example.com/manifest.json`

The application must:

1. Validate the URL.
2. Fetch the manifest.
3. Parse the JSON.
4. Validate required fields.
5. Read add-on ID.
6. Read add-on name.
7. Read add-on description.
8. Read version.
9. Read supported content types.
10. Read resources.
11. Read available catalogs.
12. Read configurable behavior hints.
13. Save the installation to local storage.

Show a proper installation result.

If invalid, show the actual error instead of pretending installation succeeded.

Support configurable add-ons and their configuration flow where declared by the manifest.

### Manifest handling

Support standard manifest fields:

- `id`
- `version`
- `name`
- `description`
- `logo`
- `types`
- `idPrefixes`
- `resources`
- `catalogs`
- `behaviorHints`

Handle both string resources and resource objects.

Support content types including movies and series.

Support resource definitions for:

- `catalog`
- `meta`
- `stream`
- `subtitles`

### Required resource endpoints

Implement actual networking for the following resource patterns:

```text
GET /manifest.json

GET /catalog/{type}/{catalogId}.json

GET /catalog/{type}/{catalogId}/{extra}.json

GET /meta/{type}/{id}.json

GET /stream/{type}/{videoId}.json

GET /subtitles/{type}/{videoId}.json
```

Support query-string configuration attached to installed manifest URLs.

Correctly URL-encode and decode IDs and request parameters.

Support catalog pagination using the `skip` extra.

Support genre and search extras declared by the add-on.

Do not assume all add-ons expose the same catalogs or capabilities.

Never crash if a resource is missing or returns an unexpected response.

### Add-on management interface

For every installed add-on, show:

- Add-on logo.
- Name.
- Description.
- Version.
- Installation status.
- Supported content types.
- Available catalogs.
- Last successful connection.
- Error status where relevant.

Actions:

- Enable/disable.
- Refresh.
- Reinstall.
- Configure.
- Reorder.
- Remove.

Provide a proper confirmation dialog before removal.

Support loading, timeout, invalid manifest, connection failure and unavailable resource states.

Do not execute remote scripts or treat add-on responses as executable code. Add-ons are untrusted network data.

Never bundle unauthorized third-party add-ons or content catalogs.

---

## 9. Strict Stremio add-on compatibility requirement

**This requirement is mandatory.**

Implement compatibility with the actual Stremio Add-on Protocol as documented by Nuvio.

Do not create a simplified or proprietary manifest implementation.

The application must support:

- Standard manifest parsing.
- Configured manifest URLs, including path and query parameters.
- Resource matching by content type and ID prefix.
- Catalog pagination.
- Search and genre extras.
- Metadata resolution.
- Movie and series stream resolution.
- Episode-specific stream resolution.
- Subtitle resources.
- Add-on ordering and priority.
- Multiple add-ons responding to the same content.
- Proper merging and deduplication of results.
- Add-on configuration requirements.
- Graceful handling of unsupported resources.

Follow the actual endpoint structures, response schemas, URL encoding rules and behavior described in:

`https://nuvio.tv/docs/addon-protocol`

Do not claim compatibility until tested against real compatible manifest endpoints.

The application must be capable of installing a valid Stremio-compatible manifest URL and using its actual returned catalogs, metadata and playback resources.

A valid installed manifest must be used for actual data requests. Merely saving the URL is not sufficient.

Protocol compatibility does not automatically guarantee compatibility with every add-on's proprietary authentication, external dependencies or specialized playback engine. Clearly report unsupported requirements rather than pretending they work.

---

## 10. Search and Discover

### Search screen

Implement real search against installed add-ons.

Requirements:

- Search field.
- Search across supported catalogs.
- Search movies and series.
- Display results progressively.
- Avoid duplicate results.
- Display poster, title, release year and rating where available.
- Provide a clear search history.
- Support voice search when the device provides a compatible microphone and speech-recognition service.

Debounce user input to avoid excessive network requests.

Do not search an add-on if its manifest does not declare the relevant search capability.

### Discover screen

Provide dynamic discovery based on the catalog capabilities returned by add-ons.

Support:

- Genres.
- Content types.
- Search filters.
- Sort options when available.
- Pagination.
- Catalog selection.

Never show filters that an installed catalog does not support.

---

## 11. Content detail screen

Create an immersive content information page.

Use a large backdrop image and a carefully positioned information panel.

Show:

- Title.
- Original title if available.
- Poster.
- Backdrop.
- Synopsis.
- Release year.
- Runtime.
- Genres.
- Rating and rating source.
- Content type.
- Cast.
- Director.
- Certification if available.
- Metadata source where useful.

Only show fields that are actually supplied.

Actions:

- Watch Now.
- Resume Watching.
- Select Source.
- Add to Watchlist.
- Mark as Watched.
- View Episodes.
- Similar Titles.

For television series:

- Display seasons.
- Display episodes.
- Episode numbers.
- Episode titles.
- Episode descriptions.
- Episode artwork.
- Watched indicators.

Selecting an episode should resolve the corresponding stream.

If no metadata is available, show a graceful fallback rather than a broken page.

---

## 12. Stream selection

When the user selects Watch, request stream information from the relevant add-on.

Create a premium glass-style stream selection screen.

Display the information actually returned by the provider:

- Stream name.
- Provider.
- Quality label.
- Resolution.
- Language.
- Audio information.
- File size if available.
- Codec if available.
- Source type.
- Relevant description.

Do not invent stream quality or technical specifications.

Allow the user to:

- Select a stream.
- Retry stream resolution.
- Change source.
- Open using an external player if configured and supported.

Implement sensible automatic stream selection as an optional preference.

Support regular HTTP(S) media streams that Media3 can play, including supported HLS, DASH and progressive formats.

If a source uses an unsupported protocol or requires a torrent-capable engine that is not implemented, explain this clearly. Do not show a fake playable stream.

---

## 13. Built-in media player

Use AndroidX Media3 ExoPlayer.

The media player must be a real playback implementation, not a video mockup.

### Player features

- Full-screen video playback.
- Play and pause.
- Seek forward.
- Seek backward.
- Timeline and progress.
- Playback duration.
- Buffering indicator.
- Subtitle selection.
- Subtitle enable/disable.
- Audio track selection.
- Playback speed.
- Aspect ratio selection.
- Stream information.
- Resume playback.
- Next episode.
- Previous episode where appropriate.
- Stream switching where possible.
- Error recovery.
- Playback progress persistence.

Use large, elegant, frosted-glass playback controls.

### Remote-control behaviour

Map the remote control logically.

- OK/Select: show or interact with controls.
- Left/Right: seek or move focus depending on player state.
- Up/Down: access player options when controls are visible.
- Back: close controls first, then return appropriately.
- Play/Pause: control playback when supported.

Ensure that users never get trapped inside the player.

### Subtitles

Support available subtitle tracks from:

- Embedded media.
- Add-on subtitle responses.
- Compatible external subtitle sources.

Provide a subtitle selection interface with:

- Language.
- Track name.
- Enabled/disabled state.

Support configurable subtitle language preferences and styling where supported by the renderer.

### Playback progress

Save position periodically and when playback stops.

Store:

- Content ID.
- Episode ID.
- Current position.
- Total duration.
- Completion status.
- Last played timestamp.

Continue Watching must reflect the real playback state.

### Intro and outro controls

Design the player so that skip-intro and skip-outro functionality can be integrated through a reliable timestamp provider.

Only display skip controls when valid timestamps are available.

Never display fake skip controls.

---

## 14. Library

Create a beautiful personal library.

Sections:

- Continue Watching.
- Watchlist.
- Favorites.
- Watched.
- Recently Watched.
- Movies.
- Series.
- Custom Collections.

Allow the user to:

- Add content.
- Remove content.
- Mark watched.
- Mark unwatched.
- Sort.
- Filter.
- Search the library.

Persist all local data using Room.

Keep each profile's library separate.

---

## 15. User profiles and sync

Implement local multi-profile support.

Each profile should have:

- Name.
- Avatar.
- Optional PIN.
- Independent watchlist.
- Independent progress.
- Independent history.
- Preferences.

Provide profile switching without restarting the entire application unnecessarily.

Design a data layer that can support optional account-based synchronization later.

Trakt integration should be optional and use a legitimate OAuth flow where implemented.

Never include hard-coded API tokens, client secrets or credentials.

If Firebase cloud sync is implemented, use the supported Google AI Studio Firebase integration and appropriate security rules. Local mode must continue working without Firebase configuration or an account.

Do not make sign-in mandatory for basic viewing.

---

## 16. Settings

Create a premium frosted-glass settings experience.

### Account

- Sign-in status.
- Optional synchronization.
- Account information.
- Sign out.

### Profiles

- Add profile.
- Edit profile.
- PIN settings.
- Delete profile.

### Appearance

- Frosted Glass theme.
- Dark theme.
- Glass intensity.
- Accent color.
- Poster size.
- Card corner radius.
- Background dimming.
- Animation preferences.

### Layout

- Home layout.
- Sidebar behavior.
- Catalog arrangement.
- Content density.

### Add-ons

- Installed add-ons.
- Add new add-on.
- Manage integrations.
- Refresh catalogs.

### Playback

- Preferred player.
- Auto-select stream.
- Resume playback.
- Playback speed.
- Aspect ratio.
- Frame-rate handling only where supported.

### Subtitles

- Preferred language.
- Secondary language.
- Subtitle size.
- Subtitle background.
- Default subtitle behaviour.

### Library

- Watch-history management.
- Automatic progress updates.
- Favorites.
- Collection settings.

### Advanced

- Network timeout.
- Cache settings.
- Clear image cache.
- Clear metadata cache.
- Troubleshooting.
- Diagnostics.

Every setting must actually work and persist after application restart.

Do not include decorative settings that have no implementation.

---

## 17. Performance and reliability

The application must be optimized for ordinary Android TV devices, not just high-end emulators.

Requirements:

- Lazy loading of catalog rows.
- Efficient image caching.
- Avoid unnecessary recompositions.
- Release unused player resources.
- Avoid unnecessary network calls.
- Use request timeouts.
- Use retries only where appropriate.
- Handle unavailable services gracefully.
- Handle DNS and network failures.
- Handle invalid JSON.
- Handle empty catalogs.
- Handle missing poster images.
- Avoid memory leaks.
- Maintain stable D-pad focus.
- Avoid excessive animation and blur.
- Restore application state after returning from background.

Provide proper loading, empty, offline, error and retry interfaces.

---

## 18. Security and content policy

This is a client-only media application.

Do not:

- Host media.
- Bundle unauthorized media.
- Hard-code copyrighted stream URLs.
- Bundle third-party credentials.
- Execute remote code.
- Bypass subscriptions or access restrictions.
- Circumvent provider authentication.

Users must configure sources that they own or are authorized to access.

Validate external manifest URLs and network responses.

Use HTTPS by default. If local HTTP media-server access is supported, make it an explicit user-configured exception.

Store credentials securely using appropriate Android storage facilities.

---

## 19. Application architecture and project structure

Keep the application modular and understandable.

Suggested package organization:

```text
com.velamedia.tv
├── app
├── core
│   ├── navigation
│   ├── theme
│   ├── network
│   ├── storage
│   └── models
├── data
│   ├── addons
│   ├── catalog
│   ├── library
│   ├── profiles
│   └── playback
├── domain
└── ui
    ├── home
    ├── search
    ├── discover
    ├── library
    ├── addons
    ├── details
    ├── streams
    ├── player
    ├── settings
    └── profiles
```

Use reusable composables and shared design tokens.

Avoid a giant single Kotlin file.

Use meaningful names and comments where logic is complex.

Create the required Gradle files, Android manifest, resources, launcher artwork, TV banner and project documentation.

Do not leave core features as TODO comments.

---

## 20. GitHub integration and automatic APK building

**This requirement is mandatory.**

Prepare the entire Android project so it can be synchronized to a GitHub repository using the Google AI Studio GitHub integration.

I want the application to compile automatically when I push or synchronize the project with GitHub.

Do not merely create a GitHub README.

Create a genuine working GitHub Actions workflow.

### Required files

At minimum, create:

- `settings.gradle.kts`
- `build.gradle.kts`
- `gradle.properties`
- `gradle/wrapper/gradle-wrapper.properties`
- `gradle/wrapper/gradle-wrapper.jar`
- `gradlew`
- `gradlew.bat`
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- All required Kotlin source files.
- All required Android resources.
- `README.md`
- `.gitignore`
- `.github/workflows/android-tv-build.yml`

Include all wrapper files required for a clean GitHub Actions build.

Make `gradlew` executable in GitHub Actions.

### GitHub Actions workflow

Create:

`.github/workflows/android-tv-build.yml`

The workflow must:

1. Trigger on every push to `main`, `master` or `develop`.
2. Trigger on pull requests.
3. Support manual execution using `workflow_dispatch`.
4. Check out the repository.
5. Configure a compatible JDK.
6. Set up Gradle caching.
7. Build the application.
8. Run available unit tests.
9. Run appropriate Android lint checks.
10. Generate the debug APK.
11. Upload the APK using GitHub Actions artifacts.

Use stable GitHub Actions versions.

The core APK generation command should be:

```bash
./gradlew --no-daemon clean :app:assembleDebug
```

The generated debug APK should be collected from:

```text
app/build/outputs/apk/debug/
```

Upload it as an artifact named:

`VELA-TV-AndroidTV-APK`

The workflow must provide a downloadable APK after a successful GitHub Actions run.

### Release APK support

Also prepare an optional release signing configuration.

Support the following GitHub repository secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

When valid signing credentials are available, build a properly signed release APK and upload it as a separate artifact.

Do not generate a new signing identity on every build.

Do not commit keystore files or signing passwords to GitHub.

The debug APK build must still work when release signing secrets are not configured.

Optionally support publishing a signed APK to GitHub Releases when a version tag such as `v1.0.0` is pushed.

### README

Write a practical README explaining:

- What VELA TV does.
- Project structure.
- Requirements.
- How to build locally.
- How to connect Google AI Studio to GitHub.
- How to trigger the GitHub Actions build.
- Where to find the APK artifact.
- How to configure optional release signing.

Assume that the person using the project is not an Android developer.

Provide straightforward instructions.

---

## 21. Quality assurance

Before considering the project complete, verify the following.

### Application tests

- Application launches.
- Home screen renders.
- All navigation items work.
- D-pad navigation works.
- Back button works.
- Focus does not disappear.
- Profiles can be created and changed.
- Add-on URLs can be installed.
- Invalid manifests show errors.
- Valid manifests are saved.
- Catalog requests work.
- Search uses supported add-on resources.
- Details screens render correctly.
- Series episodes are accessible.
- Stream selection works.
- Playback launches Media3.
- Subtitle selection works where available.
- Progress is saved.
- Library persists after restart.
- Preferences persist after restart.
- Network failures are handled correctly.

### Visual tests

Check the application on:

- 1280x720.
- 1920x1080.
- 3840x2160.

Verify:

- No clipped content.
- No tiny television text.
- No overlapping navigation.
- No focus-state layout jumps.
- No excessive background blur.
- Consistent spacing.
- Readable glass surfaces.
- Smooth navigation.
- Good performance.

### Build verification

Run the Gradle build and resolve compilation errors.

Ensure that the GitHub Actions workflow uses the actual module and APK output paths.

Do not mark the project complete simply because the code was generated.

---

## 22. Final delivery requirements

The final application should have:

1. A complete native Android TV project.
2. Premium frosted-glass UI.
3. Fully functional remote navigation.
4. Manifest-based add-on installation.
5. Dynamic catalog browsing.
6. Search and Discover.
7. Content detail pages.
8. Stream selection.
9. Built-in Media3 video player.
10. Subtitle and audio controls.
11. Continue Watching.
12. User profiles.
13. Persistent library.
14. Essential and Advanced modes.
15. Complete settings.
16. GitHub Actions automation.
17. Downloadable APK artifacts.
18. Optional signed release configuration.
19. README documentation.

### Most important development instruction

Do not stop after producing a visually attractive home screen.

Implement the actual application functionality and the complete navigation flow.

Do not replace real data operations with hard-coded mock responses.

A demo mode may be included for interface previews, but demo content must be clearly distinguished from actual source content and must never pretend that a source is playable.

Do not leave buttons nonfunctional.

Do not leave the application in a half-generated state.

Do not ask me to manually create missing Gradle files or GitHub workflow files.

Work through the complete project, verify compilation, fix errors, and ensure that synchronizing the finished project with GitHub triggers an automatic Android APK build.

The final result should be a premium, reliable Android TV media application that captures the flexibility of Nuvio while delivering a more distinctive frosted-glass visual experience.

---

## Reference links

- Nuvio Android TV project: https://github.com/NuvioMedia/NuvioTV
- Nuvio add-on protocol: https://nuvio.tv/docs/addon-protocol
- Google AI Studio: https://aistudio.google.com/apps
- Google AI Studio Build documentation: https://ai.google.dev/gemini-api/docs/aistudio-build-mode
