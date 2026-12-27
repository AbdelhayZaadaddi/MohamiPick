package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.Avocat;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.session.Session;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipDrawable;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// F5 - Réservation d'un rendez-vous
public class ReservationActivity extends AppCompatActivity {

    private static final String CLE_JOUR = "jour";
    private static final String CLE_CRENEAU = "creneau";

    private RendezVousTable table;
    private int avocatId;
    private Calendar jour;    // jour affiché ; null tant que l'avocat n'est pas chargé
    private ChipGroup chips;  // une puce par créneau libre

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reservation);
        // ime() : l'écran remonte quand le clavier s'ouvre
        BordsEcran.installer(this,
                WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());

        avocatId = getIntent().getIntExtra(ProfilAvocatActivity.EXTRA_AVOCAT_ID, -1);
        Avocat avocat = new AvocatTable(this).getById(avocatId);
        if (avocat == null) {
            message(R.string.profil_avocat_introuvable);
            finish();
            return;
        }
        afficherAvocat(avocat);

        table = new RendezVousTable(this);
        chips = findViewById(R.id.chip_creneaux);
        if (savedInstanceState == null) {
            jour = prochainJourOuvre();
            afficherCreneaux(0);
        } else {
            // Après une rotation de l'écran, on garde le jour et le créneau choisis
            jour = Calendar.getInstance();
            jour.setTimeInMillis(savedInstanceState.getLong(CLE_JOUR));
            afficherCreneaux(savedInstanceState.getLong(CLE_CRENEAU));
        }

        findViewById(R.id.btn_date).setOnClickListener(v -> choisirDate());
        findViewById(R.id.btn_confirmer).setOnClickListener(v -> confirmer());
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (jour == null) return; // avocat introuvable
        outState.putLong(CLE_JOUR, jour.getTimeInMillis());
        outState.putLong(CLE_CRENEAU, creneauChoisi());
    }

    private void afficherAvocat(Avocat avocat) {
        texte(R.id.tv_initiales, avocat.getInitiales());
        texte(R.id.tv_nom_avocat, avocat.nom);
        texte(R.id.tv_specialite, avocat.specialiteDetail);
        texte(R.id.tv_prix, getString(R.string.profil_avocat_prix, avocat.prix));
    }

    // ---------- Date et créneaux ----------

    /** Demain, ou lundi si demain est un samedi ou un dimanche. */
    private static Calendar prochainJourOuvre() {
        Calendar c = Calendar.getInstance();
        do {
            c.add(Calendar.DAY_OF_MONTH, 1);
        } while (RendezVous.isWeekend(c.getTimeInMillis()));
        return c;
    }

    private void choisirDate() {
        DatePickerDialog dialog = new DatePickerDialog(this, (view, annee, mois, j) -> {
            jour.set(annee, mois, j);
            afficherCreneaux(0); // l'heure est à choisir de nouveau
        }, jour.get(Calendar.YEAR), jour.get(Calendar.MONTH), jour.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    /**
     * Affiche le jour et une puce par créneau libre.
     * choisi : le créneau à garder sélectionné s'il est encore libre, ou 0 pour aucun.
     */
    private void afficherCreneaux(long choisi) {
        texte(R.id.btn_date,
                new SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH).format(jour.getTime()));

        chips.removeAllViews();
        List<Long> libres = table.getCreneauxLibres(avocatId, jour);
        for (long debut : libres) {
            Chip chip = creerPuce(debut);
            chips.addView(chip);
            // Après addView : le groupe doit connaître la puce pour n'en garder qu'une cochée
            chip.setChecked(debut == choisi);
        }

        texte(R.id.tv_aucun_creneau, getString(R.string.resa_aucun_creneau, RendezVous.HORAIRES));
        findViewById(R.id.tv_aucun_creneau)
                .setVisibility(libres.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Une puce « 09:00 » ; son tag garde l'heure de début en millisecondes. */
    private Chip creerPuce(long debut) {
        Chip chip = new Chip(this);
        chip.setChipDrawable(ChipDrawable.createFromAttributes(this, null, 0, R.style.FilterChip));
        chip.setText(new SimpleDateFormat("HH:mm", Locale.FRENCH).format(new Date(debut)));
        chip.setTag(debut);
        chip.setSaveEnabled(false); // le choix est gardé par CLE_CRENEAU
        return chip;
    }

    /** Heure de début du créneau sélectionné, ou 0. */
    private long creneauChoisi() {
        View chip = chips.findViewById(chips.getCheckedChipId());
        return chip == null ? 0 : (long) chip.getTag();
    }

    // ---------- Confirmation ----------

    /** Le type de consultation coché, ou null. */
    private RendezVous.Type typeChoisi() {
        int id = ((RadioGroup) findViewById(R.id.rg_type)).getCheckedRadioButtonId();
        if (id == R.id.rb_cabinet) return RendezVous.Type.CABINET;
        if (id == R.id.rb_appel) return RendezVous.Type.APPEL;
        if (id == R.id.rb_visio) return RendezVous.Type.VISIO;
        return null;
    }

    /** Vérifie la saisie, enregistre le rendez-vous puis ouvre la confirmation. */
    private void confirmer() {
        RendezVous.Type type = typeChoisi();
        if (type == null) {
            message(R.string.resa_choisir_type);
            return;
        }
        long creneau = creneauChoisi();
        if (creneau == 0) {
            message(R.string.resa_choisir_creneau);
            return;
        }
        EditText etMotif = findViewById(R.id.et_motif);
        String motif = etMotif.getText().toString().trim();
        if (motif.isEmpty()) {
            etMotif.setError(getString(R.string.resa_saisir_motif));
            etMotif.requestFocus();
            return;
        }

        // Pendant que l'écran était ouvert, l'heure a pu passer ou un autre client réserver
        int rdvId = creneau <= System.currentTimeMillis() ? -1
                : table.ajouter(Session.getId(this), avocatId, type, creneau, motif);
        if (rdvId == -1) {
            message(R.string.resa_creneau_indisponible);
            afficherCreneaux(0); // la liste est remise à jour, le reste de la saisie est gardé
            return;
        }

        startActivity(new Intent(this, ConfirmationRdvActivity.class)
                .putExtra(ConfirmationRdvActivity.EXTRA_RDV_ID, rdvId));
        finish();
    }

    // ---------- Outils ----------

    private void texte(int champ, String valeur) {
        ((TextView) findViewById(champ)).setText(valeur);
    }

    private void message(@StringRes int texte) {
        Toast.makeText(this, texte, Toast.LENGTH_LONG).show();
    }
}
