# REVIEW_LOG

Things the coding agent got wrong, how we noticed, and how we fixed them.

## 1. Edit buttons can't be reached in landscape
- **What the agent got wrong:** `app/src/main/java/com/example/lostfound/EditItemActivity.kt:105-108` (also `NewItemActivity.kt:56-59` and `ItemDetailsActivity.kt:66-69`). Each form is a plain `Column` with `fillMaxSize()` and no scrolling. In landscape the content is taller than the screen, so the bottom of the form is cut off.
- **How it was noticed:** checker agent, while running the app on the emulator. We opened Edit item and rotated the phone. Save, Cancel and Delete were completely off-screen and there was no way to scroll to them, so the item could not be saved or deleted in landscape. On New item and Item details the buttons were half cut off.
- **How it was fixed:** added `.verticalScroll(rememberScrollState())` to the `Column` modifier on the New, Details and Edit screens. Checked on the emulator: in landscape the form scrolls, Save is reachable, and the saved values show on Details.

## 2. Typed text is lost when the screen rotates
- **What the agent got wrong:** `app/src/main/java/com/example/lostfound/EditItemActivity.kt:92-97` and `NewItemActivity.kt:44-48` keep the form fields in `remember { mutableStateOf(...) }`. Rotation recreates the Activity, and `remember` does not survive that.
- **How it was noticed:** checker agent, on the emulator. In Edit item we changed Location from "Library" to "LibraryGym" and rotated to landscape. The field went back to "Library", so the user's typing was silently thrown away.
- **How it was fixed:** changed those fields to `rememberSaveable { mutableStateOf(...) }` (same pattern, from the Compose runtime we already use, no new dependency). Checked on the emulator: "LibraryGym" is still there after rotating, and Save stores it.

## 3. README had no run instructions or video link
- **What the agent got wrong:** `README.md:1`. The agent left the README as a one-line title (`# lost-found_androidapp`), but SPEC.md's "Done when" asks for how to run the app and a link to a 1-3 minute video.
- **How it was noticed:** checker agent, while going through SPEC.md's "Done when" list. That item failed.
- **How it was fixed:** wrote the README: what the app is, how to run it from Android Studio and from the command line, and a clearly marked TODO line for the video link, which we fill in after recording.
