# FIT – Home‑Workout Companion

## Overview
**FIT** is a premium‑styled Android application that provides home‑based workout plans with beautiful UI, dynamic animations, and a teal‑centric design.  The app stores user profiles, workout logs, and analytics locally using **Room** (SQLite) and offers a rich set of exercises—all without needing any external weight equipment.

---
## Key Features
- **Home‑Only Workouts** – All plans use body‑weight movements (no dumbbells, kettlebells, etc.).
- **Dynamic UI** – Glass‑morphism cards, micro‑animations, and the Inter font for a modern look.
- **Persistent Data** – User settings, completed‑workout stats, and body‑fat trend points are saved via Room and SharedPreferences.
- **Achievements** – Badges such as *First Workout*, *7‑Day Streak*, and *100 Calories Burned*.
- **Custom Launcher Icon** – A “FIT” text icon displayed on the device’s app drawer.
- **Extensible Exercise Library** – Easily add new exercises with generated PNG assets.

---
## Project Structure
```
fit/                         # Project root
├─ app/                      # Android module
│   ├─ src/main/java/com/coresculpt/pro/
│   │   ├─ data/               # Room entities, DAO, DB, repository
│   │   │   ├─ AppDatabase.kt
│   │   │   ├─ WorkoutDao.kt
│   │   │   ├─ WorkoutEntity.kt
│   │   │   ├─ WorkoutModels.kt   # Domain models (Workout, Exercise)
│   │   │   ├─ WorkoutEntityExtensions.kt
│   │   │   └─ Repository.kt
│   │   ├─ ui/                 # Compose UI screens & components
│   │   ├─ ui/viewmodel/SharedViewModel.kt
│   │   └─ MainActivity.kt
│   ├─ res/
│   │   ├─ drawable/           # Generated exercise images (PNG)
│   │   └─ mipmap-*/            # Launcher icons (hdpi, mdpi, …)
│   ├─ AndroidManifest.xml
│   └─ build.gradle.kts       # Module Gradle file (kapt, Room deps)
├─ build.gradle.kts           # Top‑level Gradle file
├─ gradle/                     # Version catalog (libs.versions.toml)
├─ setup.sh                    # Convenience script to build & install
└─ README.md                   # <‑ **This file**
```

---
## Getting Started
### Prerequisites
- **Java 23** (or any JDK 8+ compatible).  The script already verifies your JDK version.
- **Android SDK** with command‑line tools (installed via `sdkmanager`).
- **adb** in your PATH for device communication.
- A physical Android device (API 26+ recommended) with **USB debugging** enabled.

### Build & Install
```bash
# From the project root
./setup.sh
```
The script will:
1. Verify Java, adb, and the Android SDK.
2. Accept any pending SDK licenses.
3. Sync Gradle, compile the app, and install the APK on the connected device.
4. Output a success message and prompt you to check the *FIT* icon in the app drawer.

---
## Architecture Details
### Persistence (Room)
- **Entity** – `WorkoutEntity` mirrors the `Workout` domain model and stores a JSON string (`exercisesJson`) for the list of exercises.
- **DAO** – `WorkoutDao` provides CRUD operations (`insertWorkout`, `getAllWorkouts`, `clearAll`).
- **Database** – `AppDatabase` is a singleton created via `Room.databaseBuilder` with destructive migration fallback (suitable for early development).
- **Repository** – Simple wrapper exposing suspend functions for the ViewModel.
- **Converters** – `WorkoutConverters` serialises/deserialises the list of `Exercise` objects.

### ViewModel
`SharedViewModel` loads workouts from the repository into a `mutableStateListOf<Workout>` and exposes mutableState for user settings (username, active program, stats, etc.). It also handles logging body‑fat points and persisting them via `SharedPreferences`.

---
## UI / Design System
- **Color palette** – Primary teal: `#00C7A5` (HSL 170°, 60%, 45%).  All UI components reference `Color.kt` for consistent theming.
- **Typography** – Uses the **Inter** font from Google Fonts (already added to `build.gradle.kts`).
- **Glass‑morphism** – Card backgrounds use a semi‑transparent blur (`Modifier.background(Color.White.copy(alpha = 0.12f))` with `GraphicsLayer`).
- **Micro‑animations** – Hover‑like ripple effects, animated state transitions for progress bars, and splash animations for navigation.

---
## Adding New Exercises & Assets
1. **Add a new `Exercise`** to `WorkoutModels.kt` inside the appropriate workout list.
2. **Generate an image** (PNG) for the exercise using the `generate_image` tool or any design tool.  Place the file in `app/src/main/res/drawable/`.
3. Reference the drawable name in the UI composable that renders the exercise list.

> **Tip:** If image generation quota is exhausted, you can copy an existing placeholder image and rename it to match the new exercise name.

---
## Custom Launcher Icon
The custom **FIT** icon (`fit_launcher_icon_*.png`) is automatically copied into the `mipmap‑*` directories by the build script.  If you wish to replace it:
```bash
# Replace the source PNG in the project root and re‑run
cp my_new_fit_icon.png app/src/main/res/mipmap-xxhdpi/ic_launcher.png
# ... repeat for other densities or let Android generate them.
```
The `AndroidManifest.xml` already references `@mipmap/ic_launcher`.

---
## Running Tests
The project includes unit tests under `app/src/test/java/…` and UI tests under `androidTest`.  Run them via Gradle:
```bash
./gradlew test           # Unit tests
./gradlew connectedAndroidTest   # Instrumented UI tests (requires a device)
```

---
## Future Improvements (Roadmap)
- **Dynamic achievement system** – Earn badges based on real‑time analytics.
- **Export/Import** – Backup user data to a JSON file.
- **Dark mode** – Add a complementary dark palette while preserving the premium feel.
- **More home‑workout plans** – Expand `WorkoutData.workouts` with new themed programs.

---
## License & Contributions
The code is released under the **MIT License**.  Feel free to fork, open pull requests, or submit issues on the repository.

---
**Enjoy your home‑workout journey with FIT!**
