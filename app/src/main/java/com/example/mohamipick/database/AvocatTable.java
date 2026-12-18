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

    private final DatabaseHelper helper;

    public AvocatTable(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<Avocat> getTous() {
        List<Avocat> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, nom, specialite, specialite_detail, ville, note, "
                + "nb_avis, prix, telephone, experience, langues FROM avocats ORDER BY id", null);
        while (c.moveToNext()) {
            liste.add(new Avocat(c.getInt(0), c.getString(1), c.getString(2), c.getString(3),
                    c.getString(4), c.getDouble(5), c.getInt(6), c.getString(7),
                    c.getString(8), c.getString(9), c.getString(10)));
        }
        c.close();
        return liste;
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
