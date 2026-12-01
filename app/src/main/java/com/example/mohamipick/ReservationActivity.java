
package com.example.mohamipick;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ReservationActivity extends AppCompatActivity {

    private int avocatId;
    private String nom;
    private String specialite;
    private String telephone;
    private String prix;

    private Calendar dateRdv;
    private TextView tvDate;
    private TextView tvHeure;
    private RadioGroup rgType;
    private EditText etMotif;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        Intent intent = getIntent();

        avocatId = intent.getIntExtra(
                ProfilAvocatActivity.EXTRA_AVOCAT_ID, 11);
        nom = intent.getStringExtra(ProfilAvocatActivity.EXTRA_NOM);
        specialite = intent.getStringExtra(ProfilAvocatActivity.EXTRA_SPECIALITE);
        telephone = intent.getStringExtra(ProfilAvocatActivity.EXTRA_TELEPHONE);
        prix = intent.getStringExtra(ProfilAvocatActivity.EXTRA_PRIX);

        if (nom == null) nom = "Me Salma Benjelloun";
        if (specialite == null) specialite = "Droit de la famille";
        if (telephone == null) telephone = "+212600000001";
        if (prix == null) prix = "300 DH";

        tvDate = findViewById(R.id.tv_date);
        tvHeure = findViewById(R.id.tv_heure);
        rgType = findViewById(R.id.rg_type);
        etMotif = findViewById(R.id.et_motif);

        dateRdv = Calendar.getInstance();
        dateRdv.add(Calendar.DAY_OF_MONTH, 1);
        dateRdv.set(Calendar.HOUR_OF_DAY, 10);
        dateRdv.set(Calendar.MINUTE, 0);
        dateRdv.set(Calendar.SECOND, 0);

        afficherDate();
        afficherHeure();

        findViewById(R.id.btn_date).setOnClickListener(v -> choisirDate());
        findViewById(R.id.btn_heure).setOnClickListener(v -> choisirHeure());

        findViewById(R.id.btn_confirmer).setOnClickListener(v -> confirmer());

        findViewById(R.id.btn_retour).setOnClickListener(v -> finish());
    }

    private void choisirDate() {
        Calendar maintenant = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    dateRdv.set(Calendar.YEAR, year);
                    dateRdv.set(Calendar.MONTH, month);
                    dateRdv.set(Calendar.DAY_OF_MONTH, day);
                    afficherDate();
                },
                dateRdv.get(Calendar.YEAR),
                dateRdv.get(Calendar.MONTH),
                dateRdv.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(maintenant.getTimeInMillis());
        dialog.show();
    }

    private void choisirHeure() {
        new TimePickerDialog(
                this,
                (view, hour, minute) -> {
                    dateRdv.set(Calendar.HOUR_OF_DAY, hour);
                    dateRdv.set(Calendar.MINUTE, minute);
                    afficherHeure();
                },
                dateRdv.get(Calendar.HOUR_OF_DAY),
                dateRdv.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void afficherDate() {
        SimpleDateFormat format =
                new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
        tvDate.setText(format.format(dateRdv.getTime()));
    }

    private void afficherHeure() {
        SimpleDateFormat format =
                new SimpleDateFormat("HH:mm", Locale.FRANCE);
        tvHeure.setText(format.format(dateRdv.getTime()));
    }

    private void confirmer() {
        if (dateRdv.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this,
                    "Choisissez une date et une heure futures",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String motif = etMotif.getText().toString().trim();

        if (motif.isEmpty()) {
            etMotif.setError("Veuillez saisir le motif de consultation");
            etMotif.requestFocus();
            return;
        }

        int selectedId = rgType.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(this,
                    "Choisissez le type de consultation",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        RendezVous.Type type;

        if (selectedId == R.id.rb_cabinet) {
            type = RendezVous.Type.CABINET;
        } else if (selectedId == R.id.rb_appel) {
            type = RendezVous.Type.APPEL;
        } else {
            type = RendezVous.Type.VISIO;
        }

        int rdvId = RendezVousRepository.getInstance().ajouter(
                avocatId,
                nom,
                specialite,
                telephone,
                type,
                dateRdv.getTimeInMillis(),
                motif
        );

        Intent confirmation = new Intent(
                ReservationActivity.this,
                ConfirmationRdvActivity.class
        );

        confirmation.putExtra(ConfirmationRdvActivity.EXTRA_RDV_ID, rdvId);

        startActivity(confirmation);
        finish();
    }
}
