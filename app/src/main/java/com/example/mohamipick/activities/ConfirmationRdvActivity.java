
package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.Avocat;
import com.example.mohamipick.models.RendezVous;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ConfirmationRdvActivity extends AppCompatActivity {

    public static final String EXTRA_RDV_ID = "rdv_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation_rdv);

        int rdvId = getIntent().getIntExtra(EXTRA_RDV_ID, -1);

        RendezVous rdv = new RendezVousTable(this).getById(rdvId);

        if (rdv == null) {
            Toast.makeText(this,
                    "Rendez-vous introuvable",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvAvocat = findViewById(R.id.tv_confirmation_avocat);
        TextView tvDate = findViewById(R.id.tv_confirmation_date);
        TextView tvType = findViewById(R.id.tv_confirmation_type);
        TextView tvMotif = findViewById(R.id.tv_confirmation_motif);
        TextView tvStatut = findViewById(R.id.tv_confirmation_statut);

        SimpleDateFormat format =
                new SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.FRANCE);

        tvAvocat.setText("Avocat : " + rdv.getAvocatNom());
        tvDate.setText("Date : " +
                format.format(new Date(rdv.getDateMillis())));
        tvType.setText("Type : " + rdv.getTypeLibelle());
        tvMotif.setText("Motif : " + rdv.getMotif());
        tvStatut.setText("Statut : En attente de confirmation");

        findViewById(R.id.btn_mes_rdv).setOnClickListener(v -> {
            Intent intent = new Intent(
                    ConfirmationRdvActivity.this,
                    MesRendezVousActivity.class
            );
            startActivity(intent);
            finish();
        });
    }
}
