# Lost & Found (Android, Assignment 2)

A simple lost and found board, written in Kotlin with Jetpack Compose. Course 681180, Colman College.
The app has 4 screens (each one is its own Activity): Items list, New item, Item details and Edit item.
The data is kept in memory only, so it is gone when the app closes.

## Video demo

Screen recording (1-3 min): https://drive.google.com/file/d/1RgFARvoW0JhrizFVw8bTyvSuu6gsy2Ip/view?usp=sharing

## How to run

1. Open the project folder in Android Studio and let Gradle sync.
2. Start an emulator (or connect a phone with USB debugging on).
3. Press **Run** on the `app` configuration.

From the command line:

```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.example.lostfound/.MainActivity
```

## Project files

- `SPEC.md`: what the app does.
- `CLAUDE.md`: the rules for the coding agent.
- `REVIEW_LOG.md`: mistakes the agent made, and how we found and fixed them.
