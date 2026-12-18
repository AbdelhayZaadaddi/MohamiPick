package com.example.mohamipick.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mohamipick.models.RendezVous;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Lecture et écriture de la table « rendez_vous ». */
public class RendezVousTable {

    // JOIN : le nom, la spécialité et le téléphone viennent de la table « avocats »
    private static final String SELECT =
            "SELECT r.id, r.avocat_id, a.nom, a.specialite_detail, a.telephone, "
                    + "r.type, r.date_millis, r.motif, r.statut "
                    + "FROM rendez_vous r JOIN avocats a ON a.id = r.avocat_id";

    private final DatabaseHelper helper;

    public RendezVousTable(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Enregistre un nouveau rendez-vous et retourne son identifiant. */
    public int ajouter(int clientId, int avocatId, RendezVous.Type type, long dateMillis, String motif) {
        ContentValues v = new ContentValues();
        v.put("client_id", clientId);
        v.put("avocat_id", avocatId);
        v.put("type", type.name());
        v.put("date_millis", dateMillis);
        v.put("motif", motif);
        v.put("statut", RendezVous.Statut.EN_ATTENTE.name());
        return (int) helper.getWritableDatabase().insert("rendez_vous", null, v);
    }

    public RendezVous getById(int id) {
        List<RendezVous> liste = lire(SELECT + " WHERE r.id = " + id);
        return liste.isEmpty() ? null : liste.get(0);
    }

    /** Du plus proche au plus lointain. */
    public List<RendezVous> getAVenir() {
        List<RendezVous> resultat = new ArrayList<>();
        for (RendezVous r : lire(SELECT + " ORDER BY r.date_millis")) {
            if (r.isAVenir()) resultat.add(r);
        }
        return resultat;
    }

    /** Du plus récent au plus ancien. */
    public List<RendezVous> getPasses() {
        List<RendezVous> resultat = new ArrayList<>();
        for (RendezVous r : lire(SELECT + " ORDER BY r.date_millis")) {
            if (!r.isAVenir()) resultat.add(r);
        }
        Collections.reverse(resultat);
        return resultat;
    }

    public void annuler(int id) {
        changerStatut(id, RendezVous.Statut.ANNULE);
    }

    public void terminer(int id) {
        changerStatut(id, RendezVous.Statut.TERMINE);
    }

    public void reporter(int id, long nouvelleDate) {
        ContentValues v = new ContentValues();
        v.put("date_millis", nouvelleDate);
        v.put("statut", RendezVous.Statut.EN_ATTENTE.name()); // l'avocat doit reconfirmer
        modifier(id, v);
    }

    private void changerStatut(int id, RendezVous.Statut statut) {
        ContentValues v = new ContentValues();
        v.put("statut", statut.name());
        modifier(id, v);
    }

    private void modifier(int id, ContentValues valeurs) {
        helper.getWritableDatabase()
                .update("rendez_vous", valeurs, "id = ?", new String[]{String.valueOf(id)});
    }

    private List<RendezVous> lire(String requete) {
        List<RendezVous> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(requete, null);
        while (c.moveToNext()) {
            liste.add(new RendezVous(c.getInt(0), c.getInt(1), c.getString(2), c.getString(3),
                    c.getString(4), RendezVous.Type.valueOf(c.getString(5)), c.getLong(6),
                    c.getString(7), RendezVous.Statut.valueOf(c.getString(8))));
        }
        c.close();
        return liste;
    }
}
