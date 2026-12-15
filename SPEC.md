# SPEC: Lost & Found App (Assignment 2)

A simple Android lost and found board, written in Kotlin with Jetpack Compose. Course 681180, Colman College. A3 and A4 build on this app.

## Data

An **Item** has:

| Field | Type | Notes |
| --- | --- | --- |
| `id` | String | Entered by the user and editable. Must be unique and not empty. |
| `title` | String | Not empty. |
| `phone` | String | Contact phone. |
| `location` | String | Where it was lost or found. |
| `isReturned` | Boolean | Starts as `false`. |
| picture | drawable | The same static image in `res/drawable` for every item. |

The "database" is an in-memory model (a singleton object that holds a mutable list), as taught in class. No Room, no files, no network: the data is gone when the app closes.

## Screens

Each screen is its own `Activity` with Compose UI. Screens open each other with an `Intent` and pass the item's id as an extra.

1. **Items list** (launcher): a `LazyColumn` of all items. Each row shows the picture, title, id and a returned checkbox. Tapping the checkbox toggles `isReturned` in the model. Tapping the row opens Item details. A button opens New item.
2. **New item**: fields for title, id, phone and location. Save adds the item to the model and returns to the list. It shows an error if the id is empty or already used.
3. **Item details**: shows all fields of the selected item and its returned status. An Edit button opens Edit item.
4. **Edit item**: every field can be changed, including the id and returned status. Save updates the item found by its **original** id, so changing the id doesn't lose or duplicate the item. The new id must still be unique. Delete removes the item. After Save or Delete, the list and details screens show the current data (they reload from the model in `onResume` / when they're shown again).

## Out of scope

Camera, gallery, persistence, login, Firebase, ViewModels and Navigation Compose (each screen is an Activity).

## Done when

- [ ] All 4 screens work as described, and the list reflects every add, edit, toggle and delete.
- [ ] Editing the id updates the right item, and there are no duplicate ids.
- [ ] `./gradlew assembleDebug` builds, and no secrets are in git.
- [ ] `CLAUDE.md`, `REVIEW_LOG.md` (3+ agent mistakes) and `README.md` (how to run it, plus a link to a 1-3 min video) are written.
- [ ] Git tag `a2` is on the submitted commit.
