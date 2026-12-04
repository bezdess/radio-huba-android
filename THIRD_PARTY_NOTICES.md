# Third-party notices

Radio Huba is MIT-licensed (see [LICENSE](LICENSE)). It builds on the following
third-party software, data and assets. None of them require the app itself to be
released under a different license.

## Libraries (resolved from Google Maven / Maven Central at build time)

| Component | Version | License |
|---|---|---|
| AndroidX (core-ktx, activity-compose, lifecycle, datastore) | see `app/build.gradle.kts` | Apache-2.0 |
| Jetpack Compose (BOM 2024.12.01: ui, foundation, animation, material3) | 2024.12.01 | Apache-2.0 |
| AndroidX Media3 (ExoPlayer, HLS, session, ui, common, extractor, datasource) | 1.5.1 | Apache-2.0 |
| Kotlin, kotlinx.coroutines, kotlinx.serialization | 2.0.21 / 1.9.0 / 1.7.3 | Apache-2.0 |
| OkHttp | 4.12.0 | Apache-2.0 |
| JUnit (tests only) | 4.13.2 | EPL-1.0 |
| OkHttp MockWebServer (tests only) | 4.12.0 | Apache-2.0 |

Apache-2.0 text: <https://www.apache.org/licenses/LICENSE-2.0>.
The Gradle wrapper (`gradle/wrapper/gradle-wrapper.jar`, Gradle 8.11.1) is Apache-2.0.

## Fonts (bundled in `app/src/main/res/font/`)

| Font | License |
|---|---|
| Cascadia Code (Microsoft) | SIL Open Font License 1.1 |
| Liberation Sans Regular / Bold (Red Hat) | SIL Open Font License 1.1 |

## Data

- **Radio Browser** (<https://www.radio-browser.info>) - the community-maintained,
  free and open station database the app queries at run time (station names,
  tags, countries, stream URLs, votes). The app uses the public HTTP API and
  identifies itself with a `User-Agent` header, as the API documentation asks.
  Station metadata is contributed by the community and the streams themselves
  belong to their respective broadcasters; Radio Huba hosts no audio.
- **World map** (`app/src/main/assets/world-map.json`) - a dot-grid rasterisation of
  **Natural Earth** 110m land data, which is in the public domain
  (<https://www.naturalearthdata.com>).

## Trademarks

Station names, logos and streams belong to their owners. "SomaFM", "Radio
Paradise" and other station names appear only as examples of what Radio Browser
returns.
