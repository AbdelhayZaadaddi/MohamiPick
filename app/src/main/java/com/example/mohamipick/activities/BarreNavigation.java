package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.models.Utilisateur;
import com.example.mohamipick.session.Session;
import android.app.Activity;
import android.content.Intent;

import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Barre du bas des écrans « Rendez-vous » et « Profil », selon le type d'utilisateur. */
public class BarreNavigation {

    public static final String EXTRA_ONGLET = "onglet";

    public static void installer(Activity ecran, int ongletActuel) {
        BottomNavigationView barre = ecran.findViewById(R.id.bottomNav);
        Utilisateur.Role role = Session.getUtilisateur(ecran).role;

        // Chaque type a son menu et sa couleur
        if (role == Utilisateur.Role.CLIENT) {
            barre.inflateMenu(R.menu.bottom_nav);
        } else {
            barre.inflateMenu(role == Utilisateur.Role.ADMIN ? R.menu.nav_admin : R.menu.nav_avocat);
            barre.setItemIconTintList(ContextCompat.getColorStateList(ecran, R.color.nav_espace));
            barre.setItemTextColor(ContextCompat.getColorStateList(ecran, R.color.nav_espace));
        }
        barre.setSelectedItemId(ongletActuel);

        barre.setOnItemSelectedListener(item -> {
            if (item.getItemId() != ongletActuel) {
                ouvrir(ecran, role, item.getItemId());
            }
            return false;
        });
    }

    private static void ouvrir(Activity ecran, Utilisateur.Role role, int onglet) {
        Intent intent;
        if (onglet == R.id.nav_rendez_vous && role == Utilisateur.Role.CLIENT) {
            intent = new Intent(ecran, MesRendezVousActivity.class);
        } else if (onglet == R.id.nav_profil) {
            intent = new Intent(ecran, ProfilUtilisateurActivity.class);
        } else {
            // Retour à l'écran d'accueil, sur l'onglet demandé
            intent = new Intent(ecran, Session.ecranAccueil(role));
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(EXTRA_ONGLET, onglet);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        ecran.startActivity(intent);
        ecran.finish();
    }
}
