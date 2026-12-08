# Provenance

This repository contains a snapshot of **Echo Music**, a free, open-source YouTube Music
client for Android, imported into `lofi-zone` and rebranded to **Loopify**.

| | |
|---|---|
| Upstream repository | https://github.com/EchoMusicApp/Echo-Music |
| Upstream commit | `ea74d5eb323e3a58390eb380b837e7600421febb` (`chore: resolve upcomingupdate.json merge conflict markers`) |
| Default branch | `main` |
| Import date | 2026-12-08 |
| License | GPL-3.0 (see `LICENSE`) |

## How it was imported

The upstream tree was copied in as a full snapshot (2,207 tracked files, ~106 MB, including
the two ONNX models under `app/src/main/assets/`; the upstream `Screenshots/` folder, ~8.7 MB,
was removed afterwards). Upstream git history was **not** carried over — this snapshot is a
single commit on the `arena/7670905e-lofi-zone` branch. The upstream commit SHA above is the
reference point if you later want to diff against or merge from upstream.

## Rebranding applied

The display brand was changed `Echo Music` → `Lofi Music` → **`Loopify`**, across string
resources (all 61 locales), Compose UI text, widget labels, docs, CI metadata, fastlane listing
title and the README.

## What is deliberately NOT renamed

Renaming these would break the build, the JNI bridge, or existing installs:

- Kotlin/Java/C++ package paths: `echo.music.*`, `com.music.echo.*`, `com.echomusic.*`
- `applicationId` / `namespace`: `echo.music.iad1tya`
- Gradle `rootProject.name = "echomusic"`
- Identifiers such as `EchoMusic`, `EchoUpdateStatus`, `EchoMusicWidgetManager`, widget receiver
  class names, `AppIconType.ECHO_CAT`, `R.mipmap.echo_cat_icon`
- Native library names (`libecho_metadata.so`, `libecho_dsp.so`)
- DataStore / preference keys (`echo_tuning`, `echomusic_settings`, `echo_wrapped_*`, …)
- The headphone-measurement dataset `app/src/main/res/raw/autoeq_index.json` — its `Echo Buds`
  entries are Amazon hardware model names, not branding

### The JNI constraint (important before attempting a full package rename)

`rust/echo_metadata/src/lib.rs` exports
`Java_com_music_echo_metadata_cleaner_NativeMetadataCleaner_nativeClean`, and the matching
prebuilt binary `app/src/main/jniLibs/*/libecho_metadata.so` is committed. A JNI export name is
derived from the Java package, so renaming `com.music.echo` **without rebuilding that `.so` from
`rust/` will silently break metadata cleaning at runtime** (no compile error — it fails only
when the native method is looked up). Renaming the package therefore requires either rebuilding
the Rust crate per ABI, or keeping that one package path intact.

Upstream GPL-3.0 copyright notices and contributor attribution are preserved; removing them
would violate the license.

## Changes made beyond the rebrand

- **Upstream Firebase config removed.** `app/google-services.json` pointed at upstream's project
  (`echo-aab3b`), and both the `google-services` and `firebase-crashlytics` plugins are no longer
  applied. To restore analytics/crash reporting, add your own `google-services.json` and re-apply
  the plugins in `build.gradle.kts` / `app/build.gradle.kts`.
- **Upstream author donation links removed** from the README (UPI / Buy Me a Coffee / Patreon /
  crypto addresses pointed at the upstream maintainer, not at this fork).
- **In-app updater repointed** from `EchoMusicApp/Echo-Music` to `crazycapturec-a11y/lofi-zone`
  (the updater, changelog and commit screens, the Listen Together server list URL, and the
  welcome dialog link). The expected release asset is now `loopify.apk`. **Until you publish a
  release tagged with a higher version in that repo, the updater will 404** — it degrades
  gracefully, but it will not find updates.

## UI rebuild status (Loopify design pass)

Rebuilt against the Loopify mockups, one screen per commit:

- **Home** — greeting header, "Discover Your Vibe" hero card, Recently Played rail, filter chips.
- **Library** — page title and description, pill-shaped source switch, tinted shortcut pills
  (Liked / Offline / My Top / Local / Taste Mix), the existing playlist grid.
- **Search** — title and subtitle, recent-search chips, "Browse all" grid of browse categories.
- **Settings** — profile header (avatar, account name) above the search field and category chips.
- **Player** — the Song/Video/Music Flow pill now shows which view is active (filled, not just
  coloured text).

## Signing: one key, forever

Releases up to 1.4.31 were signed with a debug keystore generated fresh on each CI run, so no
two builds shared a signing identity and Android refused to install any of them over another.
That is why in-app updates could download and then fail to install, leaving an old build in place.

`app/persistent-debug.keystore` is now committed and used by both the debug and (for as long as no
real release key exists) the release signing config. It is a shared test key with the standard
`android` password — it signs builds that install on a device, and it is useless for Google Play.
When you have a Play Store key, put it at `keystore.jks` (ignored) and set `STORE_PASSWORD`,
`KEY_ALIAS` and `KEY_PASSWORD`; the release build picks it up automatically.

Because the storage key changed at 1.4.32, that one build has to be installed by uninstalling the
old version first. Every release after it updates in place.

## Updates no longer open a browser

Every update entry point (the "Update available" dialog, the update notification, and the
Settings row) used to open upstream's `echomusic.fun` website. All three now download the APK
in-app through `UpdateDownloadWorker` (shared via `UpdateDownloader`) and hand off to the Android
installer, which still requires a single "Install" tap — a silent install is not possible on a
non-rooted device.

## Still outstanding

- **Package / applicationId are still `echo.music.iad1tya`.** See the JNI constraint above.
- **`*.echomusic.fun` backend URLs are untouched** (website, desktop download, 320 kbps
  extension, share links, canvas). These are upstream-run services; pointing them at your own
  infrastructure is a separate decision.
- **This has never been compiled in this workspace.** It needs JDK 21, the Android SDK and
  NDK (Gradle 9.9.3, Kotlin 2.3.10). See `SETUP.md`.
