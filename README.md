# MohamiPick

Application Android (Java) pour réserver une consultation avec un avocat.

## Structure du code

Tout le code est dans `app/src/main/java/com/example/mohamipick/`.

| Dossier | Contenu | Exemple |
|---|---|---|
| `activities/` | Les écrans | `LoginActivity`, `ReservationActivity` |
| `adapters/` | Ce qui affiche les listes (RecyclerView) | `AvocatAdapter` |
| `models/` | Les objets de l'application | `Avocat`, `RendezVous`, `Message` |
| `database/` | La base de données SQLite | `DatabaseHelper`, `AvocatTable` |

Principe : un **écran** demande les données à une classe **database**, reçoit des **models**, et un **adapter** les affiche.

## Base de données

Fichier `mohamipick.db`, avec 3 tables :

| Table | Colonnes principales | Classe |
|---|---|---|
| `avocats` | id, nom, specialite, ville, prix, telephone | `AvocatTable` |
| `rendez_vous` | id, avocat_id, type, date_millis, motif, statut | `RendezVousTable` |
| `messages` | id, rdv_id, envoye, texte, document_nom, time_millis | `MessageTable` |

- `avocat_id` relie un rendez-vous à son avocat.
- `rdv_id` relie un message à son rendez-vous.
- `DatabaseHelper` crée les tables et ajoute les données d'exemple au premier lancement.

Les dates des rendez-vous d'exemple sont calculées à partir du premier lancement. Pour les remettre à zéro, effacez les données de l'application (ou désinstallez-la).

Les comptes utilisateurs et les avis ne sont pas encore enregistrés.
