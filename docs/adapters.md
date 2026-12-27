# `adapters/` - the lists

Folder: [app/src/main/java/com/example/mohamipick/adapters/](../app/src/main/java/com/example/mohamipick/adapters/)

An adapter connects a list of objects to a `RecyclerView`. The activity gives it the data; the adapter creates the rows.

| File | Displays | Row layout | Used by |
|---|---|---|---|
| [AvocatAdapter](../app/src/main/java/com/example/mohamipick/adapters/AvocatAdapter.java) | `Avocat` | `item_avocat` | `AccueilActivity`, `ListeAvocatsActivity` |
| [RendezVousAdapter](../app/src/main/java/com/example/mohamipick/adapters/RendezVousAdapter.java) | `RendezVous`, seen by the client | `item_rendez_vous` | `MesRendezVousActivity` |
| [DemandeAdapter](../app/src/main/java/com/example/mohamipick/adapters/DemandeAdapter.java) | `RendezVous`, seen by the lawyer | `item_rendez_vous` | `AvocatAccueilActivity` |
| [MessageAdapter](../app/src/main/java/com/example/mohamipick/adapters/MessageAdapter.java) | `Message` | `item_message_sent`, `item_message_received` | `ConsultationActivity` |
| [LigneAdapter](../app/src/main/java/com/example/mohamipick/adapters/LigneAdapter.java) | title + detail (`String[]`) | `item_ligne` | `AdminAccueilActivity` |

Reviews have no adapter: `AvisActivity.afficherAvis()` adds the `item_avis` rows directly.

## The methods in every adapter

| Method | Role |
|---|---|
| `setItems()` / `setLignes()` | replaces the data and redraws the list (not in `MessageAdapter`) |
| `onCreateViewHolder()` | loads the XML of an empty row |
| `onBindViewHolder()` | fills one row with one object |
| `getItemCount()` | number of rows |
| class `VH` or `Holder` | keeps the views of a row, to avoid searching for them each time |

## How a button in a row reaches the activity

`RendezVousAdapter` and `DemandeAdapter` never change the database. They declare a `Listener` interface
that the activity implements:

```
tap on "Accepter"
  -> DemandeAdapter calls listener.onAccepter(r)
  -> AvocatAccueilActivity.onAccepter(r)
  -> RendezVousTable.confirmer(r.getId())
  -> the activity reloads the list
```

## Details for each adapter

- **AvocatAdapter**: a tap opens `ProfilAvocatActivity` directly, without a listener.
- **RendezVousAdapter**: decides which buttons to show (see [workflow.md](workflow.md#6-client-cancelling-or-moving-an-appointment)).
  It receives an `AvisTable` to know if a review already exists. The third button is either "Discuter" or "Donner un avis".
  `appliquerStatut()` sets the text and colours of the status badge.
- **DemandeAdapter**: reuses the client's row with other labels, so ids and meaning differ:

  | View id | For the client | For the lawyer |
  |---|---|---|
  | `btn_annuler` | Annuler | Refuser |
  | `btn_reporter` | Reporter | Accepter |
  | `btn_rejoindre` | Discuter / Donner un avis | Discuter |
  | `tv_specialite` | lawyer's speciality | client's phone |

  It also reuses `RendezVousAdapter.appliquerStatut()`.
- **MessageAdapter**: `getItemViewType()` chooses the bubble. `Message.isEnvoye()` means "sent by the client", so it is
  compared with `moiAvocat` to find out if the message is mine. It shares its list with `ConsultationActivity`.
- **LigneAdapter**: the simplest one; each row is an array `{title, detail}`.
