package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.AvisTable;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.models.Avocat;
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

// F4 - Consultation du profil d'un avocat
public class ProfilAvocatActivity extends AppCompatActivity {

    public static final String EXTRA_AVOCAT_ID = "avocat_id";
    public static final String EXTRA_PRIX = "avocat_prix";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profil_avocat);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Lu dans la base à chaque ouverture : la note et les avis sont toujours à jour
        Avocat avocat = new AvocatTable(this).getById(
                getIntent().getIntExtra(EXTRA_AVOCAT_ID, -1));
        if (avocat == null) {
            Toast.makeText(this, R.string.profil_avocat_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        texte(R.id.tv_initiales, avocat.getInitiales());
        texte(R.id.tv_nom_avocat, avocat.nom);
        texte(R.id.tv_specialite, avocat.specialiteDetail);
        texte(R.id.tv_experience, getString(R.string.profil_avocat_experience, avocat.experience));
        texte(R.id.tv_prix, getString(R.string.profil_avocat_prix, avocat.prix));
        texte(R.id.tv_langues, getString(R.string.profil_avocat_langues, avocat.langues));
        texte(R.id.tv_disponibilite,
                getString(R.string.profil_avocat_disponibilite, RendezVous.HORAIRES));
        texte(R.id.tv_avis, avocat.nbAvis == 0 ? getString(R.string.profil_avocat_aucun_avis)
                : getString(R.string.profil_avocat_note, avocat.getNoteTexte(), avocat.nbAvis));

        AvisActivity.afficherAvis(this, new AvisTable(this).getRecents(avocat.id));

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_reserver).setOnClickListener(v ->
                startActivity(new Intent(this, ReservationActivity.class)
                        .putExtra(EXTRA_AVOCAT_ID, avocat.id)
                        .putExtra(EXTRA_PRIX, avocat.prix)));
    }

    private void texte(int champ, String valeur) {
        ((TextView) findViewById(champ)).setText(valeur);
    }
}
