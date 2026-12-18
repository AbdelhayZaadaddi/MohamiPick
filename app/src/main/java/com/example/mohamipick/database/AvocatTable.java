package com.example.mohamipick.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mohamipick.models.Avocat;

import java.util.ArrayList;
import java.util.List;

/** Lecture de la table « avocats ». */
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
}
