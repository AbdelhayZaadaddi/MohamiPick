package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.RendezVous;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// F5 - Confirmation de la réservation
public class ConfirmationRdvActivity extends AppCompatActivity {

    public static final String EXTRA_RDV_ID = "rdv_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_confirmation_rdv);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        RendezVous rdv = new RendezVousTable(this)
                .getById(getIntent().getIntExtra(EXTRA_RDV_ID, -1));
        if (rdv == null) {
            Toast.makeText(this, R.string.confirmation_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        texte(R.id.tv_confirmation_avocat, getString(R.string.confirmation_avocat, rdv.getAvocatNom()));
        texte(R.id.tv_confirmation_date, getString(R.string.confirmation_date, rdv.getDateFormatee()));
        texte(R.id.tv_confirmation_type, getString(R.string.confirmation_type, rdv.getTypeLibelle()));
        texte(R.id.tv_confirmation_motif, getString(R.string.confirmation_motif, rdv.getMotif()));

        findViewById(R.id.btn_mes_rdv).setOnClickListener(v -> {
            startActivity(new Intent(this, MesRendezVousActivity.class));
            finish();
        });
    }

    private void texte(int champ, String valeur) {
        ((TextView) findViewById(champ)).setText(valeur);
    }
}
