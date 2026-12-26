package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.adapters.AvocatAdapter;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.Avocat;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;
import com.example.mohamipick.session.Session;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// F3 - Accueil et recherche d'avocats
public class AccueilActivity extends AppCompatActivity {

    private final AvocatAdapter recommandes = new AvocatAdapter();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_accueil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Spécialités -> Liste des avocats filtrée
        openListOnClick(R.id.specFamille, R.string.spec_famille);
        openListOnClick(R.id.specPenal, R.string.spec_penal);
        openListOnClick(R.id.specAffaires, R.string.spec_affaires);
        openListOnClick(R.id.specTravail, R.string.spec_travail);
        openListOnClick(R.id.specImmobilier, R.string.spec_immobilier);
        openListOnClick(R.id.specFiscal, R.string.spec_fiscal);

        // « Voir tout » et bouton filtres -> Liste complète
        findViewById(R.id.seeAllSpecialties).setOnClickListener(v -> openList(null, null));
        findViewById(R.id.seeAllLawyers).setOnClickListener(v -> openList(null, null));
        findViewById(R.id.btnFilters).setOnClickListener(v -> openList(null, null));

        // Recherche (touche « Rechercher » du clavier) -> Liste avec le mot-clé
        EditText inputSearch = findViewById(R.id.inputSearch);
        inputSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                openList(null, inputSearch.getText().toString().trim());
                return true;
            }
            return false;
        });

        // Avocats recommandés ; un clic ouvre le profil (F4)
        RecyclerView recycler = findViewById(R.id.recyclerRecommended);
        recycler.setAdapter(recommandes);

        // Carte « Prochain rendez-vous » -> Mes rendez-vous
        findViewById(R.id.cardNextAppointment).setOnClickListener(v -> openMesRendezVous());

        // Barre de navigation du bas
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_accueil);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_rendez_vous) {
                startActivity(new Intent(this, MesRendezVousActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION));
            } else if (id == R.id.nav_profil) {
                startActivity(new Intent(this, ProfilUtilisateurActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION));
            }
            return false; // l'onglet « Accueil » reste sélectionné sur cet écran
        });
    }

    /** Au retour sur l'écran : nom, avocats recommandés et prochain rendez-vous à jour. */
    @Override
    protected void onResume() {
        super.onResume();
        Utilisateur moi = Session.getUtilisateur(this);
        ((TextView) findViewById(R.id.userName)).setText(moi.nom);
        ((TextView) findViewById(R.id.userAvatar)).setText(moi.getInitiales());

        // Les 3 premiers avocats, ou moins s'il y en a moins de 3 dans la base
        List<Avocat> avocats = new AvocatTable(this).getTous();
        recommandes.setItems(avocats.subList(0, Math.min(3, avocats.size())));

        View carte = findViewById(R.id.cardNextAppointment);
        List<RendezVous> aVenir = new RendezVousTable(this).getAVenir(moi.id);
        if (aVenir.isEmpty()) {
            carte.setVisibility(View.GONE);
            return;
        }
        RendezVous r = aVenir.get(0);
        Date date = new Date(r.getDateMillis());
        carte.setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.nextLawyerName)).setText(r.getAvocatNom());
        ((TextView) findViewById(R.id.nextLawyerSpecialty))
                .setText(r.getSpecialite() + " · " + r.getTypeLibelle());
        ((TextView) findViewById(R.id.nextInitials))
                .setText(Utilisateur.initiales(r.getAvocatNom()));
        ((TextView) findViewById(R.id.nextDate))
                .setText(new SimpleDateFormat("EEE d MMM yyyy", Locale.FRENCH).format(date));
        ((TextView) findViewById(R.id.nextTime))
                .setText(new SimpleDateFormat("HH:mm", Locale.FRENCH).format(date));
    }

    private void openListOnClick(int viewId, @StringRes int specialty) {
        findViewById(viewId).setOnClickListener(v -> openList(getString(specialty), null));
    }

    private void openList(String specialty, String keyword) {
        Intent intent = new Intent(this, ListeAvocatsActivity.class);
        intent.putExtra(ListeAvocatsActivity.EXTRA_SPECIALITE, specialty);
        intent.putExtra(ListeAvocatsActivity.EXTRA_MOT_CLE, keyword);
        startActivity(intent);
    }

    private void openMesRendezVous() {
        startActivity(new Intent(this, MesRendezVousActivity.class));
    }
}
