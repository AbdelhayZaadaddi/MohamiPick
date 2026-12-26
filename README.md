# MohamiPick

Application Android (Java) pour réserver une consultation avec un avocat.

## Les 3 types d'utilisateurs

| Rôle | Comment on l'obtient | Ce qu'il fait | Couleur |
|---|---|---|---|
| Client | Inscription | Cherche un avocat, réserve, discute, annule ou reporte | Bleu |
| Avocat | Inscription | Accepte ou refuse les demandes, voit son agenda, discute | Vert |
| Administrateur | Créé par un autre administrateur | Voit les comptes et les rendez-vous, ajoute des administrateurs | Bordeaux |

Après la connexion, `Session` ouvre l'écran d'accueil qui correspond au rôle du compte.

### Comptes d'exemple

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | `admin@mohamipick.ma` | `admin123` |
| Client | `client@mohamipick.ma` | `client123` |
| Avocat | `salma@mohamipick.ma` (aussi `karim@`, `yasmine@`, `omar@`, `nadia@`, `hamza@`) | `avocat123` |

Ces comptes servent uniquement à la démonstration.

## Navigation

- **Client** : `AccueilActivity` → `ListeAvocatsActivity` → `ProfilAvocatActivity` → `ReservationActivity` → `ConfirmationRdvActivity`, puis `MesRendezVousActivity` → `ConsultationActivity` → `AvisActivity`
- **Avocat** : `AvocatAccueilActivity` (Demandes, Agenda, Historique, Profil) → `ConsultationActivity`
- **Administrateur** : `AdminAccueilActivity` (Comptes, Rendez-vous, Profil) → `AjouterAdminActivity`

## Structure du code

Tout le code est dans `app/src/main/java/com/example/mohamipick/`.

| Dossier | Contenu | Exemple |
|---|---|---|
| `activities/` | Les écrans | `LoginActivity`, `ReservationActivity` |
| `adapters/` | Ce qui affiche les listes (RecyclerView) | `AvocatAdapter` |
| `models/` | Les objets de l'application | `Utilisateur`, `Avocat`, `RendezVous` |
| `database/` | La base de données SQLite | `DatabaseHelper`, `UtilisateurTable` |
| `session/` | Qui est connecté | `Session` |

Principe : un **écran** demande les données à une classe **database**, reçoit des **models**, et un **adapter** les affiche.

## Base de données

Fichier `mohamipick.db`, avec 5 tables :

| Table | Colonnes principales | Classe |
|---|---|---|
| `utilisateurs` | id, nom, email, telephone, mot_de_passe, role | `UtilisateurTable` |
| `avocats` | id, nom, specialite, ville, prix, telephone | `AvocatTable` |
| `rendez_vous` | id, client_id, avocat_id, type, date_millis, motif, statut | `RendezVousTable` |
| `messages` | id, rdv_id, envoye, texte, document_nom, time_millis | `MessageTable` |
| `avis` | id, rdv_id, client_id, avocat_id, note, commentaire, anonyme | `AvisTable` |

- Un avocat a le même `id` dans `avocats` et dans `utilisateurs`.
- `client_id` et `avocat_id` relient un rendez-vous au client et à l'avocat.
- `rdv_id` relie un message à son rendez-vous.
- Le mot de passe n'est pas enregistré en clair : on garde son empreinte SHA-256.
- `DatabaseHelper` crée les tables et ajoute les données d'exemple au premier lancement.

La base est locale au téléphone : deux téléphones ne partagent pas les mêmes données.

Pour remettre les données à zéro, effacez les données de l'application (ou désinstallez-la).

## Règles des rendez-vous

| Règle | Où dans le code |
|---|---|
| Un avocat ne peut pas avoir deux rendez-vous à moins d'une heure d'écart | `RendezVousTable.verifierDate()` |
| Pas de rendez-vous le week-end ni dans le passé | `RendezVousTable.verifierDate()` |
| Une heure après le début : confirmé → terminé, jamais accepté → annulé | `RendezVousTable.cloturerPasses()` |
| On ne termine une consultation que si elle a commencé | `ConsultationActivity.onCreate()` |
| Un seul avis par rendez-vous terminé | `RendezVousAdapter`, `AvisTable.existe()` |

## Pas encore fait

« Mot de passe oublié », la connexion Google et l'envoi des notifications (les deux interrupteurs du profil sont seulement enregistrés).
