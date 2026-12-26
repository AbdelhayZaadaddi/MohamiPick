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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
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
    private Calendar jour;
    private ChipGroup chips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reservation);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // ime() : l'écran remonte quand le clavier s'ouvre
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        avocatId = getIntent().getIntExtra(ProfilAvocatActivity.EXTRA_AVOCAT_ID, -1);
        Avocat avocat = new AvocatTable(this).getById(avocatId);
        if (avocat == null) {
            message(R.string.profil_avocat_introuvable);
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tv_initiales)).setText(avocat.getInitiales());
        ((TextView) findViewById(R.id.tv_nom_avocat)).setText(avocat.nom);
        ((TextView) findViewById(R.id.tv_specialite)).setText(avocat.specialiteDetail);
        ((TextView) findViewById(R.id.tv_prix))
                .setText(getString(R.string.profil_avocat_prix, avocat.prix));

        table = new RendezVousTable(this);
        chips = findViewById(R.id.chip_creneaux);

        jour = Calendar.getInstance();
        long creneau = 0; // aucun créneau choisi
        if (savedInstanceState != null) {
            // Après une rotation de l'écran, on garde le jour et le créneau choisis
            jour.setTimeInMillis(savedInstanceState.getLong(CLE_JOUR));
            creneau = savedInstanceState.getLong(CLE_CRENEAU);
        } else {
            // Demain, ou lundi si demain est un samedi ou un dimanche
            do {
                jour.add(Calendar.DAY_OF_MONTH, 1);
            } while (jour.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY
                    || jour.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY);
        }
        afficherCreneaux(creneau);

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

    private void choisirDate() {
        DatePickerDialog dialog = new DatePickerDialog(this, (view, annee, mois, j) -> {
            jour.set(annee, mois, j);
            afficherCreneaux(0);
        }, jour.get(Calendar.YEAR), jour.get(Calendar.MONTH), jour.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    /** Affiche le jour et une puce par créneau libre ; « choisi » reste sélectionné s'il est libre. */
    private void afficherCreneaux(long choisi) {
        String date = new SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH).format(jour.getTime());
        ((TextView) findViewById(R.id.btn_date)).setText(date);

        chips.removeAllViews();
        SimpleDateFormat heure = new SimpleDateFormat("HH:mm", Locale.FRENCH);
        List<Long> libres = table.getCreneauxLibres(avocatId, jour);
        for (long debut : libres) {
            Chip chip = new Chip(this);
            chip.setChipDrawable(
                    ChipDrawable.createFromAttributes(this, null, 0, R.style.FilterChip));
            chip.setText(heure.format(new Date(debut)));
            chip.setTag(debut);
            chip.setSaveEnabled(false); // le choix est gardé par CLE_CRENEAU
            chips.addView(chip);
            chip.setChecked(debut == choisi);
        }

        TextView vide = findViewById(R.id.tv_aucun_creneau);
        vide.setText(getString(R.string.resa_aucun_creneau, RendezVous.HORAIRES));
        vide.setVisibility(libres.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Heure de début du créneau sélectionné, ou 0. */
    private long creneauChoisi() {
        View chip = chips.findViewById(chips.getCheckedChipId());
        return chip == null ? 0 : (long) chip.getTag();
    }

    private void confirmer() {
        int typeId = ((RadioGroup) findViewById(R.id.rg_type)).getCheckedRadioButtonId();
        if (typeId == -1) {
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

        RendezVous.Type type = typeId == R.id.rb_cabinet ? RendezVous.Type.CABINET
                : typeId == R.id.rb_appel ? RendezVous.Type.APPEL : RendezVous.Type.VISIO;

        // L'heure a pu passer pendant que l'écran était ouvert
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

    private void message(@StringRes int texte) {
        Toast.makeText(this, texte, Toast.LENGTH_LONG).show();
    }
}
