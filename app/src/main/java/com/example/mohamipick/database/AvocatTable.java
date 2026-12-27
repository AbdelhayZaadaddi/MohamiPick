package com.example.mohamipick.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mohamipick.models.Avocat;

import java.util.ArrayList;
import java.util.List;

/** Lecture et écriture de la table « avocats ». */
public class AvocatTable {

    private static final String SELECT = "SELECT id, nom, specialite, specialite_detail, ville, "
            + "note, nb_avis, prix, telephone, experience, langues FROM avocats";

    private final DatabaseHelper helper;

    public AvocatTable(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<Avocat> getTous() {
        return lire(SELECT + " ORDER BY id");
    }

    /** Un avocat, ou null s'il n'existe pas (ou plus). */
    public Avocat getById(int id) {
        List<Avocat> liste = lire(SELECT + " WHERE id = " + id);
        return liste.isEmpty() ? null : liste.get(0);
    }

    private List<Avocat> lire(String requete) {
        List<Avocat> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(requete, null);
        while (c.moveToNext()) {
            liste.add(new Avocat(c.getInt(0), c.getString(1), c.getString(2), c.getString(3),
                    c.getString(4), c.getDouble(5), c.getInt(6), c.getString(7),
                    c.getString(8), c.getString(9), c.getString(10)));
        }
        c.close();
        return liste;
    }

    /** Modifie la fiche publique (F9). Le nom et le téléphone sont gérés par UtilisateurTable. */
    public void modifier(int id, String specialite, String specialiteDetail, String ville,
                         String prix, String experience, String langues) {
        ContentValues v = new ContentValues();
        v.put("specialite", specialite);
        v.put("specialite_detail", specialiteDetail);
        v.put("ville", ville);
        v.put("prix", prix);
        v.put("experience", experience);
        v.put("langues", langues);
        helper.getWritableDatabase()
                .update("avocats", v, "id = ?", new String[]{String.valueOf(id)});
    }

    /** Fiche d'un avocat qui vient de s'inscrire (id = id de son compte). */
    public void ajouter(int id, String nom, String specialite, String ville, String prix,
                        String telephone) {
        ContentValues v = new ContentValues();
        v.put("id", id);
        v.put("nom", nom);
        v.put("specialite", specialite);
        v.put("specialite_detail", "Spécialité : " + specialite);
        v.put("ville", ville);
        v.put("note", 0);
        v.put("nb_avis", 0);
        v.put("prix", prix + " DH");
        v.put("telephone", telephone);
        v.put("experience", "Non renseignée");
        v.put("langues", "Arabe, Français");
        helper.getWritableDatabase().insert("avocats", null, v);
    }
}
