# NoteKeeper (Kotlin + Jetpack Compose)

Simple Google Keep–inspired notes app.

Features:

- Add, edit, delete notes
- Search by title (real-time)
- Checklist items in notes (text + checked)
- Local persistence via SharedPreferences + Gson
- Pastel UI: background `#FFE4E9`, card `#DFF6FF`, text `#333333`

## Project Structure

- `app/src/main/java/com/example/notekeeper/MainActivity.kt` — main UI
- `app/src/main/java/com/example/notekeeper/model/` — data models
- `app/src/main/java/com/example/notekeeper/ui/` — composables
- `app/src/main/java/com/example/notekeeper/Prefs.kt` — storage helper
- `app/src/main/java/com/example/notekeeper/Colors.kt` — color definitions

## Build & Run

Open in Android Studio and run.
Or use Gradle from terminal:

```powershell
# In project root
./gradlew.bat assembleDebug
./gradlew.bat installDebug
```

Min SDK: 24; Compose Material3; Kotlin 1.9.22.
