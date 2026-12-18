package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.adapters.AvocatAdapter;
import com.example.mohamipick.database.AvocatTable;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

// F3 - Accueil et recherche d'avocats
public class AccueilActivity extends AppCompatActivity {

    /** Rôle de l'utilisateur, reçu depuis Login / Inscription. */
    public static final String EXTRA_ROLE = "role";
    public static final String ROLE_CLIENT = "client";
    public static final String ROLE_AVOCAT = "avocat";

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

        // Avocats recommandés : les 3 premiers de la base ; un clic ouvre le profil (F4)
        AvocatAdapter adapter = new AvocatAdapter();
        adapter.setItems(new AvocatTable(this).getTous().subList(0, 3));
        RecyclerView recycler = findViewById(R.id.recyclerRecommended);
        recycler.setAdapter(adapter);

        // Carte « Prochain rendez-vous » -> Mes rendez-vous
        findViewById(R.id.cardNextAppointment).setOnClickListener(v -> openMesRendezVous());

        // Barre de navigation du bas
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_accueil);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_rendez_vous) {
                openMesRendezVous();
            } else if (id == R.id.nav_profil) {
                startActivity(new Intent(this, ProfilUtilisateurActivity.class));
            }
            return false; // l'onglet « Accueil » reste sélectionné sur cet écran
        });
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
