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

## 4. .gitignore did not block secret files
- **What the agent got wrong:** `.gitignore:1-39`. The agent's `.gitignore` ignored `local.properties` but not `google-services.json`, `*.jks` or `*.keystore`. CLAUDE.md says secrets must never be committed, and the brief says "No secrets in git (`google-services.json`, keys)".
- **How it was noticed:** the reviewer agent's security review of the Back-button change flagged it as a pre-existing problem. Failure scenario: in A3/A4 we add Firebase and drop `google-services.json` into `app/`, or make a signing key for release. A plain `git add .` would then commit it, and it would stay in the history even if we deleted it later.
- **How it was fixed:** added `google-services.json`, `*.jks` and `*.keystore` to `.gitignore`, under a "Secrets" comment. Checked with `git check-ignore -v --no-index app/google-services.json release.jks my.keystore`: all three now match `.gitignore:42-44`.

## 5. `.claude/settings.local.json` was ignored only on one computer
- **What the agent got wrong:** `.gitignore`. The agent relied on `.claude/settings.local.json` being ignored, but only one partner's global git ignore (`~/.config/git/ignore`) covered it. The repo's own `.gitignore` did not.
- **How it was noticed:** the reviewer agent ran `git check-ignore -v .claude/settings.local.json`, and the match came from the global ignore file, not from the repo. Failure scenario: the other partner clones the repo and runs `git add .`. Their personal Claude Code settings (local permissions and paths) would get committed.
- **How it was fixed:** added `.claude/settings.local.json` to the repo's `.gitignore` (line 47). `git check-ignore -v --no-index` now reports `.gitignore:47` as the match.

## 6. Comment in NewItemActivity described the wrong line
- **What the agent got wrong:** `app/src/main/java/com/example/lostfound/NewItemActivity.kt:39`. When the agent added the Back button, it left the comment "After saving, close this screen and go back to the list." above the whole `NewItemScreen(...)` call. That call now passes two callbacks, `onSaved` and `onBackClick`, so the comment looked like it applied to both, including Back, which saves nothing.
- **How it was noticed:** the reviewer agent's review of the Back-button change. We have to be able to explain every line. A wrong comment points the reader at the wrong line and suggests that Back saves.
- **How it was fixed:** moved the comment down so it sits right above `onSaved = { finish() }`. Back keeps its own comment above `onBackClick`.
