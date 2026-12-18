package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.adapters.LigneAdapter;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

/** Espace administrateur : tous les comptes et tous les rendez-vous. */
public class AdminAccueilActivity extends AppCompatActivity {

    private final LigneAdapter adapter = new LigneAdapter();
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_espace);
        // Barre d'état : icônes claires sur l'en-tête coloré
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        View header = findViewById(R.id.header);
        int marge = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(marge, marge + bars.top, marge, marge);
            return insets;
        });

        ((TextView) findViewById(R.id.tvTitre)).setText("Administration");
        ((RecyclerView) findViewById(R.id.rvListe)).setAdapter(adapter);

        Button btnAjouter = findViewById(R.id.btnAjouter);
        btnAjouter.setText("Ajouter un administrateur");
        btnAjouter.setOnClickListener(v ->
                startActivity(new Intent(this, AjouterAdminActivity.class)));

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.inflateMenu(R.menu.nav_admin);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_profil) {
                startActivity(new Intent(this, ProfilUtilisateurActivity.class));
                return false; // on reste sur l'onglet actuel
            }
            afficher(item.getItemId());
            return true;
        });
    }

    /** Retour depuis la barre du bas d'un autre écran : on ouvre l'onglet choisi. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        int onglet = intent.getIntExtra(BarreNavigation.EXTRA_ONGLET, 0);
        if (onglet != 0) bottomNav.setSelectedItemId(onglet);
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficher(bottomNav.getSelectedItemId());
    }

    private void afficher(int onglet) {
        boolean comptes = onglet == R.id.nav_utilisateurs;
        List<String[]> lignes = new ArrayList<>();
        if (comptes) {
            for (Utilisateur u : new UtilisateurTable(this).getTous()) {
                lignes.add(new String[]{u.nom + " · " + u.getRoleLibelle(),
                        u.email + " · " + u.telephone});
            }
        } else {
            for (RendezVous r : new RendezVousTable(this).getTous()) {
                lignes.add(new String[]{r.getClientNom() + " → " + r.getAvocatNom(),
                        r.getDateFormatee() + " · " + r.getTypeLibelle()
                                + " · " + libelle(r.getStatut())});
            }
        }
        adapter.setLignes(lignes);

        ((TextView) findViewById(R.id.tvSousTitre)).setText(
                lignes.size() + (comptes ? " comptes" : " rendez-vous"));
        findViewById(R.id.btnAjouter).setVisibility(comptes ? View.VISIBLE : View.GONE);
    }

    private String libelle(RendezVous.Statut statut) {
        switch (statut) {
            case CONFIRME: return "Confirmé";
            case ANNULE:   return "Annulé";
            case TERMINE:  return "Terminé";
            default:       return "En attente";
        }
    }
}
