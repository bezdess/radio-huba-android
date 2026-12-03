# Changelog

All notable changes to Radio Huba for Android. Package id: `audio.glinki.fmradio`.

## 1.1.4 — 2026-12-03 (versionCode 8)

- The app-icon mark is now **60 %** of the visible tile, centred, with clear margins on every side
  (Instagram-like proportions; adaptive mask 72 / 108 dp). Same Dial mark, same Neon Ink palette.
- The player notification uses the new mark: a white **Dial** silhouette in the status bar and a
  colour cover (Dial on the Neon Ink gradient) in the media card / lock screen.
- Installs over 1.1.3 (same package and signing key).

## 1.1.3 — 2026-12-01 (versionCode 7)

- **FAV** is the first chip in the genre row, before **ALL**. Selection is persisted by string id
  (`fav`, `all`, `jazz`, …), so the previously selected genre is restored after the update.

## 1.1.2 — 2026-12-01

- New app icon: the **Dial** — an open cyan tuner ring, two sharp chevrons and a fuchsia station
  tick at 12 o'clock on the dark violet gradient. Adaptive (foreground, background, monochrome)
  and legacy mipmaps for all densities. The same mark appears in the header.

## 1.1.1 — 2026-12-01

- App icon in the header colours; footer columns no longer overlap on narrow screens or with large
  fonts (text is ellipsised); header subtitle changed; cleaner crescent-moon icon on the light theme.

## 1.1.0 — 2026-12-01

- **Neon Ink** palette: fuchsia and cyan on deep ink-blue; darker accents on the light theme;
  header/footer hue shifts per genre; notification artwork in the same palette.
- **RANDOM** button: a global random station (`order=random`, `lastcheckok=1`, no filters) that
  starts playing immediately and shows the station's real genre and country.
- Genres are now a **union of many Radio Browser tags** (parallel requests, de-duplication by
  `stationuuid`, caching, sorting by votes). Electronic was widened (ambient, idm, techno, house,
  trance, dnb, dubstep, …): roughly 3,300 unique stations in testing instead of ~900 for the single
  `electronic` tag.
- New chips: Ambient, Hip-Hop, Metal, Folk, World, Reggae, Latin, Blues, Soul, Country.
- SomaFM channels are recognised by name / homepage and sorted into genres.

## 1.0.2 — 2026-11-30

- Player on the lock screen and in the notification shade (MediaSession via `addSession()` and
  `MediaController`); notification channel visible on the lock screen.

## 1.0.1 — 2026-11-30

- Fixed silence: the meter audio processor no longer swallows audio while analysing levels.
- Renamed the app to **Radio Huba**.

## 1.0.0 — 2026-11-30

- First release: Radio Browser stations, genres, countries map, favourites, sleep timer,
  background playback.
