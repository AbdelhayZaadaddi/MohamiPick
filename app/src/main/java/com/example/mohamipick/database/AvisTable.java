package com.example.mohamipick.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.example.mohamipick.models.Avis;

import java.util.ArrayList;
import java.util.List;

/** Lecture et écriture de la table « avis ». */
public class AvisTable {

    private final DatabaseHelper helper;

    public AvisTable(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /**
     * Enregistre l'avis et met à jour la note moyenne de l'avocat.
     * Retourne false si ce rendez-vous a déjà un avis (un seul avis par rendez-vous).
     */
    public boolean ajouter(int rdvId, int clientId, int avocatId, int note, String points,
                           String commentaire, boolean anonyme) {
        ContentValues v = new ContentValues();
        v.put("rdv_id", rdvId);
        v.put("client_id", clientId);
        v.put("avocat_id", avocatId);
        v.put("note", note);
        v.put("points", points);
        v.put("commentaire", commentaire);
        v.put("anonyme", anonyme ? 1 : 0); // SQLite n'a pas de type booléen
        v.put("date_millis", System.currentTimeMillis());

        SQLiteDatabase db = helper.getWritableDatabase();
        // Transaction : l'avis et la moyenne sont enregistrés ensemble, ou pas du tout
        db.beginTransaction();
        try {
            if (db.insertWithOnConflict("avis", null, v, SQLiteDatabase.CONFLICT_IGNORE) == -1) {
                return false;
            }
            // Nouvelle moyenne = (ancienne moyenne x nombre d'avis + nouvelle note) / (nombre + 1)
            db.execSQL("UPDATE avocats SET note = (note * nb_avis + ?) / (nb_avis + 1), "
                    + "nb_avis = nb_avis + 1 WHERE id = ?", new Object[]{note, avocatId});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    /** Vrai si le client a déjà donné son avis sur ce rendez-vous. */
    public boolean existe(int rdvId) {
        return compter("rdv_id", rdvId) > 0;
    }

    /** Nombre d'avis donnés par un client (statistique du profil). */
    public int compterParClient(int clientId) {
        return compter("client_id", clientId);
    }

    /** Les 10 derniers avis sur un avocat, du plus récent au plus ancien. */
    public List<Avis> getRecents(int avocatId) {
        List<Avis> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        // LEFT JOIN : l'avis reste affiché même si le client a supprimé son compte
        Cursor c = db.rawQuery("SELECT u.nom, a.anonyme, a.note, a.points, a.commentaire, "
                + "a.date_millis FROM avis a LEFT JOIN utilisateurs u ON u.id = a.client_id "
                + "WHERE a.avocat_id = " + avocatId + " ORDER BY a.id DESC LIMIT 10", null);
        while (c.moveToNext()) {
            boolean anonyme = c.isNull(0) || c.getInt(1) == 1;
            liste.add(new Avis(anonyme ? "Client anonyme" : c.getString(0), c.getInt(2),
                    c.getString(3), c.getString(4), c.getLong(5)));
        }
        c.close();
        return liste;
    }

    private int compter(String colonne, int id) {
        return (int) DatabaseUtils.queryNumEntries(helper.getReadableDatabase(), "avis",
                colonne + " = ?", new String[]{String.valueOf(id)});
    }
}
