# Provenance

This repository contains a snapshot of **Echo Music**, a free, open-source YouTube Music
client for Android, imported into `lofi-zone` and rebranded.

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
was removed afterwards). Upstream git history was
**not** carried over — this snapshot is a single commit on the `arena/7670905e-lofi-zone`
branch. The upstream commit SHA above is the reference point if you later want to diff against
or merge from upstream.

## Rebranding applied

The display brand was changed from `Echo Music` to `Lofi Music` (692 occurrences of
`Echo <Word>` → `Lofi <Word>`, plus 5 uppercase `ECHO <WORD>` cases), across 139 files —
string resources, Compose UI text, docs, CI metadata, and the README.

Deliberately **not** renamed, because renaming would break the build or the app's ability to
talk to its update server:

- Kotlin/Java/C++ package paths: `echo.music.*`, `com.music.echo.*`, `com.music.echo.echomusiccanvas`
- `applicationId` / `namespace`: `echo.music.iad1tya`
- Gradle `rootProject.name = "echomusic"`
- Identifiers such as `EchoMusic`, `EchoMusicApp`, `EchoUpdateStatus`, `EchoMusicWidgetManager`,
  widget receiver class names, `AppIconType.ECHO_CAT`, `R.mipmap.echo_cat_icon`
- DataStore / preference keys (`echo_tuning`, `echomusic_settings`, `echo_wrapped_*`, …) —
  renaming these would orphan existing user settings
- Upstream URLs (`github.com/EchoMusicApp/Echo-Music`), used by the in-app updater, changelog,
  and commit screens, and the release asset name in CI
- The headphone-measurement dataset `app/src/main/res/raw/autoeq_index.json` — its `Echo Buds`
  entries are Amazon hardware model names, not branding

GPL-3.0 requires preserving copyright notices; upstream attribution lines were left intact.

## Not done here

This is an Android app (Kotlin 2.3.10, AGP, Gradle 9.9.3, JDK 21, NDK for `cpp/` and
`jniLibs/`). It cannot be compiled in this workspace — there is no Android SDK or NDK, so no
`local.properties` was generated and no build was run. See `SETUP.md` for the real toolchain
requirements.
