# SimpMusicTV: the full SimpMusic UI on Android TV

Unofficial fork, GPL-3.0. Based on SimpMusic by maxrave-dev; not affiliated with that project or Google.

This is no longer a separate player. It launches the same Compose UI as the phone and tablet app
(`:composeApp`), with one shell change for a remote:

- a wide, focusable navigation rail on the left instead of the phone's bottom bar,
- no touch mini player; Now Playing opens in the side panel from the rail,
- larger type and 5% overscan insets, so text reads from a sofa and edges are not cut off.

Everything else is the upstream app: sign-in, library sync, playlists, albums, artists, podcasts,
lyrics, downloads, equalizer, Listen Together, Wrapped, comments, settings and the rest.

## Build

1. Clone with the core submodule:

       git clone --recurse-submodules https://github.com/Redskyknight3420/SimpMusicTV
       cd SimpMusicTV

2. Build, either way:
   - GitHub: push, run **Build Android TV APK**, download the `tv-debug-apk` artifact.
   - Locally (JDK 21 and Android SDK): `./gradlew :tvApp:assembleDebug -PisFullBuild=false`
   - A Full build uses `-PisFullBuild=true` and reads its own keys from `local.properties`
     (`SENTRY_DSN`, `LASTFM_API_KEY`, `LASTFM_SECRET`, `DISCORD_CLIENT_ID`), like the phone app.

3. Publish a version: push, run **Release Android TV APK**, and the workflow builds the APK and puts
   it on this repository's Releases as `v1.0.0`, with `tvApp/RELEASE_NOTES.md` as the description.
   Bump `versionName` in `tvApp/build.gradle.kts` (and the workflow's tag and file name) first.

4. Install: `adb connect <tv-ip>` then `adb install -r tvApp/build/outputs/apk/debug/<file>.apk`

## Check on a real TV

- Home, Search, Library and Now Playing are all reachable with the D-pad only.
- Back closes Now Playing before it leaves the app.
- A song from Home and one from Search play, and the queue fills with related songs.
- Remote play/pause works, in the app and after pressing the TV's Home button.
- Music continues when the screensaver starts.

## Before publishing

Choose your own name, applicationId, package, icon and banner, and publish your source. This fork's
applicationId is `io.github.tvfork.music`; it must never be the upstream id.
