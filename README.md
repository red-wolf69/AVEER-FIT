# AVEER FIT — Android starter project

A native Android starter app built with Kotlin and Jetpack Compose. It includes Home, Diet, Workout, Progress and Profile screens with a dark/lime visual theme.

## Build
1. Install Android Studio (current stable) and Android SDK 35.
2. Open this folder (`AVEER_FIT`) in Android Studio.
3. Let Gradle sync complete.
4. Run on an Android device or emulator (Android 8.0 / API 26 or newer).

To create an APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Important current limitations
- This is a starter implementation, not a production release.
- Profile and progress entries are currently in-memory and reset after closing the app.
- No account system, cloud sync, AI food-photo analysis, push reminders, barcode scanner, or backend is connected.
- Nutrition figures are broad starter guidance, not a calculated prescription. Personalize after entering exact height, weight, diet, activity and relevant health information.
- Exercise plan is a general template; adapt to training experience, equipment and recovery.

## Next development steps
1. Add persistent local storage (Room/DataStore).
2. Add a real calorie/protein calculator and meal portion editor.
3. Add workout history, exercise library and progress charts.
4. Add optional notifications and secure backup.
5. Add a backend/AI service only with explicit privacy and API-key handling.
