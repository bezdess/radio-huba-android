# README screenshots

The images in `docs/images/` are **real renders of the app's own Compose screens**
(`PlayerScreen`, `StationsScreen`, `CountriesScreen`) produced on a build server with
Robolectric + Roborazzi — no emulator or phone, and not hand-drawn mock-ups. The station names,
track title and country counts are **sample data** fed into the screens (the app itself fetches live
data from Radio Browser at run time), and the system status bar is not part of the render.

`ShotsTest.kt` is the test that produced them. It is intentionally *not* part of the normal build
(it needs extra test dependencies). To regenerate, in a scratch copy of the project:

1. Add to `app/build.gradle.kts`: the Gradle plugin `io.github.takahirom.roborazzi` (1.30.1), and test
   dependencies `org.robolectric:robolectric:4.14.1`, `io.github.takahirom.roborazzi:roborazzi{,-compose}:1.30.1`,
   `androidx.compose.ui:ui-test-junit4`, `androidx.test:core:1.6.1`, `debugImplementation("androidx.compose.ui:ui-test-manifest")`;
   set `testOptions.unitTests.isIncludeAndroidResources = true`.
2. Copy `ShotsTest.kt` to `app/src/test/java/audio/glinki/fmradio/shots/` and change the output directory.
3. `./gradlew :app:testDebugUnitTest --tests '*ShotsTest*' -Proborazzi.test.record=true`
