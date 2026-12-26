package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.AvisTable;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.PhotoAvocat;
import com.example.mohamipick.models.Avocat;
import com.example.mohamipick.models.RendezVous;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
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
        afficherPhoto(avocat);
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

    /** Remplace les initiales par la photo, si l'avocat en a une. */
    private void afficherPhoto(Avocat avocat) {
        ImageView vue = findViewById(R.id.iv_photo);
        if (!chargerPhoto(vue, avocat.id)) return;
        vue.setContentDescription(getString(R.string.profil_avocat_photo, avocat.nom));
        vue.setVisibility(View.VISIBLE);
        findViewById(R.id.tv_initiales).setVisibility(View.GONE);
    }

    /**
     * Met dans la vue la photo choisie par l'avocat (F9), sinon celle de l'avocat d'exemple.
     * Retourne false s'il n'y a pas de photo. Aussi utilisé par ProfilUtilisateurActivity.
     */
    static boolean chargerPhoto(ImageView vue, int avocatId) {
        Bitmap choisie = PhotoAvocat.lire(vue.getContext(), avocatId);
        if (choisie != null) {
            vue.setImageBitmap(choisie);
            return true;
        }
        int exemple = photo(avocatId);
        if (exemple == 0) return false;
        vue.setImageResource(exemple);
        return true;
    }

    // Photos des avocats d'exemple (id de DatabaseHelper)
    private static int photo(int avocatId) {
        switch (avocatId) {
            case 11: return R.drawable.photo_salma;
            case 12: return R.drawable.photo_karim;
            case 13: return R.drawable.photo_yasmine;
            case 14: return R.drawable.photo_omar;
            case 15: return R.drawable.photo_nadia;
            case 16: return R.drawable.photo_hamza;
            default: return 0;
        }
    }

    private void texte(int champ, String valeur) {
        ((TextView) findViewById(champ)).setText(valeur);
    }
}
