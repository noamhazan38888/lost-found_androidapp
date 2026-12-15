# CLAUDE.md: rules for the agent on this project

Lost & Found Android app for course 681180 (Colman College). This is Assignment 2, and A3 and A4 build on it. `SPEC.md` says what to build and `a2-llms.txt` is the full brief. If this file and the brief disagree, the brief wins.

## Stack

- Kotlin, Jetpack Compose and Material 3. Build with Gradle (`./gradlew assembleDebug`).
- **Compose only.** No XML layouts, no Fragments, no View-based UI.
- **One Activity per screen:** `MainActivity` (items list), `NewItemActivity`, `ItemDetailsActivity` and `EditItemActivity`. Each one is declared in `AndroidManifest.xml`.
- Screens open each other with an explicit `Intent`, and the only extra they pass is the item's id.
- The data is an in-memory singleton `object` that holds a mutable list of a `data class Item`. There is no persistence.
- The list is a `LazyColumn`.
- Every item uses one static image from `res/drawable`.

## Do not

- Add Room, DataStore, SharedPreferences, files, a network or Firebase.
- Add Navigation Compose, ViewModel, Hilt or Koin, Flow or LiveData, or any other library or architecture layer that the class hasn't taught, unless I ask.
- Add dependencies to `build.gradle.kts` without asking me first.
- Use the camera or the gallery.
- Commit secrets (`google-services.json`, API keys, `local.properties`).
- Commit, push, tag or rewrite git history unless I ask.
- Generate large amounts of code in one step. Work one screen at a time so that we can read and understand every line.

## Code style

- Keep it simple and close to the class examples. Write plain, readable Kotlin and avoid clever abstractions.
- Every screen is a `@Composable` function, called from `setContent { }` in its Activity.
- Keep UI state in `remember { mutableStateOf(...) }` / `mutableStateListOf`, the way the class does.
- Put user-visible strings in `strings.xml`.
- Add short comments only where the reason isn't obvious from the code.

## Correctness rules

- Item ids are unique and not empty. Check this on both New and Edit.
- Edit finds the item by its **original** id (the one passed in the Intent) and then applies all changes, including a new id.
- When the user comes back to the list or details screen after an add, edit, toggle or delete, the screen shows the current model data.

## Workflow

- After each change, make sure `./gradlew assembleDebug` still passes.
- Explain what you changed and why, in short. I must be able to explain every line without you.
- When you make a mistake that I catch, say so plainly so I can log it in `REVIEW_LOG.md`.
