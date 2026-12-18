package com.example.mohamipick.session;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.mohamipick.activities.AccueilActivity;
import com.example.mohamipick.activities.AdminAccueilActivity;
import com.example.mohamipick.activities.AvocatAccueilActivity;
import com.example.mohamipick.activities.LoginActivity;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.Utilisateur;

/** Retient qui est connecté, même après la fermeture de l'application. */
public class Session {

    private static final String CLE_ID = "utilisateur_id";

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    /** Le compte connecté, ou null. */
    public static Utilisateur getUtilisateur(Context context) {
        int id = prefs(context).getInt(CLE_ID, -1);
        return id == -1 ? null : new UtilisateurTable(context).getById(id);
    }

    public static int getId(Context context) {
        return prefs(context).getInt(CLE_ID, -1);
    }

    /** Connecte le compte et ouvre l'écran d'accueil de son rôle. */
    public static void connecter(Context context, Utilisateur utilisateur) {
        prefs(context).edit().putInt(CLE_ID, utilisateur.id).apply();
        ouvrir(context, ecranAccueil(utilisateur.role));
    }

    private static Class<?> ecranAccueil(Utilisateur.Role role) {
        switch (role) {
            case ADMIN:  return AdminAccueilActivity.class;
            case AVOCAT: return AvocatAccueilActivity.class;
            default:     return AccueilActivity.class;
        }
    }

    public static void deconnecter(Context context) {
        prefs(context).edit().clear().apply();
        ouvrir(context, LoginActivity.class);
    }

    /** Ouvre un écran en vidant la pile : le bouton Retour ne revient pas en arrière. */
    private static void ouvrir(Context context, Class<?> ecran) {
        Intent intent = new Intent(context, ecran);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}
