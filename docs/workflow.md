# How the app works, step by step

- [Screen map](#screen-map)
- [1. Starting the app and logging in](#1-starting-the-app-and-logging-in)
- [2. Registering](#2-registering)
- [3. Client: finding a lawyer](#3-client-finding-a-lawyer)
- [4. Client: booking](#4-client-booking)
- [5. Lawyer: accepting or refusing](#5-lawyer-accepting-or-refusing)
- [6. Client: cancelling or moving an appointment](#6-client-cancelling-or-moving-an-appointment)
- [7. Consultation](#7-consultation)
- [8. Review](#8-review)
- [9. Profile](#9-profile)
- [10. Admin](#10-admin)
- [Life of an appointment](#life-of-an-appointment)
- [Data passed between screens](#data-passed-between-screens)
- [Known limits](#known-limits)

## Screen map

```
LoginActivity <----> RegisterActivity
     |                     |
     +--- Session.connecter() opens the home screen of the role
     |
     +-- CLIENT --> AccueilActivity
     |                +--> ListeAvocatsActivity --+
     |                +---------------------------+--> ProfilAvocatActivity
     |                |                                   --> ReservationActivity
     |                |                                   --> ConfirmationRdvActivity
     |                |                                   --> MesRendezVousActivity
     |                +--> MesRendezVousActivity
     |                |       +--> ConsultationActivity --> AvisActivity --> AccueilActivity
     |                |       +--> AvisActivity
     |                +--> ProfilUtilisateurActivity
     |
     +-- AVOCAT --> AvocatAccueilActivity
     |                +--> ConsultationActivity
     |                +--> ProfilUtilisateurActivity
     |
     +-- ADMIN ---> AdminAccueilActivity
                      +--> AjouterAdminActivity
                      +--> ProfilUtilisateurActivity
```

## 1. Starting the app and logging in

1. Android opens `LoginActivity`, because the manifest marks it as the launcher screen.
2. `LoginActivity` calls `Session.getUtilisateur()`. If someone is already logged in, it goes straight to step 5.
3. Otherwise the user types an email and password and taps "Se connecter".
4. `UtilisateurTable.connecter()` hashes the password (SHA-256) and looks for a row with that email and hash.
   Nothing found: the message "E-mail ou mot de passe incorrect" appears.
5. `Session.connecter()` saves the user id, then `Session.ecranAccueil()` picks the home screen from the role.
   The previous screens are cleared, so the Back button does not return to the login.

The role comes from the account in the database. The user never chooses it at login.

The first time the database is opened, `DatabaseHelper.onCreate()` creates the tables and the demo data.

## 2. Registering

1. `RegisterActivity` offers Client or Avocat. Choosing Avocat shows three more fields: speciality, city, price.
2. `inscrire()` checks the name, email, phone, password length (6 minimum) and confirmation.
3. `UtilisateurTable.ajouter()` creates the account. It returns `-1` if the email is already used.
4. For a lawyer, `AvocatTable.ajouter()` also creates the public profile, **with the same id** as the account.
5. `Session.connecter()` logs the new user in.

An admin cannot register here: see [section 10](#10-admin).

## 3. Client: finding a lawyer

1. `AccueilActivity` shows the first 3 lawyers and the next appointment. It reloads them in `onResume()`,
   so they are up to date when the user comes back.
2. Tapping a speciality, "Voir tout" or searching opens `ListeAvocatsActivity`, with the speciality or keyword in the Intent.
3. `ListeAvocatsActivity` loads all lawyers once, then `filtrer()` keeps those matching the selected chip
   and the typed text. `Avocat.correspond()` ignores capitals and accents.
4. Tapping a lawyer runs the click in `AvocatAdapter`, which opens `ProfilAvocatActivity` with the lawyer's id.
5. `ProfilAvocatActivity` reads the lawyer and the 10 latest reviews from the database.

## 4. Client: booking

1. "Réserver" opens `ReservationActivity` with the lawyer's id.
2. The screen starts on tomorrow, or Monday if tomorrow is a weekend day.
3. `RendezVousTable.getCreneauxLibres()` returns the free slots of that day. A slot is free when:
   - it is inside opening hours (`RendezVous.isCreneauOuvert()`: Monday to Friday, 9h-12h and 14h-18h),
   - it is in the future,
   - the lawyer has no pending or confirmed appointment less than one hour away.
4. The user picks a slot, a type (office, call, video) and types a reason.
5. `RendezVousTable.ajouter()` checks again that the slot is free, then saves with status `EN_ATTENTE`.
   Both happen in one transaction. If the slot was taken meanwhile, it returns `-1` and the slots are refreshed.
6. `ConfirmationRdvActivity` shows the summary, then leads to `MesRendezVousActivity`.

## 5. Lawyer: accepting or refusing

1. `AvocatAccueilActivity` loads all the lawyer's appointments and `afficher()` filters them by tab:

   | Tab | Shows |
   |---|---|
   | Demandes | upcoming, `EN_ATTENTE` |
   | Agenda | upcoming, `CONFIRME` |
   | Historique | everything else (finished or cancelled) |

2. `DemandeAdapter` shows the buttons and reports clicks to the activity through its `Listener`.
3. Accepter calls `RendezVousTable.confirmer()`. Refuser asks for confirmation, then calls `annuler()`.
4. Discuter (confirmed appointments only) opens `ConsultationActivity`.

## 6. Client: cancelling or moving an appointment

1. `MesRendezVousActivity` has two tabs: upcoming (`getAVenir()`) and past (`getPasses()`).
2. `RendezVousAdapter` decides which buttons each appointment gets:

   | Situation | Buttons |
   |---|---|
   | Active, not started | Annuler, Reporter |
   | Active and confirmed | Discuter |
   | Finished, no review yet | Donner un avis |

3. Annuler asks for confirmation, then calls `RendezVousTable.annuler()`.
4. Reporter opens a date picker then a time picker. `verifierDate()` checks the new date and
   `reporter()` saves it. The status goes back to `EN_ATTENTE`: the lawyer must accept again.

## 7. Consultation

`ConsultationActivity` is shared by the client and the lawyer. The variable `moiAvocat` says who is looking,
and the screen shows the name of the other person.

- **Message**: saved by `MessageTable.ajouter()`, then added to the list on screen.
- **Document**: the user picks a file, but only its **name** is saved. The file itself is not sent.
- **Call**: opens the phone's dialler with the other person's number.
- **Video**: opens `https://meet.jit.si/MohamiPick-RDV-<id>` in the browser. Both people get the same link
  because it uses the appointment id.
- **Terminer**: visible once the start time has passed. Sets the status to `TERMINE`.
  A client is then sent to `AvisActivity`; a lawyer just leaves the screen.

## 8. Review

1. `AvisActivity` opens from the end of a consultation or from "Donner un avis" in the past appointments.
2. It closes immediately if the appointment already has a review.
3. The user gives 1 to 5 stars (required), and optionally liked points, a comment and anonymity.
4. `AvisTable.ajouter()` saves the review **and** updates the lawyer's average, in one transaction:
   `new average = (old average x number of reviews + new rating) / (number + 1)`.
5. The user returns to `AccueilActivity`. The lawyer's profile shows the new rating next time it is opened.

## 9. Profile

`ProfilUtilisateurActivity` is shared by the three roles. The theme colour changes with the role, and only the client
sees the statistics and "Mes rendez-vous".

- **Edit**: `UtilisateurTable.modifier()` updates the account and, for a lawyer, the public profile too.
- **Password**: the dialog checks the current password before saving the new one.
- **Notifications**: the two switches are saved but no notification is ever sent.
- **Log out**: `Session.deconnecter()` clears the session and opens the login.
- **Delete**: `UtilisateurTable.supprimer()` removes the account, its appointments and messages.
  The last admin cannot be deleted.

## 10. Admin

1. `AdminAccueilActivity` lists all accounts or all appointments, depending on the tab. It is read-only.
2. "Ajouter un administrateur" opens `AjouterAdminActivity`, which first checks that the user really is an admin.

The first admin is a demo account created by `DatabaseHelper`.

## Life of an appointment

```
   booking
      |
      v
 EN_ATTENTE ---- lawyer accepts ----> CONFIRME ---- "Terminer", or 1 h after start ----> TERMINE
   |    ^                              |    |                                              |
   |    +------- client moves it ------+    |                                              v
   |                                        |                                     one review possible
   +--> ANNULE <----------------------------+
        client cancels (from either status), lawyer refuses a request,
        or a request was never accepted 1 h after its start
```

The automatic changes are in `RendezVousTable.cloturerPasses()`, which runs before every read through `lire()`.
There is no background task.

## Data passed between screens

Screens pass an **id**, and the next screen reads the object from the database again.

| From | To | Extras |
|---|---|---|
| `AccueilActivity` | `ListeAvocatsActivity` | `EXTRA_SPECIALITE`, `EXTRA_MOT_CLE` (either can be null) |
| `AvocatAdapter` | `ProfilAvocatActivity` | `EXTRA_AVOCAT_ID` |
| `ProfilAvocatActivity` | `ReservationActivity` | `EXTRA_AVOCAT_ID`, `EXTRA_PRIX` (never read) |
| `ReservationActivity` | `ConfirmationRdvActivity` | `EXTRA_RDV_ID` |
| `MesRendezVousActivity` | `ConsultationActivity` | `EXTRA_RDV_ID`, `EXTRA_AVOCAT_ID` (never read) |
| `AvocatAccueilActivity` | `ConsultationActivity` | `EXTRA_RDV_ID` |
| `ConsultationActivity` | `AvisActivity` | `EXTRA_RDV_ID`, `EXTRA_AVOCAT_ID` (never read) |
| `MesRendezVousActivity` | `AvisActivity` | `EXTRA_RDV_ID` |
| `BarreNavigation` | home screen of the role | `EXTRA_ONGLET` (the tab to open) |

## Known limits

- The database is on the phone. Two phones do not share accounts, appointments or messages.
- A message sent by the other person only appears when the conversation is reopened.
- Moving an appointment refuses the past, weekends and conflicts, but **not** hours outside 9h-12h / 14h-18h.
  A first booking does respect them.
- "Mot de passe oublié" and the Google button on the registration screen only show "Pas encore disponible".
