package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.AvisTable;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.Avis;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.session.Session;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipDrawable;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

// F8 - Avis et notation
public class AvisActivity extends AppCompatActivity {

    // Mêmes clés que ConsultationActivity, qui ouvre cet écran
    public static final String EXTRA_RDV_ID = ConsultationActivity.EXTRA_RDV_ID;
    public static final String EXTRA_AVOCAT_ID = ConsultationActivity.EXTRA_AVOCAT_ID;

    private static final String CLE_NOTE = "note";

    private static final int[] ETOILES =
            {R.id.star1, R.id.star2, R.id.star3, R.id.star4, R.id.star5};
    private static final int[] LIBELLES = {R.string.avis_rate_1, R.string.avis_rate_2,
            R.string.avis_rate_3, R.string.avis_rate_4, R.string.avis_rate_5};
    private static final String[] POINTS = {"À l'écoute", "Ponctuel", "Professionnel",
            "Explications claires", "Bon conseil"};

    private AvisTable avisTable;
    private RendezVous rdv;
    private ChipGroup chips;
    private int note = 0; // 0 = pas encore noté

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_avis);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // ime() : l'écran remonte quand le clavier s'ouvre
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        avisTable = new AvisTable(this);
        rdv = new RendezVousTable(this).getById(getIntent().getIntExtra(EXTRA_RDV_ID, -1));
        if (rdv == null) { // rendez-vous introuvable
            finish();
            return;
        }
        if (avisTable.existe(rdv.getId())) {
            message("Vous avez déjà donné votre avis sur ce rendez-vous");
            finish();
            return;
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_publish).setOnClickListener(v -> publier());

        afficherAvocat();
        installerEtoiles();
        installerPoints();
        afficherAvis(this, avisTable.getRecents(rdv.getAvocatId()));

        // Après une rotation de l'écran, on garde la note choisie
        if (savedInstanceState != null) noter(savedInstanceState.getInt(CLE_NOTE));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(CLE_NOTE, note);
    }

    private void afficherAvocat() {
        texte(R.id.tv_initiales, initiales(rdv.getAvocatNom()));
        texte(R.id.tv_nom, rdv.getAvocatNom());
        texte(R.id.tv_specialite, rdv.getSpecialite());
    }

    // ---------- Étoiles ----------
    private void installerEtoiles() {
        for (int i = 0; i < ETOILES.length; i++) {
            int valeur = i + 1;
            View etoile = findViewById(ETOILES[i]);
            etoile.setContentDescription(valeur + " sur 5");
            etoile.setOnClickListener(v -> noter(valeur));
        }
    }

    /** Remplit les étoiles jusqu'à la note choisie et affiche le libellé (« Très bien »…). */
    private void noter(int valeur) {
        note = valeur;
        if (note == 0) return;
        for (int i = 0; i < ETOILES.length; i++) {
            ((ImageView) findViewById(ETOILES[i]))
                    .setImageResource(i < note ? R.drawable.ic_star : R.drawable.ic_star_outline);
        }
        TextView libelle = findViewById(R.id.tv_rating_label);
        libelle.setText(LIBELLES[note - 1]);
        libelle.setTextColor(ContextCompat.getColor(this, R.color.star_gold));
    }

    // ---------- Points appréciés ----------
    private void installerPoints() {
        chips = findViewById(R.id.chip_group);
        for (String point : POINTS) {
            Chip chip = new Chip(this);
            chip.setChipDrawable(
                    ChipDrawable.createFromAttributes(this, null, 0, R.style.FilterChip));
            chip.setText(point);
            chips.addView(chip);
        }
    }

    /** Les points cochés, séparés par « · ». */
    private String pointsChoisis() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chips.getChildCount(); i++) {
            Chip chip = (Chip) chips.getChildAt(i);
            if (!chip.isChecked()) continue;
            if (sb.length() > 0) sb.append(" · ");
            sb.append(chip.getText());
        }
        return sb.toString();
    }

    // ---------- « Publier mon avis » -> Accueil ----------
    private void publier() {
        if (note == 0) {
            message(getString(R.string.avis_need_rating));
            return;
        }
        String commentaire = ((EditText) findViewById(R.id.et_comment))
                .getText().toString().trim();
        boolean anonyme = ((CompoundButton) findViewById(R.id.sw_anonymous)).isChecked();

        boolean enregistre = avisTable.ajouter(rdv.getId(), Session.getId(this),
                rdv.getAvocatId(), note, pointsChoisis(), commentaire, anonyme);
        message(enregistre ? getString(R.string.avis_thanks)
                : "Vous avez déjà donné votre avis sur ce rendez-vous");

        Intent intent = new Intent(this, AccueilActivity.class);
        // Revient à l'accueil déjà ouvert au lieu d'en créer un nouveau
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    // ---------- Avis récents ----------
    /** Remplit list_avis ; aussi utilisé par le profil de l'avocat (F4). */
    static void afficherAvis(Activity ecran, List<Avis> recents) {
        LinearLayout liste = ecran.findViewById(R.id.list_avis);
        if (recents.isEmpty()) {
            TextView vide = new TextView(ecran);
            vide.setText("Aucun commentaire pour le moment");
            vide.setTextColor(ContextCompat.getColor(ecran, R.color.text_secondary));
            liste.addView(vide);
            return;
        }
        for (Avis a : recents) {
            View ligne = ecran.getLayoutInflater().inflate(R.layout.item_avis, liste, false);
            ((TextView) ligne.findViewById(R.id.tv_author)).setText(a.auteur);
            ((TextView) ligne.findViewById(R.id.tv_stars)).setText("★ " + a.note + "/5");
            ((TextView) ligne.findViewById(R.id.tv_date)).setText(a.getDateFormatee());
            TextView commentaire = ligne.findViewById(R.id.tv_comment);
            commentaire.setText(a.getTexte());
            commentaire.setVisibility(a.getTexte().isEmpty() ? View.GONE : View.VISIBLE);
            liste.addView(ligne);
        }
    }

    // ---------- Outils ----------
    /** « Me Salma Benjelloun » -> « SB ». */
    private String initiales(String nom) {
        StringBuilder sb = new StringBuilder();
        for (String mot : nom.replaceFirst("^Me\\s+", "").split("\\s+")) {
            if (!mot.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(mot.charAt(0)));
        }
        return sb.toString();
    }

    private void texte(int champ, String valeur) {
        ((TextView) findViewById(champ)).setText(valeur);
    }

    private void message(String texte) {
        Toast.makeText(this, texte, Toast.LENGTH_SHORT).show();
    }
}
