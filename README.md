# .bgsb sudoku

A free sudoku app for Android. No ads, no account, no tracking.

## Features

- Quick play on four levels: easy, medium, hard and specialist.
- Every puzzle has exactly one solution and is graded by the techniques it needs.
- Notes, undo, erase and unlimited hints. A hint explains the next logical step.
- Timer and best times for each level.
- A tutorial with the rules, the main techniques and solving tips.
- Achievements that unlock color palettes, note colors and sound packs.
- Dark and light themes based on the [.bgsb design system](https://dotbgsb.github.io/design/).

## Build

Requirements: JDK 21 and the Android SDK (platform 37.2).

1. Set `sdk.dir` in `local.properties`, or set `ANDROID_HOME`.
2. Build a debug APK: `./gradlew :app:assembleDebug`
3. Install it on a connected device: `./gradlew :app:installDebug`

## Test

- Engine tests: `./gradlew :app:testDebugUnitTest --tests '*EngineTest*'`
- Screen captures: `./gradlew :app:testDebugUnitTest --tests '*ScreensTest*'`. The images go to `app/build/screens`.

## Edit the author message

The text is in `app/src/main/res/values/strings.xml`, in `author_message`.
