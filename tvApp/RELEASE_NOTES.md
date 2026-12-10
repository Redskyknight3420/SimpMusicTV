# SimpMusic TV 1.0.0

The first build that somewhat works: a television version of SimpMusic that a remote can drive. The
D-pad alone reaches every page, every card and every control, and each of them does what it says.

## What is in it

- **Home** — the shelves, the hero, and Play all on a row.
- **Search** — one query, then Songs, Videos, Albums and Artists in their own tabs. An artist opens a
  page of their top songs and albums; an album opens its songs.
- **Music videos** — a video from the Videos tab plays with its picture where the sleeve was, and
  Settings › YouTube has the switch to play video instead of audio for any track that has one.
- **Library** — your YouTube library when signed in; the country's popular playlists, albums, artists
  and podcasts when you are not, with a tagline saying so.
- **Playlists, artists and albums** — each on a page of its own, every row playable.
- **Now playing** — blurred artwork backdrop, a seek bar with ten-second jumps, shuffle, transport,
  repeat, heart (adds the song to Liked Music), the queue, lyrics rising from the bottom, and blackout.
- **Settings** — account, theme, country and version. The phone's own categories (Devices, Interface,
  Discord, About us, credits) are gone.
- **Leaving asks first** — Back on Home shows "Are you sure you want to exit?" instead of closing the
  app, so a press made to step back never ends the music.

## What it is not, yet

- **This APK is the debug build**, so Android marks it as such. It is signed, it installs, and it is
  the whole app; the next release is signed properly.
- **It is a new app on the TV.** The id is `io.github.tvfork.music` with no ".dev" on the end, so an
  earlier development build sits beside it as a separate app: sign in again, and uninstall the old one.
- **Signing in with a QR code is not there.** The pairing host is bound on desktop only in the app
  this fork is built on, so the sign-in page is YouTube's own, on the TV.
- **Expect rough edges** — a page that does not move, a control that does not answer, a list that
  stops short. That is what "somewhat works" means; say which, and the next build takes it.

## Install

1. On the Shield, allow apps from outside the store: **Settings › Device preferences › Security &
   restrictions › Unknown sources**.
2. Copy `SimpMusic-TV-1.0.0-rc1.apk` to the TV (or open this release page on the TV) and install it.
3. Open **SimpMusic TV**, and use the remote: the menu is at the top, and Down from it is the page.
