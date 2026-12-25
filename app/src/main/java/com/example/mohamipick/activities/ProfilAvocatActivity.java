package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.models.RendezVous;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfilAvocatActivity extends AppCompatActivity {

    public static final String EXTRA_AVOCAT_ID = "avocat_id";
    public static final String EXTRA_NOM = "avocat_nom";
    public static final String EXTRA_SPECIALITE = "avocat_specialite";
    public static final String EXTRA_TELEPHONE = "avocat_telephone";
    public static final String EXTRA_EXPERIENCE = "avocat_experience";
    public static final String EXTRA_PRIX = "avocat_prix";
    public static final String EXTRA_LANGUES = "avocat_langues";
    public static final String EXTRA_AVIS = "avocat_avis";

    private int avocatId;
    private String nom;
    private String specialite;
    private String telephone;
    private String prix;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil_avocat);

        Intent intent = getIntent();

        avocatId = intent.getIntExtra(EXTRA_AVOCAT_ID, -1);
        nom = intent.getStringExtra(EXTRA_NOM);
        if (avocatId == -1 || nom == null) {
            Toast.makeText(this, "Avocat introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        specialite = getExtra(intent, EXTRA_SPECIALITE);
        telephone = getExtra(intent, EXTRA_TELEPHONE);
        prix = getExtra(intent, EXTRA_PRIX);

        String experience = getExtra(intent, EXTRA_EXPERIENCE);
        String langues = getExtra(intent, EXTRA_LANGUES);
        String avis = getExtra(intent, EXTRA_AVIS);

        TextView tvNom = findViewById(R.id.tv_nom_avocat);
        TextView tvSpecialite = findViewById(R.id.tv_specialite);
        TextView tvExperience = findViewById(R.id.tv_experience);
        TextView tvPrix = findViewById(R.id.tv_prix);
        TextView tvLangues = findViewById(R.id.tv_langues);
        TextView tvAvis = findViewById(R.id.tv_avis);
        TextView tvDisponibilite = findViewById(R.id.tv_disponibilite);

        tvNom.setText(nom);
        tvSpecialite.setText(specialite);
        tvExperience.setText("Expérience : " + experience);
        tvPrix.setText("Prix : " + prix);
        tvLangues.setText("Langues : " + langues);
        tvAvis.setText("Avis clients : " + avis);
        tvDisponibilite.setText("Disponibilité : " + RendezVous.HORAIRES);

        Button btnReserver = findViewById(R.id.btn_reserver);
        btnReserver.setOnClickListener(v -> {
            Intent reservation = new Intent(
                    ProfilAvocatActivity.this,
                    ReservationActivity.class
            );

            reservation.putExtra(EXTRA_AVOCAT_ID, avocatId);
            reservation.putExtra(EXTRA_NOM, nom);
            reservation.putExtra(EXTRA_SPECIALITE, specialite);
            reservation.putExtra(EXTRA_TELEPHONE, telephone);
            reservation.putExtra(EXTRA_PRIX, prix);

            startActivity(reservation);
        });

        findViewById(R.id.btn_retour).setOnClickListener(v -> finish());
    }

    private String getExtra(Intent intent, String key) {
        String valeur = intent.getStringExtra(key);
        return valeur == null || valeur.trim().isEmpty()
                ? "Non renseigné" : valeur;
    }
}
