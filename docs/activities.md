# `activities/` - the screens

Folder: [app/src/main/java/com/example/mohamipick/activities/](../app/src/main/java/com/example/mohamipick/activities/)

An activity is one screen. Each one must be declared in [AndroidManifest.xml](../app/src/main/AndroidManifest.xml).

Most of them follow the same order in `onCreate()`: load the layout with `setContentView()`, add margins so the content
is not hidden by the system bars or keyboard, read the Intent, load the data, then set the clicks.
Screens whose data can change while they are hidden reload it in `onResume()`.

## Summary

| File | Role | Layout | Opened from |
|---|---|---|---|
| [LoginActivity](#loginactivity-f1) | everyone | `activity_login` | app start, logout |
| [RegisterActivity](#registeractivity-f2) | everyone | `activity_register` | Login |
| [AccueilActivity](#accueilactivity-f3) | client | `activity_accueil` | `Session`, bottom bar, Avis |
| [ListeAvocatsActivity](#listeavocatsactivity-f3) | client | `activity_liste_avocats` | Accueil |
| [ProfilAvocatActivity](#profilavocatactivity-f4) | client | `activity_profil_avocat` | `AvocatAdapter` |
| [ReservationActivity](#reservationactivity-f5) | client | `activity_reservation` | ProfilAvocat |
| [ConfirmationRdvActivity](#confirmationrdvactivity-f5) | client | `activity_confirmation_rdv` | Reservation |
| [MesRendezVousActivity](#mesrendezvousactivity-f6) | client | `activity_mes_rendez_vous` | Accueil, Confirmation, profile, bottom bar |
| [ConsultationActivity](#consultationactivity-f7) | client, lawyer | `activity_consultation` | MesRendezVous, AvocatAccueil |
| [AvisActivity](#avisactivity-f8) | client | `activity_avis` | Consultation, MesRendezVous |
| [ProfilUtilisateurActivity](#profilutilisateuractivity-f9) | all three | `activity_profil_utilisateur` | bottom bar |
| [AvocatAccueilActivity](#avocataccueilactivity) | lawyer | `activity_espace` | `Session`, bottom bar |
| [AdminAccueilActivity](#adminaccueilactivity) | admin | `activity_espace` | `Session`, bottom bar |
| [AjouterAdminActivity](#ajouteradminactivity) | admin | `activity_ajouter_admin` | AdminAccueil |
| [BarreNavigation](#barrenavigation) | all three | none: it is a helper, not a screen | MesRendezVous, ProfilUtilisateur |

## Login and registration

### LoginActivity (F1)
File: [LoginActivity.java](../app/src/main/java/com/example/mohamipick/activities/LoginActivity.java)

- **Does**: logs the user in, or skips the form if someone is already logged in.
- **Uses**: `UtilisateurTable.connecter()`, `Session`.
- **Leads to**: the home screen of the role (through `Session`), or `RegisterActivity`.

### RegisterActivity (F2)
File: [RegisterActivity.java](../app/src/main/java/com/example/mohamipick/activities/RegisterActivity.java)

- **Does**: creates a client or lawyer account and logs it in.
- **Uses**: `UtilisateurTable.ajouter()`, `AvocatTable.ajouter()` (lawyers only), `Session`,
  `Utilisateur.nettoyerTelephone()` and `telephoneValide()`.
- **Key method**: `inscrire(boolean avocat)` checks every field, then saves.
- **Good to know**: adds "Me " before a lawyer's name when missing. The speciality list comes from the
  `specialites` array in `strings.xml`.

## Client screens

### AccueilActivity (F3)
File: [AccueilActivity.java](../app/src/main/java/com/example/mohamipick/activities/AccueilActivity.java)

- **Does**: client home: search, 6 specialities, 3 recommended lawyers, next appointment.
- **Uses**: `AvocatTable`, `RendezVousTable.getAVenir()`, `AvocatAdapter`, `Session`.
- **Leads to**: `ListeAvocatsActivity`, `ProfilAvocatActivity` (through the adapter), `MesRendezVousActivity`,
  `ProfilUtilisateurActivity`.
- **Good to know**: "recommended" means the first 3 lawyers by id, not the best rated. The appointment card is hidden
  when there is none. This screen sets up its own bottom bar instead of using `BarreNavigation`.

### ListeAvocatsActivity (F3)
File: [ListeAvocatsActivity.java](../app/src/main/java/com/example/mohamipick/activities/ListeAvocatsActivity.java)

- **Does**: lists the lawyers and filters them by speciality chip and keyword.
- **Receives**: `EXTRA_SPECIALITE`, `EXTRA_MOT_CLE`.
- **Uses**: `AvocatTable.getTous()`, `AvocatAdapter`, `Avocat.correspond()`.
- **Key method**: `filtrer()`, called on every chip or text change.
- **Good to know**: the chip text must be identical to `Avocat.specialite` for the filter to work.

### ProfilAvocatActivity (F4)
File: [ProfilAvocatActivity.java](../app/src/main/java/com/example/mohamipick/activities/ProfilAvocatActivity.java)

- **Does**: shows a lawyer's details, rating and latest reviews.
- **Receives**: `EXTRA_AVOCAT_ID`. Closes if the lawyer does not exist.
- **Uses**: `AvocatTable.getById()`, `AvisTable.getRecents()`, `AvisActivity.afficherAvis()` to draw the reviews.
- **Leads to**: `ReservationActivity`.

### ReservationActivity (F5)
File: [ReservationActivity.java](../app/src/main/java/com/example/mohamipick/activities/ReservationActivity.java)

- **Does**: lets the client choose a day, a free slot, a type and a reason.
- **Receives**: `EXTRA_AVOCAT_ID`.
- **Uses**: `RendezVousTable.getCreneauxLibres()` and `ajouter()`, `AvocatTable`, `Session.getId()`.
- **Key methods**: `afficherCreneaux()` creates one chip per free slot; `confirmer()` checks and saves.
- **Good to know**: each chip keeps its start time in its tag. The day and slot survive a screen rotation thanks to
  `onSaveInstanceState()`.
- **Leads to**: `ConfirmationRdvActivity`.

### ConfirmationRdvActivity (F5)
File: [ConfirmationRdvActivity.java](../app/src/main/java/com/example/mohamipick/activities/ConfirmationRdvActivity.java)

- **Does**: shows the summary of the new appointment.
- **Receives**: `EXTRA_RDV_ID`.
- **Uses**: `RendezVousTable.getById()`.
- **Leads to**: `MesRendezVousActivity`.

### MesRendezVousActivity (F6)
File: [MesRendezVousActivity.java](../app/src/main/java/com/example/mohamipick/activities/MesRendezVousActivity.java)

- **Does**: lists upcoming and past appointments; cancels and moves them.
- **Uses**: `RendezVousTable`, `RendezVousAdapter` (it implements its `Listener`), `AvisTable`, `BarreNavigation`, `Session`.
- **Key methods**: `refresh()` reloads the current tab; `onAnnuler()`, `onReporter()`, `onRejoindre()`,
  `onDonnerAvis()` answer the buttons of a row.
- **Leads to**: `ConsultationActivity`, `AvisActivity`.

### AvisActivity (F8)
File: [AvisActivity.java](../app/src/main/java/com/example/mohamipick/activities/AvisActivity.java)

- **Does**: lets the client rate a finished consultation.
- **Receives**: `EXTRA_RDV_ID`.
- **Uses**: `AvisTable`, `RendezVousTable.getById()`, `Session.getId()`.
- **Key methods**: `noter()` fills the stars; `publier()` saves; `afficherAvis()` draws a list of reviews and is
  also used by `ProfilAvocatActivity`.
- **Good to know**: `afficherAvis()` needs a `list_avis` view in the layout. Both layouts have one.
- **Leads to**: `AccueilActivity`.

## Screens shared by several roles

### ConsultationActivity (F7)
File: [ConsultationActivity.java](../app/src/main/java/com/example/mohamipick/activities/ConsultationActivity.java)

- **Does**: chat, phone call, video call and end of the consultation, for the client and the lawyer.
- **Receives**: `EXTRA_RDV_ID`.
- **Uses**: `RendezVousTable`, `MessageTable`, `MessageAdapter`, `Session`.
- **Key methods**: `envoyer()`, `appeler()`, `lancerVisio()`, `confirmerFin()`.
- **Leads to**: the dialler, the browser (Jitsi Meet), `AvisActivity` (client only).

### ProfilUtilisateurActivity (F9)
File: [ProfilUtilisateurActivity.java](../app/src/main/java/com/example/mohamipick/activities/ProfilUtilisateurActivity.java)

- **Does**: shows and edits the logged-in user's account.
- **Uses**: `UtilisateurTable`, `RendezVousTable` and `AvisTable` (client statistics), `BarreNavigation`, `Session`,
  `dialog_mot_de_passe.xml`.
- **Key methods**: `modeEdition()` locks or unlocks the fields; `enregistrer()`, `changerMotDePasse()`,
  `confirmerSuppression()`.
- **Good to know**: do not confuse it with `ProfilAvocatActivity`, the public page of a lawyer. The switches are saved
  in a `preferences` file, separate from the session.

### BarreNavigation
File: [BarreNavigation.java](../app/src/main/java/com/example/mohamipick/activities/BarreNavigation.java)

- **Does**: sets up the bottom bar of `MesRendezVousActivity` and `ProfilUtilisateurActivity`, with the menu and
  colour of the role.
- **Uses**: `Session`, the three files in `res/menu/`.
- **Good to know**: when a home tab is chosen, it reopens the home screen with `EXTRA_ONGLET`. The lawyer and admin
  home screens read it in `onNewIntent()`. The three home screens set up their bar themselves.

## Lawyer space

### AvocatAccueilActivity
File: [AvocatAccueilActivity.java](../app/src/main/java/com/example/mohamipick/activities/AvocatAccueilActivity.java)

- **Does**: shows the lawyer's requests, agenda and history.
- **Uses**: `RendezVousTable`, `DemandeAdapter` (it implements its `Listener`), `Session`, `nav_avocat.xml`.
- **Key methods**: `afficher(onglet)` fills the list for a tab; `onAccepter()`, `onRefuser()`, `onDiscuter()`.
- **Leads to**: `ConsultationActivity`, `ProfilUtilisateurActivity`.

## Admin space

### AdminAccueilActivity
File: [AdminAccueilActivity.java](../app/src/main/java/com/example/mohamipick/activities/AdminAccueilActivity.java)

- **Does**: lists all accounts or all appointments.
- **Uses**: `UtilisateurTable.getTous()`, `RendezVousTable.getTous()`, `LigneAdapter`, `nav_admin.xml`.
- **Good to know**: shares `activity_espace.xml` with the lawyer home. The "add" button only shows on the Comptes tab.
- **Leads to**: `AjouterAdminActivity`, `ProfilUtilisateurActivity`.

### AjouterAdminActivity
File: [AjouterAdminActivity.java](../app/src/main/java/com/example/mohamipick/activities/AjouterAdminActivity.java)

- **Does**: creates another admin account.
- **Uses**: `UtilisateurTable.ajouter()` with the role `ADMIN`, `Session` to check the current user is an admin.
- **Leads to**: back to `AdminAccueilActivity`, which reloads its list.
