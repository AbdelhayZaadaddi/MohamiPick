package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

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
    public static final String EXTRA_DISPONIBILITE = "avocat_disponibilite";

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

        avocatId = intent.getIntExtra(EXTRA_AVOCAT_ID, 11);
        nom = getExtra(intent, EXTRA_NOM, "Me Salma Benjelloun");
        specialite = getExtra(intent, EXTRA_SPECIALITE, "Droit de la famille");
        telephone = getExtra(intent, EXTRA_TELEPHONE, "+212600000001");
        prix = getExtra(intent, EXTRA_PRIX, "300 DH");

        String experience = getExtra(intent, EXTRA_EXPERIENCE, "8 ans");
        String langues = getExtra(intent, EXTRA_LANGUES, "Arabe, Français, Anglais");
        String avis = getExtra(intent, EXTRA_AVIS, "4.8/5 - 35 avis");
        String disponibilite = getExtra(intent, EXTRA_DISPONIBILITE,
                "Du lundi au vendredi");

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
        tvDisponibilite.setText("Disponibilité : " + disponibilite);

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

    private String getExtra(Intent intent, String key, String valeurDefaut) {
        String valeur = intent.getStringExtra(key);
        return valeur == null || valeur.trim().isEmpty()
                ? valeurDefaut : valeur;
    }
}
