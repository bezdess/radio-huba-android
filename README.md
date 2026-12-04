<div align="center">

<img src="docs/images/icon-512.png" width="128" alt="Radio Huba icon" />

# Radio Huba

**Internet radio for Android - tens of thousands of stations, one tuner dial.**
Free, open source, no ads, no accounts, no tracking.

[![CI](https://github.com/bezdess/radio-huba-android/actions/workflows/ci.yml/badge.svg)](https://github.com/bezdess/radio-huba-android/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/bezdess/radio-huba-android?color=ff4eb8&label=release)](https://github.com/bezdess/radio-huba-android/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/bezdess/radio-huba-android/total?color=3eefff)](https://github.com/bezdess/radio-huba-android/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white)

[**⬇ Download the APK**](https://github.com/bezdess/radio-huba-android/releases/latest) ·
[Web version](https://radio.musicinfratechlive.life) ·
[🇷🇺 Читать по-русски](README.ru.md)

<img src="docs/images/screenshots-overview.png" alt="Radio Huba: player (dark and light), station list, country map" width="900" />

</div>

---

## Why Radio Huba

Most radio apps are either cluttered with ads or locked to a handful of curated stations.
Radio Huba plugs straight into the open [Radio Browser](https://www.radio-browser.info) community
database, so you can tune to practically any station on Earth - and it looks and feels like a small,
tidy piece of hardware: a VU needle that really follows the audio, two live waveforms, a dB volume knob.

## Features

- **Global station pool** - live data from the community-run Radio Browser API (automatic server
  discovery with fallback mirrors). Search by name, sort by votes, name, bitrate or trend.
- **Genres that actually find music** - 19 chips: `FAV`, `ALL`, Jazz, Pop, Rock, **Electronic**, Ambient,
  Classical, Hip-Hop, Metal, Folk, World, Reggae, Latin, Blues, Soul, Country, News, Talk.
  Each genre is a *union of many tags* (parallel queries, de-duplicated, cached). Electronic alone
  covers ambient, IDM, techno, house, trance, drum & bass, dubstep, synthwave, vaporwave, lounge
  and more - about 3,300 unique stations in testing versus ~900 for the plain `electronic` tag.
  SomaFM channels are recognised and filed under the right genre.
- **Countries on a dot-map** - tap a country on the interactive world map, or pick it from the list with
  live station counts.
- **RANDOM** - one tap plays a random working station from anywhere in the world (a good way to find
  something new).
- **Favourites (FAV)** - star a station; your list is stored on the device.
- **Now playing** - station name, genre, country, bitrate and codec, plus the track title from the stream
  (ICY metadata) when the broadcaster sends it.
- **Real meters** - an analogue VU dial, left/right waveforms and L/R level bars driven by the audio that is
  actually playing.
- **Volume in dB** - a thin retro knob from −48 dB to 0 dB (default −6 dB).
- **Background playback** - a media foreground service with a notification and lock-screen controls
  (Media3 `MediaSession`); pauses when headphones are unplugged and respects audio focus. Plays MP3, AAC,
  Ogg, FLAC and HLS streams.
- **Sleep timer** - Off / 15 / 30 / 45 / 60 / 90 minutes.
- **Neon Ink theme** - dark and light, fuchsia and cyan on ink-blue, header colour shifts with the genre.
  The app remembers your last station, genre, country, sort order, volume and theme.

## Install

1. Open the [**latest release**](https://github.com/bezdess/radio-huba-android/releases/latest) on your phone
   and download `Radio-Huba-Android-<version>.apk`.
2. Tap the file. If Android asks, allow installs from your browser or file manager
   (*Settings → Apps → Special access → Install unknown apps*).
3. Open **Radio Huba**, allow notifications (needed for the player card), and press **RANDOM**.

Requires Android 8.0 (API 26) or newer. Updates install over the previous version.

**Verify the download** (optional): each release lists the file's SHA-256, for example
`sha256sum Radio-Huba-Android-1.1.4.apk`.

## Build from source

You need **JDK 17** and the **Android SDK** (platform 35, build-tools 35). No signing key is required.

```bash
git clone https://github.com/bezdess/radio-huba-android.git
cd radio-huba-android
echo "sdk.dir=$ANDROID_HOME" > local.properties     # or just export ANDROID_HOME

./gradlew assembleDebug        # → app/build/outputs/apk/debug/app-debug.apk
./gradlew test                 # unit tests
```

The debug build installs next to a release build (`audio.glinki.fmradio.debug`).

**Signed release build.** Release signing is optional and never stored in the repo. Provide your own key
through environment variables

```bash
export HUBA_KEYSTORE_FILE=/path/to/my.jks HUBA_KEYSTORE_PASSWORD=… HUBA_KEY_ALIAS=… HUBA_KEY_PASSWORD=…
./gradlew assembleRelease
```

or through a git-ignored `keystore.properties` in the repo root (copy
[`keystore.properties.example`](keystore.properties.example)). Without a key `assembleRelease` produces an
unsigned APK. Note: APKs you sign yourself carry a different signature than the official releases, so
Android will not let one install over the other.

### Project layout

```
app/src/main/java/audio/glinki/fmradio/
  radio/      Radio Browser client (server discovery, search, countries, random)
  model/      Station, Genre, GenreCatalog (tag unions), formatting helpers
  playback/   Media3 service, MediaSession, audio-level meter, artwork
  data/       DataStore preferences (favourites, genre, volume, theme…)
  ui/         Compose screens: player, stations, countries; theme & components
app/src/test/ unit tests (genre catalog, session metadata, meter, logic)
```

## Privacy

No accounts, no analytics, no ads, no location or contacts. The app only talks to the Radio Browser API and to
the radio streams you play. Details: [PRIVACY.md](PRIVACY.md).

## Credits

- Station data: **[Radio Browser](https://www.radio-browser.info)** - thank you to its maintainers and every
  contributor who adds and checks stations.
  If a station is missing or wrong, fix it there so every app benefits.
- Built by **[glinki audio](https://github.com/bezdess)**.
- Libraries, fonts and map data: see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)
  (AndroidX / Compose / Media3 / OkHttp - Apache-2.0; Cascadia Code and Liberation Sans - SIL OFL;
  Natural Earth - public domain).
- Radio Huba plays third-party streams. Content belongs to the respective broadcasters.

## Related

- 🌐 **Web version** - <https://radio.musicinfratechlive.life> (same stations, in your browser).

## Contributing & license

Issues and pull requests are welcome - see [CONTRIBUTING.md](CONTRIBUTING.md) and the
[changelog](CHANGELOG.md). Released under the [MIT License](LICENSE).

> **Screenshots**: real renders of the app's own screens with sample station data, see
> [`tools/screenshots`](tools/screenshots/README.md).
