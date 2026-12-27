# Project files and tests

## App settings

| File | Does |
|---|---|
| [AndroidManifest.xml](../app/src/main/AndroidManifest.xml) | declares every screen, the first one to open (`LoginActivity`), the app name, icon and themes. A new activity must be added here or the app crashes when opening it. |
| [app/build.gradle.kts](../app/build.gradle.kts) | app id, Android versions (minimum 24, target 37), Java 11, libraries |
| [build.gradle.kts](../build.gradle.kts) | settings common to all modules; only declares the Android plugin |
| [settings.gradle.kts](../settings.gradle.kts) | project name, `:app` module, where to download libraries |
| [gradle/libs.versions.toml](../gradle/libs.versions.toml) | version of each library, used by `build.gradle.kts` as `libs.xxx` |
| [gradle.properties](../gradle.properties) | memory and options for Gradle |
| `gradle/gradle-daemon-jvm.properties` | Java version used by Gradle (generated) |
| `gradle/wrapper/`, `gradlew`, `gradlew.bat` | run the right Gradle version without installing it (generated) |
| [rules.keep](../app/src/main/keepRules/rules.keep) | rules for the release build; empty template |
| `local.properties` | path to the Android SDK on this computer; not in Git |
| `.gitignore`, `app/.gitignore` | files Git ignores |
| `.idea/` | Android Studio settings |
| `build/`, `app/build/`, `.gradle/` | generated files; not in Git, can be deleted |

## Libraries

| Library | Used for |
|---|---|
| appcompat, activity-ktx | base of the screens, `EdgeToEdge`, file picker |
| material | buttons, chips, tabs, dialogs, bottom bar |
| recyclerview | lists |
| constraintlayout | layouts |
| junit, ext-junit, espresso-core | tests |

SQLite is part of Android, so it needs no library.

## Tests

| File | Runs on | Checks |
|---|---|---|
| [CreneauTest](../app/src/test/java/com/example/mohamipick/CreneauTest.java) | computer | opening hours, `RendezVous.isCreneauOuvert()` |
| [ReservationTest](../app/src/androidTest/java/com/example/mohamipick/ReservationTest.java) | phone or emulator | F5: slot conflicts, free slots, booking from the screen |
| [ProfilAvocatTest](../app/src/androidTest/java/com/example/mohamipick/ProfilAvocatTest.java) | phone or emulator | F4: details, rating and reviews; unknown lawyer |
| [AvisProfilTest](../app/src/androidTest/java/com/example/mohamipick/AvisProfilTest.java) | phone or emulator | F8 and F9: review, average, profile editing, password, deletion |
| [ExampleInstrumentedTest](../app/src/androidTest/java/com/example/mohamipick/ExampleInstrumentedTest.java) | phone or emulator | template test: the app id |

The phone tests use the app's real database: they create their own accounts, then delete them.

```
./gradlew test                    tests on the computer
./gradlew connectedAndroidTest    tests on a connected phone or emulator
```

## Documents

| File | Contains |
|---|---|
| [README.md](../README.md) | short presentation in French, demo accounts, appointment rules |
| `Fiche_Conception_GX_12_3.pdf` | the design sheet |
| `livrables_F8_F9/` | PDF report and demo video for F8 and F9 |
| `docs/` | this documentation |
