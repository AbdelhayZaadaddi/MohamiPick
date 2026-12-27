# `session/` - who is logged in

File: [Session.java](../app/src/main/java/com/example/mohamipick/session/Session.java)

`Session` remembers the logged-in user, even after the app is closed. It only saves the user's **id**, in a small
`SharedPreferences` file named `session`. The rest is read from the database, so it is always up to date.

| Method | Does | Used by |
|---|---|---|
| `getUtilisateur()` | the logged-in account, or null | Login, Accueil, AvocatAccueil, Consultation, ProfilUtilisateur, AjouterAdmin, `BarreNavigation` |
| `getId()` | only the id, or -1 | Reservation, MesRendezVous, Avis, AvocatAccueil |
| `connecter()` | saves the id and opens the role's home screen | Login, Register |
| `ecranAccueil(role)` | which home screen for which role | `connecter()`, `BarreNavigation` |
| `deconnecter()` | clears the id and opens the login | ProfilUtilisateur (log out, delete account) |

| Role | Home screen |
|---|---|
| `CLIENT` | `AccueilActivity` |
| `AVOCAT` | `AvocatAccueilActivity` |
| `ADMIN` | `AdminAccueilActivity` |

Logging in and out clears the previous screens (`FLAG_ACTIVITY_CLEAR_TASK`), so the Back button cannot return to them.

**Connected to**: `UtilisateurTable` (reads the account), `Utilisateur` (the role), the login and the three home screens.
