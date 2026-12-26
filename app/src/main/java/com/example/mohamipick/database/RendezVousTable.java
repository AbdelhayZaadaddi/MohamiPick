package com.example.mohamipick.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mohamipick.models.RendezVous;

import java.util.ArrayList;
import java.util.List;

/** Lecture et écriture de la table « rendez_vous ». */
public class RendezVousTable {

    // JOIN : les noms viennent des tables « avocats » et « utilisateurs » (le client)
    private static final String SELECT =
            "SELECT r.id, u.nom, u.telephone, r.avocat_id, a.nom, a.specialite_detail, a.telephone, "
                    + "r.type, r.date_millis, r.motif, r.statut "
                    + "FROM rendez_vous r JOIN avocats a ON a.id = r.avocat_id "
                    + "JOIN utilisateurs u ON u.id = r.client_id";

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

    /**
     * Vérifie une date avant de réserver ou de reporter.
     * Retourne le message d'erreur, ou null si la date est acceptée.
     * rdvId : le rendez-vous qu'on reporte (il ne se bloque pas lui-même), ou -1 pour un nouveau.
     */
    public String verifierDate(int avocatId, long dateMillis, int rdvId) {
        if (dateMillis <= System.currentTimeMillis()) {
            return "Choisissez une date et une heure futures";
        }
        if (RendezVous.isWeekend(dateMillis)) {
            return "L'avocat travaille du lundi au vendredi";
        }
        for (RendezVous r : getPourAvocat(avocatId)) {
            // Deux rendez-vous se chevauchent s'il y a moins d'une heure entre eux
            boolean chevauche = Math.abs(r.getDateMillis() - dateMillis) < RendezVous.DUREE_MILLIS;
            if (r.getId() != rdvId && r.isAVenir() && chevauche) {
                return "L'avocat a déjà un rendez-vous à cette heure";
            }
        }
        return null;
    }

    public RendezVous getById(int id) {
        List<RendezVous> liste = lire(SELECT + " WHERE r.id = " + id);
        return liste.isEmpty() ? null : liste.get(0);
    }

    /** Rendez-vous à venir d'un client, du plus proche au plus lointain. */
    public List<RendezVous> getAVenir(int clientId) {
        List<RendezVous> resultat = new ArrayList<>();
        for (RendezVous r : lire(SELECT + " WHERE r.client_id = " + clientId
                + " ORDER BY r.date_millis")) {
            if (r.isAVenir()) resultat.add(r);
        }
        return resultat;
    }

    /** Rendez-vous passés d'un client, du plus récent au plus ancien. */
    public List<RendezVous> getPasses(int clientId) {
        List<RendezVous> resultat = new ArrayList<>();
        for (RendezVous r : lire(SELECT + " WHERE r.client_id = " + clientId
                + " ORDER BY r.date_millis DESC")) {
            if (!r.isAVenir()) resultat.add(r);
        }
        return resultat;
    }

    /** Tous les rendez-vous demandés à un avocat, du plus proche au plus lointain. */
    public List<RendezVous> getPourAvocat(int avocatId) {
        return lire(SELECT + " WHERE r.avocat_id = " + avocatId + " ORDER BY r.date_millis");
    }

    /** Tous les rendez-vous (pour l'administrateur), du plus récent au plus ancien. */
    public List<RendezVous> getTous() {
        return lire(SELECT + " ORDER BY r.date_millis DESC");
    }

    /** L'avocat accepte la demande. */
    public void confirmer(int id) {
        changerStatut(id, RendezVous.Statut.CONFIRME);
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

    /** Rendez-vous dont l'heure est passée : confirmé -> terminé, jamais accepté -> annulé. */
    private void cloturerPasses(SQLiteDatabase db) {
        long limite = System.currentTimeMillis() - RendezVous.DUREE_MILLIS;
        db.execSQL("UPDATE rendez_vous SET statut = 'TERMINE' "
                + "WHERE statut = 'CONFIRME' AND date_millis <= " + limite);
        db.execSQL("UPDATE rendez_vous SET statut = 'ANNULE' "
                + "WHERE statut = 'EN_ATTENTE' AND date_millis <= " + limite);
    }

    private List<RendezVous> lire(String requete) {
        List<RendezVous> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getWritableDatabase();
        cloturerPasses(db); // les statuts sont toujours à jour avant la lecture
        Cursor c = db.rawQuery(requete, null);
        while (c.moveToNext()) {
            liste.add(new RendezVous(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3),
                    c.getString(4), c.getString(5), c.getString(6),
                    RendezVous.Type.valueOf(c.getString(7)), c.getLong(8), c.getString(9),
                    RendezVous.Statut.valueOf(c.getString(10))));
        }
        c.close();
        return liste;
    }
}
