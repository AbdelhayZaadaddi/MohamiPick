# `database/` - SQLite

Folder: [app/src/main/java/com/example/mohamipick/database/](../app/src/main/java/com/example/mohamipick/database/)

All the SQL is here. One class creates the database, then there is one class per table.

| File | Table | Used by |
|---|---|---|
| [DatabaseHelper](../app/src/main/java/com/example/mohamipick/database/DatabaseHelper.java) | creates all 5 | the 5 `...Table` classes |
| [UtilisateurTable](../app/src/main/java/com/example/mohamipick/database/UtilisateurTable.java) | `utilisateurs` | `Session`, Login, Register, ProfilUtilisateur, AdminAccueil, AjouterAdmin |
| [AvocatTable](../app/src/main/java/com/example/mohamipick/database/AvocatTable.java) | `avocats` | Register, Accueil, ListeAvocats, ProfilAvocat, Reservation |
| [RendezVousTable](../app/src/main/java/com/example/mohamipick/database/RendezVousTable.java) | `rendez_vous` | Accueil, Reservation, Confirmation, MesRendezVous, Consultation, Avis, ProfilUtilisateur, AvocatAccueil, AdminAccueil |
| [MessageTable](../app/src/main/java/com/example/mohamipick/database/MessageTable.java) | `messages` | Consultation |
| [AvisTable](../app/src/main/java/com/example/mohamipick/database/AvisTable.java) | `avis` | Avis, ProfilAvocat, ProfilUtilisateur, MesRendezVous (through `RendezVousAdapter`) |

## Tables and links

```
utilisateurs (id) ----- same id ----- avocats (id)
     |                                   |
     | client_id                         | avocat_id
     +-----------> rendez_vous <---------+
                     (id)
                      | rdv_id
              +-------+--------+
              v                v
          messages           avis   (one per appointment; also has client_id and avocat_id)
```

| Table | Columns |
|---|---|
| `utilisateurs` | id, nom, email (unique), telephone, mot_de_passe (hash), role |
| `avocats` | id, nom, specialite, specialite_detail, ville, note, nb_avis, prix, telephone, experience, langues |
| `rendez_vous` | id, client_id, avocat_id, type, date_millis, motif, statut |
| `messages` | id, rdv_id, envoye, texte, document_nom, time_millis |
| `avis` | id, rdv_id (unique), client_id, avocat_id, note, points, commentaire, anonyme, date_millis |

- Dates are numbers: milliseconds since 1970.
- Booleans are 0 or 1, since SQLite has no boolean type.
- The links are not declared as foreign keys. The Java code keeps them consistent, mainly in `UtilisateurTable.supprimer()`.
- A lawyer's name and phone are in both `utilisateurs` and `avocats`. `UtilisateurTable.modifier()` updates both.

## DatabaseHelper
- `getInstance()`: one shared connection for the whole app.
- `onCreate()`: runs once, on first use. Creates the tables and the demo data: 1 admin, 1 client, 6 lawyers and
  5 appointments. The demo passwords are in the [main README](../README.md).
- `onUpgrade()`: runs when `VERSION` increases. From 2 to 3 it only adds `avis`; otherwise it **deletes everything** and starts again.

If you change a table, increase `VERSION`, or uninstall the app. Otherwise phones that already have the app keep the old tables.

## UtilisateurTable
| Method | Does |
|---|---|
| `ajouter()` | creates an account, `-1` if the email exists |
| `connecter()` | returns the account if the email and password match, else null |
| `getById()`, `getTous()` | read accounts |
| `modifier()` | changes name, email, phone; false if the email is taken |
| `verifierMotDePasse()`, `changerMotDePasse()` | password change |
| `supprimer()` | deletes the account, its appointments and messages; false for the last admin |
| `valeurs()` | prepares a row; also used by `DatabaseHelper` |
| `hacher()`, `normaliser()` | SHA-256 of the password; email in lower case without spaces |

Deleting a lawyer also deletes their profile and reviews. Deleting a client keeps their reviews, shown as "Client anonyme".

## AvocatTable
| Method | Does |
|---|---|
| `getTous()`, `getById()` | read lawyers |
| `ajouter()` | creates the profile of a newly registered lawyer, with default experience and languages |

## RendezVousTable
| Method | Does |
|---|---|
| `getCreneauxLibres()` | free slots for one lawyer and one day |
| `ajouter()` | books, or returns `-1` if the slot is taken |
| `verifierDate()` | used when **moving** an appointment: returns an error message, or null if the date is fine |
| `getAVenir()`, `getPasses()` | a client's appointments |
| `getPourAvocat()`, `getTous()`, `getById()` | for the lawyer, the admin, one appointment |
| `confirmer()`, `annuler()`, `terminer()` | change the status |
| `reporter()` | changes the date and returns to `EN_ATTENTE` |
| `cloturerPasses()` | one hour after the start: confirmed becomes finished, never accepted becomes cancelled |
| `lire()` | runs every read, after calling `cloturerPasses()` |

The `SELECT` joins three tables, so a `RendezVous` already contains the names and phones of both people.

## MessageTable
`getMessages(rdvId)` reads a conversation in order; `ajouter()` adds a message.

## AvisTable
| Method | Does |
|---|---|
| `ajouter()` | saves the review and updates the lawyer's average; false if one already exists |
| `existe()` | does this appointment have a review? |
| `compterParClient()` | number of reviews, for the profile statistics |
| `getRecents()` | the lawyer's 10 latest reviews |

## Transactions
`beginTransaction()` ... `setTransactionSuccessful()` ... `endTransaction()` means "all or nothing". It is used when several
steps must succeed together: booking a slot, saving a review with the average, editing or deleting an account.
