package com.example.mohamipick.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mohamipick.models.Utilisateur;

import java.util.Locale;

/** Crée la base SQLite (les 5 tables) et ajoute les données d'exemple. */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String NOM_BASE = "mohamipick.db";
    private static final int VERSION = 3; // à augmenter si on change les tables

    private static DatabaseHelper instance; // une seule connexion pour toute l'application

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, NOM_BASE, null, VERSION);
    }

    /** Appelée une seule fois, à la première ouverture de la base. */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Un avocat a le même id que son compte dans « utilisateurs »
        db.execSQL("CREATE TABLE utilisateurs ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nom TEXT, "
                + "email TEXT UNIQUE, "
                + "telephone TEXT, "
                + "mot_de_passe TEXT, "
                + "role TEXT)");

        db.execSQL("CREATE TABLE avocats ("
                + "id INTEGER PRIMARY KEY, "
                + "nom TEXT, "
                + "specialite TEXT, "
                + "specialite_detail TEXT, "
                + "ville TEXT, "
                + "note REAL, "
                + "nb_avis INTEGER, "
                + "prix TEXT, "
                + "telephone TEXT, "
                + "experience TEXT, "
                + "langues TEXT)");

        db.execSQL("CREATE TABLE rendez_vous ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "client_id INTEGER, "
                + "avocat_id INTEGER, "
                + "type TEXT, "
                + "date_millis INTEGER, "
                + "motif TEXT, "
                + "statut TEXT)");

        db.execSQL("CREATE TABLE messages ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "rdv_id INTEGER, "
                + "envoye INTEGER, "
                + "texte TEXT, "
                + "document_nom TEXT, "
                + "time_millis INTEGER)");

        creerTableAvis(db);

        // Comptes d'exemple (mots de passe dans le README)
        ajouterCompte(db, 1, "Administrateur", "admin@mohamipick.ma", "+212600000000", "admin123",
                Utilisateur.Role.ADMIN);
        ajouterCompte(db, 2, "Client Démo", "client@mohamipick.ma", "+212600000000", "client123",
                Utilisateur.Role.CLIENT);
        ajouterAvocats(db);
        ajouterRendezVous(db);
    }

    /** Avis des clients (F8). UNIQUE : un seul avis par rendez-vous. */
    private void creerTableAvis(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE avis ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "rdv_id INTEGER UNIQUE, "
                + "client_id INTEGER, "
                + "avocat_id INTEGER, "
                + "note INTEGER, "
                + "points TEXT, "
                + "commentaire TEXT, "
                + "anonyme INTEGER, "
                + "date_millis INTEGER)");
    }

    /**
     * Appelée quand VERSION augmente. De 2 à 3, on ajoute seulement la table « avis » ;
     * sinon on recrée tout (les données sont effacées).
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienneVersion, int nouvelleVersion) {
        if (ancienneVersion == 2) {
            creerTableAvis(db);
            return;
        }
        db.execSQL("DROP TABLE IF EXISTS avis");
        db.execSQL("DROP TABLE IF EXISTS messages");
        db.execSQL("DROP TABLE IF EXISTS rendez_vous");
        db.execSQL("DROP TABLE IF EXISTS avocats");
        db.execSQL("DROP TABLE IF EXISTS utilisateurs");
        onCreate(db);
    }

    private void ajouterAvocats(SQLiteDatabase db) {
        ajouterAvocat(db, 11, "Me Salma Benjelloun", "Famille", "Droit de la famille", "Casablanca",
                4.8, 35, "300 DH", "+212600000001", "8 ans", "Arabe, Français, Anglais");
        ajouterAvocat(db, 12, "Me Karim Bennani", "Pénal", "Droit pénal", "Rabat",
                4.7, 52, "400 DH", "+212600000002", "12 ans", "Arabe, Français");
        ajouterAvocat(db, 13, "Me Yasmine El Idrissi", "Affaires", "Droit des affaires", "Casablanca",
                4.9, 41, "500 DH", "+212600000003", "10 ans", "Arabe, Français, Anglais");
        ajouterAvocat(db, 14, "Me Omar Tazi", "Travail", "Droit du travail", "Marrakech",
                4.6, 28, "250 DH", "+212600000004", "6 ans", "Arabe, Français");
        ajouterAvocat(db, 15, "Me Nadia Chraibi", "Immobilier", "Droit immobilier", "Tanger",
                4.5, 19, "350 DH", "+212600000005", "9 ans", "Arabe, Français, Espagnol");
        ajouterAvocat(db, 16, "Me Hamza Alaoui", "Fiscal", "Droit fiscal", "Fès",
                4.7, 23, "450 DH", "+212600000006", "11 ans", "Arabe, Français");
    }

    private void ajouterAvocat(SQLiteDatabase db, int id, String nom, String specialite,
                               String specialiteDetail, String ville, double note, int nbAvis,
                               String prix, String telephone, String experience, String langues) {
        ContentValues v = new ContentValues();
        v.put("id", id);
        v.put("nom", nom);
        v.put("specialite", specialite);
        v.put("specialite_detail", specialiteDetail);
        v.put("ville", ville);
        v.put("note", note);
        v.put("nb_avis", nbAvis);
        v.put("prix", prix);
        v.put("telephone", telephone);
        v.put("experience", experience);
        v.put("langues", langues);
        db.insert("avocats", null, v);

        // Compte de connexion de cet avocat : salma@mohamipick.ma, karim@mohamipick.ma…
        String prenom = nom.split(" ")[1].toLowerCase(Locale.ROOT);
        ajouterCompte(db, id, nom, prenom + "@mohamipick.ma", telephone, "avocat123",
                Utilisateur.Role.AVOCAT);
    }

    private void ajouterCompte(SQLiteDatabase db, int id, String nom, String email,
                               String telephone, String motDePasse, Utilisateur.Role role) {
        ContentValues v = UtilisateurTable.valeurs(nom, email, telephone, motDePasse, role);
        v.put("id", id);
        db.insert("utilisateurs", null, v);
    }

    private void ajouterRendezVous(SQLiteDatabase db) {
        long jour = 24L * 3600_000L;
        long maintenant = System.currentTimeMillis();
        ajouterUnRendezVous(db, 11, "VISIO", maintenant + 2 * jour, "Garde d'enfants", "CONFIRME");
        ajouterUnRendezVous(db, 12, "CABINET", maintenant + 5 * jour, "Première consultation", "EN_ATTENTE");
        ajouterUnRendezVous(db, 14, "APPEL", maintenant + jour, "Litige de licenciement", "CONFIRME");
        ajouterUnRendezVous(db, 13, "VISIO", maintenant - 10 * jour, "Création de société", "TERMINE");
        ajouterUnRendezVous(db, 11, "CABINET", maintenant - 20 * jour, "Procédure de divorce", "ANNULE");
    }

    private void ajouterUnRendezVous(SQLiteDatabase db, int avocatId, String type, long date,
                                     String motif, String statut) {
        ContentValues v = new ContentValues();
        v.put("client_id", 2); // le client démo
        v.put("avocat_id", avocatId);
        v.put("type", type);
        v.put("date_millis", date);
        v.put("motif", motif);
        v.put("statut", statut);
        db.insert("rendez_vous", null, v);
    }
}
