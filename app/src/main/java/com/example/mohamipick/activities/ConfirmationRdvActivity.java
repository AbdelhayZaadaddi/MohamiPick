package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.RendezVous;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsCompat;

// F5 - Confirmation de la réservation
public class ConfirmationRdvActivity extends AppCompatActivity {

    public static final String EXTRA_RDV_ID = "rdv_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_confirmation_rdv);
        BordsEcran.installer(this, WindowInsetsCompat.Type.systemBars());

        // Relu dans la base : on affiche ce qui a vraiment été enregistré
        RendezVous rdv = new RendezVousTable(this)
                .getById(getIntent().getIntExtra(EXTRA_RDV_ID, -1));
        if (rdv == null) {
            Toast.makeText(this, R.string.confirmation_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ligne(R.id.tv_confirmation_avocat, R.string.confirmation_avocat, rdv.getAvocatNom());
        ligne(R.id.tv_confirmation_date, R.string.confirmation_date, rdv.getDateFormatee());
        ligne(R.id.tv_confirmation_type, R.string.confirmation_type, rdv.getTypeLibelle());
        ligne(R.id.tv_confirmation_motif, R.string.confirmation_motif, rdv.getMotif());

        findViewById(R.id.btn_mes_rdv).setOnClickListener(v -> {
            startActivity(new Intent(this, MesRendezVousActivity.class));
            finish();
        });
    }

    /** Remplit une ligne du résumé ; modele est un texte comme « Avocat : %1$s ». */
    private void ligne(int champ, @StringRes int modele, String valeur) {
        ((TextView) findViewById(champ)).setText(getString(modele, valeur));
    }
}
