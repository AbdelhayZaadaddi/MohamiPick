package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.adapters.AvocatAdapter;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.models.Avocat;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

// F3 - Liste des avocats
public class ListeAvocatsActivity extends AppCompatActivity {

    /** Spécialité choisie sur l'accueil (ex. « Famille »), ou null pour toutes. */
    public static final String EXTRA_SPECIALITE = "specialite";
    /** Mot-clé tapé dans la recherche, ou null. */
    public static final String EXTRA_MOT_CLE = "mot_cle";

    private List<Avocat> tous;
    private final AvocatAdapter adapter = new AvocatAdapter();
    private ChipGroup chips;
    private EditText inputSearch;
    private TextView resultsCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_liste_avocats);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        tous = new AvocatTable(this).getTous();
        chips = findViewById(R.id.chipGroupSpecialties);
        inputSearch = findViewById(R.id.inputSearch);
        // Ici, les puces servent déjà de filtres
        findViewById(R.id.btnFilters).setVisibility(View.GONE);
        resultsCount = findViewById(R.id.resultsCount);
        RecyclerView recycler = findViewById(R.id.recyclerLawyers);
        recycler.setAdapter(adapter);

        // Sélectionne la puce de la spécialité reçue
        String specialty = getIntent().getStringExtra(EXTRA_SPECIALITE);
        if (specialty != null) {
            for (int i = 0; i < chips.getChildCount(); i++) {
                Chip chip = (Chip) chips.getChildAt(i);
                if (specialty.contentEquals(chip.getText())) {
                    chip.setChecked(true);
                    break;
                }
            }
        }

        // Recopie le mot-clé dans la barre de recherche
        String keyword = getIntent().getStringExtra(EXTRA_MOT_CLE);
        if (keyword != null) inputSearch.setText(keyword);

        // Met la liste à jour quand on change de puce ou qu'on tape
        chips.setOnCheckedStateChangeListener((group, ids) -> filtrer());
        inputSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { filtrer(); }
        });

        filtrer();
    }

    private void filtrer() {
        Chip checked = findViewById(chips.getCheckedChipId());
        boolean tous = checked == null || checked.getId() == R.id.chipAll;
        String specialite = tous ? null : checked.getText().toString();
        String motCle = inputSearch.getText().toString().trim();

        List<Avocat> resultat = new ArrayList<>();
        for (Avocat a : this.tous) {
            if (specialite != null && !specialite.equals(a.specialite)) continue;
            if (!motCle.isEmpty() && !a.correspond(motCle)) continue;
            resultat.add(a);
        }
        adapter.setItems(resultat);
        if (resultat.isEmpty()) {
            resultsCount.setText("Aucun avocat trouvé. Essayez un autre mot ou une autre spécialité.");
        } else {
            resultsCount.setText(getResources().getQuantityString(
                    R.plurals.lawyers_found, resultat.size(), resultat.size()));
        }
    }
}
