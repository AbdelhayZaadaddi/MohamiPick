package com.example.mohamipick.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mohamipick.models.Message;

import java.util.ArrayList;
import java.util.List;

/** Lecture et écriture de la table « messages ». */
public class MessageTable {

    private final DatabaseHelper helper;

    public MessageTable(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Messages d'un rendez-vous, du plus ancien au plus récent. */
    public List<Message> getMessages(int rdvId) {
        List<Message> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT envoye, texte, document_nom, time_millis FROM messages "
                + "WHERE rdv_id = " + rdvId + " ORDER BY id", null);
        while (c.moveToNext()) {
            liste.add(new Message(c.getInt(0) == 1, c.getString(1), c.getString(2), c.getLong(3)));
        }
        c.close();
        return liste;
    }

    public void ajouter(int rdvId, Message m) {
        ContentValues v = new ContentValues();
        v.put("rdv_id", rdvId);
        v.put("envoye", m.isEnvoye() ? 1 : 0); // SQLite n'a pas de type booléen
        v.put("texte", m.getTexte());
        v.put("document_nom", m.getDocumentNom());
        v.put("time_millis", m.getTimeMillis());
        helper.getWritableDatabase().insert("messages", null, v);
    }
}
