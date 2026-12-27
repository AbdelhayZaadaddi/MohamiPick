package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.AvisTable;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.PhotoAvocat;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.Avocat;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;
import com.example.mohamipick.session.Session;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

// F9 - Gestion du profil
public class ProfilUtilisateurActivity extends AppCompatActivity {

    private static final String CLE_EDITION = "edition";

    private UtilisateurTable utilisateurs;
    private Utilisateur moi;
    private Avocat fiche; // fiche publique de l'avocat, ou null pour un client ou un admin
    private boolean edition; // vrai pendant la modification des informations

    // Champs de la fiche publique (avocat)
    private static final int[] CHAMPS_AVOCAT = {R.id.sp_specialite, R.id.et_city, R.id.et_price,
            R.id.et_experience, R.id.et_languages};

    /** Galerie du téléphone : ne demande aucune permission. */
    private final ActivityResultLauncher<PickVisualMediaRequest> galerie =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                    this::changerPhoto);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        utilisateurs = new UtilisateurTable(this);
        moi = Session.getUtilisateur(this);

        // Même couleur que l'espace de l'utilisateur
        if (moi.role == Utilisateur.Role.AVOCAT) setTheme(R.style.Theme_MohamiPick_Avocat);
        if (moi.role == Utilisateur.Role.ADMIN) setTheme(R.style.Theme_MohamiPick_Admin);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profil_utilisateur);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // ime() : l'écran remonte quand le clavier s'ouvre
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        BarreNavigation.installer(this, R.id.nav_profil);

        // La fiche publique et la photo ne concernent que l'avocat
        if (moi.role == Utilisateur.Role.AVOCAT) fiche = new AvocatTable(this).getById(moi.id);
        findViewById(R.id.layout_avocat).setVisibility(fiche != null ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_photo).setVisibility(fiche != null ? View.VISIBLE : View.GONE);
        findViewById(R.id.btn_photo).setOnClickListener(v -> galerie.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        ((Spinner) findViewById(R.id.sp_specialite)).setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                getResources().getStringArray(R.array.specialites)));
        for (int champ : CHAMPS_AVOCAT) findViewById(champ).setEnabled(false);

        // Les statistiques et « Mes rendez-vous » ne concernent que le client
        if (moi.role != Utilisateur.Role.CLIENT) {
            findViewById(R.id.card_stats).setVisibility(View.GONE);
            findViewById(R.id.row_my_rdv).setVisibility(View.GONE);
            findViewById(R.id.header_profil).setBackgroundColor(ContextCompat.getColor(this,
                    moi.role == Utilisateur.Role.ADMIN ? R.color.admin : R.color.avocat));
        }
        afficherCompte();

        // Informations personnelles
        findViewById(R.id.btn_edit).setOnClickListener(v -> modeEdition(true));
        findViewById(R.id.btn_cancel_edit).setOnClickListener(v -> {
            afficherCompte(); // remet les anciennes valeurs
            modeEdition(false);
        });
        findViewById(R.id.btn_save).setOnClickListener(v -> enregistrer());

        // Préférences
        installerPreference(R.id.sw_notif_rdv, "notif_rdv");
        installerPreference(R.id.sw_notif_msg, "notif_msg");
        findViewById(R.id.row_language).setOnClickListener(v ->
                message("L'application est disponible en français uniquement"));

        // Compte
        findViewById(R.id.row_my_rdv).setOnClickListener(v ->
                startActivity(new Intent(this, MesRendezVousActivity.class)));
        findViewById(R.id.row_password).setOnClickListener(v -> changerMotDePasse());
        findViewById(R.id.btn_password).setOnClickListener(v -> changerMotDePasse());
        // « Se déconnecter » -> Login, en vidant la pile d'écrans
        findViewById(R.id.row_logout).setOnClickListener(v -> Session.deconnecter(this));
        findViewById(R.id.row_delete).setOnClickListener(v -> confirmerSuppression());

        // Après une rotation de l'écran, on reste en modification
        if (savedInstanceState != null && savedInstanceState.getBoolean(CLE_EDITION)) {
            modeEdition(true);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(CLE_EDITION, edition);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (moi.role == Utilisateur.Role.CLIENT) afficherStatistiques();
    }

    // ---------- Affichage ----------
    private void afficherCompte() {
        texte(R.id.tv_avatar, moi.getInitiales());
        texte(R.id.tv_name_header, moi.nom);
        texte(R.id.tv_email_header, moi.email);
        texte(R.id.tv_member_since, moi.getRoleLibelle());
        texte(R.id.et_name, moi.nom);
        texte(R.id.et_email, moi.email);
        texte(R.id.et_phone, moi.telephone);
        if (fiche != null) afficherFiche();
    }

    private void afficherFiche() {
        int position = Arrays.asList(getResources().getStringArray(R.array.specialites))
                .indexOf(fiche.specialite);
        ((Spinner) findViewById(R.id.sp_specialite)).setSelection(Math.max(position, 0));
        texte(R.id.et_city, fiche.ville);
        texte(R.id.et_price, chiffres(fiche.prix));            // « 300 DH » -> « 300 »
        texte(R.id.et_experience, chiffres(fiche.experience)); // « 8 ans » -> « 8 »
        texte(R.id.et_languages, fiche.langues);
        afficherPhoto();
    }

    /** Affiche la photo à la place des initiales, si l'avocat en a une. */
    private void afficherPhoto() {
        ImageView photo = findViewById(R.id.iv_photo);
        boolean existe = ProfilAvocatActivity.chargerPhoto(photo, moi.id);
        photo.setVisibility(existe ? View.VISIBLE : View.GONE);
    }

    /** Appelée au retour de la galerie ; image est null si l'avocat n'a rien choisi. */
    private void changerPhoto(Uri image) {
        if (image == null) return;
        boolean enregistree = PhotoAvocat.enregistrer(this, moi.id, image);
        if (enregistree) afficherPhoto();
        message(getString(enregistree ? R.string.profil_photo_saved : R.string.profil_photo_error));
    }

    private void afficherStatistiques() {
        RendezVousTable table = new RendezVousTable(this);
        List<RendezVous> tous = table.getAVenir(moi.id);
        tous.addAll(table.getPasses(moi.id));
        Set<Integer> avocats = new HashSet<>();
        for (RendezVous r : tous) avocats.add(r.getAvocatId());
        texte(R.id.tv_stat_rdv, String.valueOf(tous.size()));
        texte(R.id.tv_stat_avocats, String.valueOf(avocats.size()));
        texte(R.id.tv_stat_avis, String.valueOf(new AvisTable(this).compterParClient(moi.id)));
    }

    // ---------- Modifier les informations ----------
    /** Active ou bloque les champs, et affiche « Annuler / Enregistrer » ou « Modifier ». */
    private void modeEdition(boolean active) {
        edition = active;
        findViewById(R.id.et_name).setEnabled(active);
        findViewById(R.id.et_email).setEnabled(active);
        findViewById(R.id.et_phone).setEnabled(active);
        for (int champ : CHAMPS_AVOCAT) findViewById(champ).setEnabled(active);
        findViewById(R.id.btn_edit).setVisibility(active ? View.INVISIBLE : View.VISIBLE);
        findViewById(R.id.layout_edit_actions).setVisibility(active ? View.VISIBLE : View.GONE);
        effacerErreurs();
        if (active) findViewById(R.id.et_name).requestFocus();
    }

    private void enregistrer() {
        String nom = valeur(R.id.et_name);
        String email = valeur(R.id.et_email);
        String telephone = Utilisateur.nettoyerTelephone(valeur(R.id.et_phone));

        effacerErreurs();
        if (nom.isEmpty()) {
            erreur(R.id.til_name, getString(R.string.profil_invalid_name));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            erreur(R.id.til_email, "E-mail invalide");
            return;
        }
        if (!Utilisateur.telephoneValide(telephone)) {
            erreur(R.id.til_phone, getString(R.string.profil_invalid_phone));
            return;
        }
        if (fiche != null && !ficheValide()) return;

        // Comme à l'inscription : le nom d'un avocat commence par « Me »
        if (moi.role == Utilisateur.Role.AVOCAT && !nom.startsWith("Me ")) nom = "Me " + nom;

        if (!utilisateurs.modifier(moi, nom, email, telephone)) {
            erreur(R.id.til_email, "Cet e-mail est déjà utilisé");
            return;
        }
        moi = Session.getUtilisateur(this); // relit le compte modifié
        if (fiche != null) enregistrerFiche();
        afficherCompte();
        modeEdition(false);
        message(getString(R.string.profil_saved));
    }

    /** Contrôle les champs de l'avocat et affiche la première erreur trouvée. */
    private boolean ficheValide() {
        if (valeur(R.id.et_city).isEmpty()) {
            erreur(R.id.til_city, getString(R.string.profil_invalid_city));
        } else if (!valeur(R.id.et_price).matches("[1-9][0-9]{0,5}")) {
            erreur(R.id.til_price, getString(R.string.profil_invalid_price));
        } else if (!valeur(R.id.et_experience).matches("[0-9]{0,2}")) { // facultatif
            erreur(R.id.til_experience, getString(R.string.profil_invalid_experience));
        } else if (valeur(R.id.et_languages).isEmpty()) {
            erreur(R.id.til_languages, getString(R.string.profil_invalid_languages));
        } else {
            return true;
        }
        return false;
    }

    private void enregistrerFiche() {
        String specialite = ((Spinner) findViewById(R.id.sp_specialite))
                .getSelectedItem().toString();
        // Le libellé long ne change que si la spécialité change
        String detail = specialite.equals(fiche.specialite) ? fiche.specialiteDetail
                : "Spécialité : " + specialite;

        AvocatTable avocats = new AvocatTable(this);
        avocats.modifier(moi.id, specialite, detail, valeur(R.id.et_city),
                valeur(R.id.et_price) + " DH", experience(valeur(R.id.et_experience)),
                valeur(R.id.et_languages));
        fiche = avocats.getById(moi.id);
    }

    /** « 8 » -> « 8 ans », « 1 » -> « 1 an », vide -> « Non renseignée ». */
    private static String experience(String annees) {
        if (annees.isEmpty()) return "Non renseignée";
        int n = Integer.parseInt(annees);
        return n + (n > 1 ? " ans" : " an");
    }

    private static String chiffres(String texte) {
        return texte.replaceAll("\\D", "");
    }

    private void effacerErreurs() {
        erreur(R.id.til_name, null);
        erreur(R.id.til_email, null);
        erreur(R.id.til_phone, null);
        erreur(R.id.til_city, null);
        erreur(R.id.til_price, null);
        erreur(R.id.til_experience, null);
        erreur(R.id.til_languages, null);
    }

    // ---------- Préférences ----------
    /** Retient l'état de l'interrupteur pour ce compte. */
    private void installerPreference(int interrupteur, String nom) {
        SharedPreferences prefs = getSharedPreferences("preferences", Context.MODE_PRIVATE);
        String cle = nom + "_" + moi.id;
        CompoundButton bouton = findViewById(interrupteur);
        bouton.setSaveEnabled(false); // la valeur vient toujours des préférences
        bouton.setChecked(prefs.getBoolean(cle, true));
        bouton.setOnCheckedChangeListener((b, coche) ->
                prefs.edit().putBoolean(cle, coche).apply());
    }

    // ---------- Mot de passe ----------
    private void changerMotDePasse() {
        View vue = getLayoutInflater().inflate(R.layout.dialog_mot_de_passe, null);
        EditText ancien = vue.findViewById(R.id.et_ancien);
        EditText nouveau = vue.findViewById(R.id.et_nouveau);
        EditText confirmation = vue.findViewById(R.id.et_confirmation);

        AlertDialog dialogue = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.btn_change_password)
                .setView(vue)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
        // Remplace le clic par défaut : la fenêtre reste ouverte en cas d'erreur
        dialogue.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String mdp = nouveau.getText().toString().trim(); // trim() comme à l'inscription
            if (!utilisateurs.verifierMotDePasse(moi.id, ancien.getText().toString().trim())) {
                message("Mot de passe actuel incorrect");
            } else if (mdp.length() < 6) {
                message("Mot de passe : 6 caractères minimum");
            } else if (!mdp.equals(confirmation.getText().toString().trim())) {
                message("Les mots de passe ne correspondent pas");
            } else {
                utilisateurs.changerMotDePasse(moi.id, mdp);
                message("Mot de passe modifié ✓");
                dialogue.dismiss();
            }
        });
    }

    // ---------- Suppression du compte ----------
    private void confirmerSuppression() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer votre compte ?")
                .setMessage("Vos informations, vos rendez-vous et vos messages seront "
                        + "définitivement supprimés.")
                .setPositiveButton("Supprimer", (d, w) -> {
                    if (utilisateurs.supprimer(moi)) {
                        PhotoAvocat.supprimer(this, moi.id);
                        message("Compte supprimé");
                        Session.deconnecter(this);
                    } else {
                        message("Impossible : vous êtes le seul administrateur");
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    // ---------- Outils ----------
    private String valeur(int champ) {
        return ((EditText) findViewById(champ)).getText().toString().trim();
    }

    private void texte(int champ, String valeur) {
        ((TextView) findViewById(champ)).setText(valeur);
    }

    /** Affiche l'erreur sous le champ, ou l'efface si le message est null. */
    private void erreur(int champ, String message) {
        ((TextInputLayout) findViewById(champ)).setError(message);
    }

    private void message(String texte) {
        Toast.makeText(this, texte, Toast.LENGTH_SHORT).show();
    }
}
