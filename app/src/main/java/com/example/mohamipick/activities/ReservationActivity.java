
package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.session.Session;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.RendezVous;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ReservationActivity extends AppCompatActivity {

    private static final String CLE_DATE = "date";

    private int avocatId;

    private Calendar dateRdv;
    private TextView tvDate;
    private TextView tvHeure;
    private RadioGroup rgType;
    private EditText etMotif;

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

        Intent intent = getIntent();

        avocatId = intent.getIntExtra(
                ProfilAvocatActivity.EXTRA_AVOCAT_ID, 11);

        tvDate = findViewById(R.id.tv_date);
        tvHeure = findViewById(R.id.tv_heure);
        rgType = findViewById(R.id.rg_type);
        etMotif = findViewById(R.id.et_motif);

        dateRdv = Calendar.getInstance();
        dateRdv.add(Calendar.DAY_OF_MONTH, 1);
        dateRdv.set(Calendar.HOUR_OF_DAY, 10);
        dateRdv.set(Calendar.MINUTE, 0);
        dateRdv.set(Calendar.SECOND, 0);
        dateRdv.set(Calendar.MILLISECOND, 0);
        // Pas de rendez-vous le week-end : on propose le lundi
        while (RendezVous.isWeekend(dateRdv.getTimeInMillis())) {
            dateRdv.add(Calendar.DAY_OF_MONTH, 1);
        }
        // Après une rotation de l'écran, on garde la date choisie
        if (savedInstanceState != null) {
            dateRdv.setTimeInMillis(savedInstanceState.getLong(CLE_DATE));
        }

        afficherDate();
        afficherHeure();

        findViewById(R.id.btn_date).setOnClickListener(v -> choisirDate());
        findViewById(R.id.btn_heure).setOnClickListener(v -> choisirHeure());

        findViewById(R.id.btn_confirmer).setOnClickListener(v -> confirmer());

        findViewById(R.id.btn_retour).setOnClickListener(v -> finish());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(CLE_DATE, dateRdv.getTimeInMillis());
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
        RendezVousTable table = new RendezVousTable(this);
        String erreur = table.verifierDate(avocatId, dateRdv.getTimeInMillis(), -1);
        if (erreur != null) {
            Toast.makeText(this, erreur, Toast.LENGTH_SHORT).show();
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

        int rdvId = table.ajouter(
                Session.getId(this), avocatId, type, dateRdv.getTimeInMillis(), motif);

        Intent confirmation = new Intent(
                ReservationActivity.this,
                ConfirmationRdvActivity.class
        );

        confirmation.putExtra(ConfirmationRdvActivity.EXTRA_RDV_ID, rdvId);

        startActivity(confirmation);
        finish();
    }
}
