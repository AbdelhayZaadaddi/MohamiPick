# MohamiPick documentation

MohamiPick is an Android app (Java, XML layouts, SQLite) for booking a consultation with a lawyer.
These pages explain what each file does and which other files it works with.

For diagrams, search and the Android functions to know, open [index.html](index.html) in a browser.

## Where to look

| I want to understand... | Read |
|---|---|
| What happens when a user logs in, books, chats, leaves a review | [workflow.md](workflow.md) |
| A screen (`...Activity.java`) | [activities.md](activities.md) |
| How a list is displayed | [adapters.md](adapters.md) |
| The objects passed around (`Avocat`, `RendezVous`...) | [models.md](models.md) |
| The tables and the SQL | [database.md](database.md) |
| How the app remembers who is logged in | [session.md](session.md) |
| Layouts, menus, colours, texts, icons | [resources.md](resources.md) |
| Gradle, the manifest, the tests, other root files | [project-files.md](project-files.md) |

New to the code? Read this page, then [workflow.md](workflow.md), and use the others as a reference.

## The main idea

Every screen works the same way:

```
 res/layout/*.xml          what the screen looks like
        |
        v
 activities/  ----asks---->  database/  ----SQL---->  mohamipick.db
        ^                        |
        |                        | returns objects
        |                        v
        +--------------------  models/
        |
        | gives the list of models
        v
 adapters/  ---- fills one res/layout/item_*.xml per row
```

1. An **activity** loads its layout and reacts to clicks.
2. It asks a **database** class (for example `AvocatTable`) for data.
3. The database class runs the SQL and returns **models** (for example a list of `Avocat`).
4. An **adapter** displays the list, one row at a time.

`session/` sits beside this: any screen can ask it who is logged in.

## Folder map

```
MohamiPick/
├── app/
│   ├── build.gradle.kts            app settings and libraries
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml list of screens, first screen to open
│       │   ├── java/com/example/mohamipick/
│       │   │   ├── activities/     the screens
│       │   │   ├── adapters/       the lists
│       │   │   ├── models/         the objects
│       │   │   ├── database/       SQLite: one class per table
│       │   │   └── session/        who is logged in
│       │   └── res/
│       │       ├── layout/         screens, rows and dialog in XML
│       │       ├── menu/           bottom navigation bars, one per role
│       │       ├── values/         texts, colours, sizes, styles, themes
│       │       ├── color/          colours that change when selected
│       │       ├── drawable/       icons (ic_) and backgrounds (bg_)
│       │       ├── mipmap-*/       the app icon
│       │       └── xml/            Android backup settings
│       ├── test/                   tests that run on the computer
│       └── androidTest/            tests that run on a phone or emulator
├── gradle/                         library versions, Gradle wrapper
├── docs/                           this documentation
├── livrables_F8_F9/                report and demo video for F8 and F9
└── README.md                       short presentation and demo accounts
```

## Feature numbers

Comments, file names and commits use these codes.

| Code | Feature | Main files |
|---|---|---|
| F1 | Login | `LoginActivity` |
| F2 | Registration | `RegisterActivity` |
| F3 | Home and lawyer search | `AccueilActivity`, `ListeAvocatsActivity` |
| F4 | Lawyer profile | `ProfilAvocatActivity` |
| F5 | Booking and confirmation | `ReservationActivity`, `ConfirmationRdvActivity` |
| F6 | My appointments | `MesRendezVousActivity` |
| F7 | Consultation (chat, call, video) | `ConsultationActivity` |
| F8 | Reviews | `AvisActivity` |
| F9 | User profile | `ProfilUtilisateurActivity` |

The lawyer and admin spaces have no number. In `strings_f8_f9.xml` the two comments are swapped
(it says F8 for the profile and F9 for reviews); the Java code uses the numbers above.

## French words used in the code

| French | English |
|---|---|
| accueil | home |
| avis / note | review / rating |
| avocat | lawyer |
| créneau | time slot |
| demande | request |
| espace | space (a role's area) |
| motif | reason for the appointment |
| rendez-vous (rdv) | appointment |
| statut | status |
| utilisateur | user |
