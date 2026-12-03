# Privacy

Radio Huba has **no accounts, no analytics, no advertising and no crash-reporting SDKs**.
This was checked against the source code (see `app/build.gradle.kts` for the full dependency list
and `app/src/main/AndroidManifest.xml` for the permissions).

**What the app talks to**

- The public [Radio Browser](https://www.radio-browser.info) API (station lists, countries, random
  station) over HTTPS, using the mirrors listed by `all.api.radio-browser.info`
  (with a hard-coded fallback list in `RadioBrowserClient.kt`).
- The radio stream you choose to play (the broadcaster's own server; many are plain HTTP, which is why
  cleartext traffic is allowed).
- When you start a station the app asks Radio Browser to resolve the station's stream URL
  (`/json/url/<uuid>`). Radio Browser counts that as a "click" for the station, which is how its
  popularity statistics work. No device identifier is sent; the request carries the standard
  `User-Agent: glinki-audio-FM-Radio/1.0`.

**What is stored on your device** (Jetpack DataStore, app-private): favourite stations, last station,
genre, country, sort order, volume, theme, last sleep-timer value. Nothing is uploaded by the app.
Because `allowBackup` is on, Android's own backup may copy these preferences to your Google account, as
it does for most apps. Disable it in system settings if you prefer.

**Permissions**: `INTERNET`, `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE` +
`FOREGROUND_SERVICE_MEDIA_PLAYBACK` (background playback), `POST_NOTIFICATIONS` (player notification),
`WAKE_LOCK` (keep the stream alive with the screen off). No location, contacts, microphone, camera or
storage access.
