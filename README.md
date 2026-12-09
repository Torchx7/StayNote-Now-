# StayNote

**StayNote** is a customizable Android notebook, calendar planner, and shared notes app with real-time cloud sync, custom themes (including the **Stray Kids** theme), interactive widgets, drawing tools, and custom stickers.

---

## How to Download & Install StayNote on Your Android Phone

You do **not** need any coding experience to install StayNote from GitHub. Just follow these steps on your Android phone:

### Option 1: Install the Ready-to-Use App (`StayNote.apk`)

You can grab the Android installer file (`.apk`) in either of two easy places:

- **Direct download in this repository (fastest):**
  1. Open **[`releases/StayNote.apk`](releases/StayNote.apk)** in the file list above.
  2. Tap **Download raw file** (the download arrow button, or **View raw**) to save **`StayNote.apk`** to your phone.
- **Or from GitHub Releases:**
  1. On this GitHub page, tap **Releases** (on mobile, scroll down to **Releases**; on desktop, look on the right sidebar under **Releases**).
  2. Under the newest release at the top, tap **Assets** if collapsed, then tap **`StayNote.apk`** to download it.

Once **`StayNote.apk`** finishes downloading:
1. Tap **Open** on the download notification (or open your phone's **Files** / **Downloads** app and tap **`StayNote.apk`**).
2. **Allow installation (one-time Android setting):**
   - If Android says *"For your security, your phone isn't allowed to install unknown apps from this source"*:
     1. Tap **Settings** on that popup.
     2. Turn **ON** **"Allow from this source"**.
     3. Tap your phone's **Back** button once.
3. Tap **Install**, wait a few seconds, and tap **Open** to launch **StayNote**!
4. Sign in with your **Google account** so your notes, calendar reminders, themes, and stickers sync automatically across devices.

### Option 2: Download the Project Files to Your Computer

If you want to save a copy of the whole project (for example, to open in Android Studio or AI Studio):

1. Click the green **`< > Code`** button near the top of this GitHub page.
2. Click **Download ZIP**.
3. Unzip the folder on your computer to view or open the project.

### Getting Future Updates Automatically

Even though StayNote isn't on the Google Play Store, it checks this GitHub repository's **Releases** page for newer versions:
- When a new release is posted on GitHub, an **Update** banner appears on your **Notes** screen—or you can check anytime under **Studio -> App Updates (GitHub)**.
- Tap **Update** to download the new version right inside StayNote (no browser needed). The first time you update in-app, Android will ask once to turn **ON** **"Allow from this source"**, then immediately pop up the **Update** screen (all your notes, themes, calendar reminders, and stickers stay safely synced in your Google account).

---

## Features

- **Real-Time Synced Notes & Categories**: Organize notes with color-coded categories, pinned cards, grid/list views, and live multi-device sync via Cloud Firestore.
- **Collaborative Shared Notes**: Invite friends or teammates by Google email to co-edit notes, drawings, widgets, and stickers live.
- **Calendar & Smart Reminders**: Monthly calendar grid with date-pinned stickers, repeating reminders (`One-time`, `Daily`, `Weekly`), local notifications, and device calendar export.
- **Stickers & Google AI Sticker Studio**: Built-in Google-style kawaii stickers, emoji packs, a **DIY Sticker Maker** with doodle pad and color wheel, and a **Google AI Sticker Maker**.
- **Per-Note Canvas & Widgets**: Freehand drawing pad, custom paper themes (`Classic Paper`, `Lined Notebook`, `Dot Grid`, `Graph Grid`, `Pastel Glow`, `Stray Kids`), checklists, countdowns, habit trackers, focus timers, and highlight cards.
- **Theme Customizer**: Built-in themes including the **Stray Kids** wallpaper theme, HSV color wheel picker, and 6 bundled fonts.

---

## For Developers

### Project Structure

- `app/src/main/java/com/example/model/` — Domain models (`NoteItem`, `SharedNoteItem`, `ReminderItem`, `CustomStickerItem`, `CalendarDaySticker`, `AppearanceSettings`, `DateUtils`).
- `app/src/main/java/com/example/data/` — Firestore repository (`StarNoteRepository`) and error diagnostics.
- `app/src/main/java/com/example/viewmodel/` — State management (`StarNoteViewModel`).
- `app/src/main/java/com/example/ai/` — `AppCheckSetup` and `StickerAiGenerator` (Firebase AI Logic).
- `app/src/main/java/com/example/ui/` — Jetpack Compose screens and reusable components.
- `app/src/main/java/com/example/notifications/` — `ReminderScheduler` and `ReminderReceiver`.
- `firestore.rules` & `firestore.test.js` — Firestore security rules and local emulator test suite.

### Building & Testing

1. **Requirements**: JDK 11+, Android SDK (`compileSdk 36`, `minSdk 24`).
2. **Firebase Config**: Ensure `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` (`firestore_database_id`, `recaptcha_site_key`) are present. No client `GEMINI_API_KEY` is needed.
3. **Run commands**:

```bash
# Run unit and Robolectric tests
./gradlew :app:testDebugUnitTest

# Run Android Lint
./gradlew :app:lintDebug

# Build debug APK
./gradlew :app:assembleDebug

# Run Firestore rules tests
npx firebase emulators:exec --only firestore "node --test firestore.test.js"
```
