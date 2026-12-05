# Ward Daily — وردي اليومي

Native Android app (Kotlin, Jetpack Compose, Material 3, Room, DataStore, MVVM).
Fully offline, no account, Arabic RTL, data stored only on the device.

> **Status:** source complete, **not yet compiled or run** by the author of this project
> (the generating environment had no access to the Android SDK/Gradle). Build and test it as
> described below and fix anything the compiler reports before relying on it.

## Requirements
- Android Studio Koala (2024.1) or newer (bundles JDK 17)
- Android SDK Platform 34
- Device/emulator with Android 8.0+ (API 26)

## Build the debug APK
1. Open the `WardDaily` folder in Android Studio and let Gradle sync
   (Studio creates the Gradle wrapper jar for you; `gradle-wrapper.properties` pins Gradle 8.7).
2. **Build → Build Bundle(s) / APK(s) → Build APK(s)**, or in a terminal:
   ```
   ./gradlew assembleDebug      # Windows: gradlew.bat assembleDebug
   ```
   (If `gradlew` is missing, run `gradle wrapper` once, or just use the Studio menu.)
3. Output: `app/build/outputs/apk/debug/app-debug.apk`

## Install on a phone
- **USB:** enable Developer options and USB debugging, then `adb install -r app/build/outputs/apk/debug/app-debug.apk`
- **File copy:** copy the APK to the phone, open it, and allow "Install unknown apps" for your file manager/browser when asked.
- Updating with `adb install -r` (or installing a newer APK signed with the same key) keeps all data.

## Release APK
1. Create a keystore: `keytool -genkey -v -keystore ward-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias ward-daily`
2. Copy `keystore.properties.example` to `keystore.properties` and fill it in (git-ignored).
3. `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`
   Without `keystore.properties` the release APK is built unsigned and cannot be installed.
   Keep the keystore safe: updates must be signed with the same key.

## Tests
- Unit (JVM): `./gradlew test` — streak / weekly / monthly statistics.
- Instrumented (device/emulator): `./gradlew connectedAndroidTest` — Room persistence, per-day reset, new-day records, Tasbeeh auto-complete, notes.

### Manual checklist
- [ ] Arabic text and layout are right-to-left on every screen
- [ ] Mark / unmark tasks; progress bar and counts update
- [ ] Close and reopen the app; force-stop; reboot — progress remains
- [ ] Change the device date to tomorrow: a new empty day appears, yesterday is in History
- [ ] "Reset today" asks for confirmation and leaves earlier days alone
- [ ] Airplane mode: everything works
- [ ] Enable reminders, set a time 2 minutes ahead, lock the phone, notification arrives (allow the permission on Android 13+)
- [ ] Reboot with reminders enabled: they still fire

## Architecture
```
data/db        Room entities (DailyRecord, DhikrTask, DhikrProgress, DailyNote, TasbeehSession), DAO, database
data/content   DhikrCatalog: Arabic texts, sources, Sunnah-vs-personal-target flag
data/prefs     DataStore settings (reminder times/toggles, haptics)
data/repo      DailyRepository (single source of truth, transactions)
domain         StatsCalculator (pure, unit tested)
notifications  ReminderScheduler (AlarmManager), receivers, boot re-arm
ui/*           Compose screens + one ViewModel each (Home, Tasbeeh, History, Settings)
```
- Each day is one `DailyRecord` keyed by ISO date. A new day is created automatically when the date changes
  (the date is re-checked every 20 s while the app is open and on every launch). Existing rows are never modified.
- Database has no destructive migration; add a `Migration` for any future schema change (schemas export to `app/schemas`).
- A day counts as "complete" for streaks when all 6 tasks are done.
- Reminders use inexact alarms (no special permission) and may arrive a few minutes late.

## Religious content
- `isSunnahCount = true` only for Sayyid al-Istighfar (once, Bukhari 6306) and "Subhan Allah wa bihamdihi" ×100 (Bukhari 6405 / Muslim 2691).
- The ×100 for Alhamdulillah and Astaghfirullah wa atubu ilayh, and the 5-minute evening duas, are labelled in the app as personal organisational targets.
- All hadith numbers and Arabic wording should be reviewed by a qualified person before public release.
