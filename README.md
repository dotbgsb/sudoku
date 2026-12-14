# .bgsb sudoku

A free sudoku app for Android. No ads, no account, no tracking.

## Features

- Quick play on four levels: easy, medium, hard and specialist.
- Every puzzle has exactly one solution and is graded by the techniques it needs.
- Notes, undo, erase and unlimited hints. A hint explains the next logical step.
- Timer and best times for each level.
- A tutorial with the rules, the main techniques and solving tips.
- Achievements that unlock color palettes, pencil mark colors, sound packs, board styles and timer styles.
- 10 languages: English, Chinese, Hindi, Spanish, French, Arabic, Bengali, Portuguese, Russian and Indonesian.
- Dark and light themes based on the [.bgsb design system](https://dotbgsb.github.io/design/).

## Build

Requirements: JDK 21 and the Android SDK (platform 37.2).

1. Set `sdk.dir` in `local.properties`, or set `ANDROID_HOME`.
2. Build a debug APK: `./gradlew :app:assembleDebug`
3. Install it on a connected device: `./gradlew :app:installDebug`

## Test

- Engine tests: `./gradlew :app:testDebugUnitTest --tests '*EngineTest*'`
- Screen captures: `./gradlew :app:testDebugUnitTest --tests '*ScreensTest*'`. The images go to `app/build/screens`.

## Translations

Translations are a core feature of every .bgsb app.

- The English text is in `app/src/main/res/values/strings.xml`.
- Each language has its own folder: `values-zh`, `values-hi`, `values-es`, `values-fr`, `values-ar`, `values-bn`, `values-pt`, `values-ru` and `values-in` (Indonesian).
- Do not write UI text in Kotlin code. Add a string resource and translate it into all 10 languages.
- `LocalesTest` captures the main screens in each language to `app/build/screens/lang`.

## Edit the author message

The text is in `author_message` in each `strings.xml` file. Update all 10 languages.
