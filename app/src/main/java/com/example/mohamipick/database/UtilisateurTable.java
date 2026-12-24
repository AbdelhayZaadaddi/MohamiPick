package com.example.mohamipick.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mohamipick.models.Utilisateur;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Lecture et écriture de la table « utilisateurs ». */
public class UtilisateurTable {

    private static final String SELECT = "SELECT id, nom, email, telephone, role FROM utilisateurs";

    private final DatabaseHelper helper;

    public UtilisateurTable(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Crée un compte et retourne son identifiant, ou -1 si l'e-mail est déjà utilisé. */
    public int ajouter(String nom, String email, String telephone, String motDePasse,
                       Utilisateur.Role role) {
        ContentValues v = valeurs(nom, email, telephone, motDePasse, role);
        return (int) helper.getWritableDatabase().insert("utilisateurs", null, v);
    }

    /** Retourne le compte si l'e-mail et le mot de passe sont corrects, sinon null. */
    public Utilisateur connecter(String email, String motDePasse) {
        List<Utilisateur> liste = lire(SELECT + " WHERE email = ? AND mot_de_passe = ?",
                normaliser(email), hacher(motDePasse));
        return liste.isEmpty() ? null : liste.get(0);
    }

    public Utilisateur getById(int id) {
        List<Utilisateur> liste = lire(SELECT + " WHERE id = ?", String.valueOf(id));
        return liste.isEmpty() ? null : liste.get(0);
    }

    /** Modifie les informations du compte. Retourne false si l'e-mail est déjà utilisé. */
    public boolean modifier(Utilisateur u, String nom, String email, String telephone) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("telephone", telephone);

        SQLiteDatabase db = helper.getWritableDatabase();
        String[] id = {String.valueOf(u.id)};
        db.beginTransaction();
        try {
            // La fiche de l'avocat garde aussi son nom et son téléphone
            if (u.role == Utilisateur.Role.AVOCAT) db.update("avocats", v, "id = ?", id);

            v.put("email", normaliser(email));
            // CONFLICT_IGNORE : aucune ligne modifiée si l'e-mail existe déjà (colonne UNIQUE)
            if (db.updateWithOnConflict("utilisateurs", v, "id = ?", id,
                    SQLiteDatabase.CONFLICT_IGNORE) == 0) {
                return false;
            }
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean verifierMotDePasse(int id, String motDePasse) {
        return !lire(SELECT + " WHERE id = ? AND mot_de_passe = ?",
                String.valueOf(id), hacher(motDePasse)).isEmpty();
    }

    public void changerMotDePasse(int id, String nouveau) {
        ContentValues v = new ContentValues();
        v.put("mot_de_passe", hacher(nouveau));
        helper.getWritableDatabase()
                .update("utilisateurs", v, "id = ?", new String[]{String.valueOf(id)});
    }

    /**
     * Supprime le compte, ses rendez-vous et ses messages.
     * Retourne false pour le dernier administrateur : personne ne pourrait en recréer un.
     */
    public boolean supprimer(Utilisateur u) {
        if (u.role == Utilisateur.Role.ADMIN
                && lire(SELECT + " WHERE role = ?", u.role.name()).size() <= 1) {
            return false;
        }
        SQLiteDatabase db = helper.getWritableDatabase();
        String[] id = {String.valueOf(u.id)};
        String colonne = u.role == Utilisateur.Role.AVOCAT ? "avocat_id" : "client_id";
        db.beginTransaction();
        try {
            db.delete("messages", "rdv_id IN (SELECT id FROM rendez_vous WHERE "
                    + colonne + " = ?)", id);
            db.delete("rendez_vous", colonne + " = ?", id);
            if (u.role == Utilisateur.Role.AVOCAT) {
                db.delete("avis", "avocat_id = ?", id);
                db.delete("avocats", "id = ?", id);
            }
            db.delete("utilisateurs", "id = ?", id);
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public List<Utilisateur> getTous() {
        return lire(SELECT + " ORDER BY role, nom");
    }

    /** Aussi utilisé par DatabaseHelper pour les comptes d'exemple. */
    static ContentValues valeurs(String nom, String email, String telephone, String motDePasse,
                                 Utilisateur.Role role) {
        ContentValues v = new ContentValues();
        v.put("nom", nom);
        v.put("email", normaliser(email));
        v.put("telephone", telephone);
        v.put("mot_de_passe", hacher(motDePasse));
        v.put("role", role.name());
        return v;
    }

    private static String normaliser(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** On n'enregistre jamais le mot de passe en clair : seulement son empreinte SHA-256. */
    private static String hacher(String motDePasse) {
        try {
            byte[] octets = MessageDigest.getInstance("SHA-256")
                    .digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : octets) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // SHA-256 existe sur tous les Android
        }
    }

    private List<Utilisateur> lire(String requete, String... parametres) {
        List<Utilisateur> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(requete, parametres);
        while (c.moveToNext()) {
            liste.add(new Utilisateur(c.getInt(0), c.getString(1), c.getString(2),
                    c.getString(3), Utilisateur.Role.valueOf(c.getString(4))));
        }
        c.close();
        return liste;
    }
}
