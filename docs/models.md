# `models/` - the objects

Folder: [app/src/main/java/com/example/mohamipick/models/](../app/src/main/java/com/example/mohamipick/models/)

A model holds the data of one thing: a user, a lawyer, an appointment. The `database/` classes create them, the activities and
adapters read them. Their fields are `final`: to change something, update the database and read the object again.

| File | Represents | Created by | Table |
|---|---|---|---|
| [Utilisateur](../app/src/main/java/com/example/mohamipick/models/Utilisateur.java) | an account | `UtilisateurTable` | `utilisateurs` |
| [Avocat](../app/src/main/java/com/example/mohamipick/models/Avocat.java) | a lawyer's public profile | `AvocatTable` | `avocats` |
| [RendezVous](../app/src/main/java/com/example/mohamipick/models/RendezVous.java) | an appointment | `RendezVousTable` | `rendez_vous` + names from two other tables |
| [Message](../app/src/main/java/com/example/mohamipick/models/Message.java) | a chat message | `MessageTable`, `ConsultationActivity` | `messages` |
| [Avis](../app/src/main/java/com/example/mohamipick/models/Avis.java) | a review | `AvisTable` | `avis` |

## Utilisateur
Roles: `CLIENT`, `AVOCAT`, `ADMIN`. The password is not in the object.

| Method | Does |
|---|---|
| `nettoyerTelephone()` | removes spaces, dots and dashes |
| `telephoneValide()` | 8 to 15 digits, with an optional `+` |
| `initiales()`, `getInitiales()` | "Me Salma Benjelloun" gives "SB" |
| `getRoleLibelle()` | role as displayed text |

## Avocat
A lawyer exists twice: as an `Utilisateur` (to log in) and as an `Avocat` (public profile), with the same id.
`specialite` is the short name used by the filters ("Famille"); `specialiteDetail` is the displayed text ("Droit de la famille").

| Method | Does |
|---|---|
| `correspond(motCle)` | true if the keyword is in the name, speciality or city, ignoring accents and capitals |
| `getNoteTexte()` | rating with one decimal, for example "4,8" |
| `getInitiales()` | uses `Utilisateur.initiales()` |

## RendezVous
- `Type`: `CABINET`, `APPEL`, `VISIO`
- `Statut`: `EN_ATTENTE`, `CONFIRME`, `ANNULE`, `TERMINE` (see [Life of an appointment](workflow.md#life-of-an-appointment))
- `DUREE_MILLIS`: an appointment lasts one hour
- `HORAIRES`: the opening hours as text, the same for all lawyers

| Method | Does |
|---|---|
| `isAVenir()` | true if pending or confirmed, and not over yet |
| `isCommence()` | true once the start time has passed |
| `isCreneauOuvert()` | true if a booking can start at this time (weekday, 9h-12h or 14h-18h, on the hour) |
| `isWeekend()` | Saturday or Sunday |
| `getDateFormatee()`, `getTypeLibelle()` | displayed text |

To change the opening hours, change **both** `HORAIRES` (the text) and `isCreneauOuvert()` (the rule).

## Message
`envoye` is true when the **client** sent it, false for the lawyer. `documentNom` is null for a text message.

## Avis
`auteur` is already "Client anonyme" when needed. `getTexte()` joins the liked points and the comment.
