# Contributing

Thanks for helping! Bug reports, station-list ideas, translations and pull requests are welcome.

1. Fork, create a branch, make your change.
2. Run `./gradlew assembleDebug test` (JDK 17 + Android SDK 35). All unit tests must pass.
3. Keep the visual language (Neon Ink palette, mono caps labels, thin knobs) and the alignment rules
   (centre axis, symmetric margins). UI changes should come with a screenshot.
4. Never commit keystores, passwords, `local.properties` or `keystore.properties`.
5. Open a pull request describing what changed and why.

Station data comes from [Radio Browser](https://www.radio-browser.info): to add or fix a station,
submit it there so every app benefits.
