package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.adapters.DemandeAdapter;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;
import com.example.mohamipick.session.Session;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/** Espace avocat : demandes à traiter, agenda et historique. */
public class AvocatAccueilActivity extends AppCompatActivity implements DemandeAdapter.Listener {

    private RendezVousTable table;
    private DemandeAdapter adapter;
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

        table = new RendezVousTable(this);
        adapter = new DemandeAdapter(this);
        ((RecyclerView) findViewById(R.id.rvListe)).setAdapter(adapter);

        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.inflateMenu(R.menu.nav_avocat);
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
        ((TextView) findViewById(R.id.tvTitre)).setText(Session.getUtilisateur(this).nom);
        afficher(bottomNav.getSelectedItemId());
    }

    /** Remplit la liste selon l'onglet choisi. */
    private void afficher(int onglet) {
        List<RendezVous> liste = new ArrayList<>();
        for (RendezVous r : table.getPourAvocat(Session.getId(this))) {
            boolean demande = r.isAVenir() && r.getStatut() == RendezVous.Statut.EN_ATTENTE;
            boolean prevu = r.isAVenir() && r.getStatut() == RendezVous.Statut.CONFIRME;
            if (onglet == R.id.nav_demandes && demande
                    || onglet == R.id.nav_agenda && prevu
                    || onglet == R.id.nav_historique && !r.isAVenir()) {
                liste.add(r);
            }
        }
        adapter.setItems(liste);

        String sousTitre = "Demandes à traiter";
        String vide = "Aucune nouvelle demande";
        if (onglet == R.id.nav_agenda) {
            sousTitre = "Mon agenda";
            vide = "Aucun rendez-vous confirmé";
        } else if (onglet == R.id.nav_historique) {
            sousTitre = "Historique";
            vide = "Aucun rendez-vous passé";
        }
        ((TextView) findViewById(R.id.tvSousTitre)).setText(sousTitre);
        TextView tvVide = findViewById(R.id.tvVide);
        tvVide.setText(vide);
        tvVide.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onAccepter(RendezVous r) {
        table.confirmer(r.getId());
        afficher(bottomNav.getSelectedItemId());
    }

    @Override
    public void onRefuser(RendezVous r) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Refuser la demande ?")
                .setMessage(r.getClientNom() + "\n" + r.getDateFormatee())
                .setPositiveButton("Refuser", (d, w) -> {
                    table.annuler(r.getId());
                    afficher(bottomNav.getSelectedItemId());
                })
                .setNegativeButton("Non", null)
                .show();
    }

    @Override
    public void onDiscuter(RendezVous r) {
        Intent i = new Intent(this, ConsultationActivity.class);
        i.putExtra(ConsultationActivity.EXTRA_RDV_ID, r.getId());
        startActivity(i);
    }
}
