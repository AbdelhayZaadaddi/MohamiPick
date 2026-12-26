package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.Utilisateur;
import com.example.mohamipick.session.Session;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// F2 - Inscription (client ou avocat ; un administrateur est créé par un autre administrateur)
public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // ime() : l'écran remonte quand le clavier s'ouvre
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RadioGroup roleGroup = findViewById(R.id.roleGroup);
        View champsAvocat = findViewById(R.id.champsAvocat);
        Spinner spinnerSpecialite = findViewById(R.id.spinnerSpecialite);
        spinnerSpecialite.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                getResources().getStringArray(R.array.specialites)));

        // Les champs « avocat » ne s'affichent que si on choisit Avocat
        roleGroup.setOnCheckedChangeListener((group, id) ->
                champsAvocat.setVisibility(id == R.id.tabLawyer ? View.VISIBLE : View.GONE));
        champsAvocat.setVisibility(
                roleGroup.getCheckedRadioButtonId() == R.id.tabLawyer ? View.VISIBLE : View.GONE);

        // Flèche retour et « Se connecter » -> revient au login
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.linkLogin).setOnClickListener(v -> finish());

        findViewById(R.id.btnGoogle).setOnClickListener(v -> erreur("Pas encore disponible"));

        findViewById(R.id.btnRegister).setOnClickListener(v -> inscrire(
                roleGroup.getCheckedRadioButtonId() == R.id.tabLawyer));
    }

    private void inscrire(boolean avocat) {
        String nom = texte(R.id.inputFullName);
        String email = texte(R.id.inputEmail);
        String telephone = Utilisateur.nettoyerTelephone(texte(R.id.inputPhone));
        String motDePasse = texte(R.id.inputPassword);

        if (nom.isEmpty()) { erreur("Saisissez votre nom complet"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { erreur("E-mail invalide"); return; }
        if (!Utilisateur.telephoneValide(telephone)) { erreur("Téléphone invalide"); return; }
        if (motDePasse.length() < 6) { erreur("Mot de passe : 6 caractères minimum"); return; }
        if (!motDePasse.equals(texte(R.id.inputConfirmPassword))) {
            erreur("Les mots de passe ne correspondent pas");
            return;
        }

        String ville = texte(R.id.inputVille);
        String prix = texte(R.id.inputPrix);
        if (avocat && (ville.isEmpty() || prix.isEmpty())) {
            erreur("Saisissez votre ville et votre tarif");
            return;
        }
        if (avocat && !nom.startsWith("Me ")) nom = "Me " + nom;

        UtilisateurTable utilisateurs = new UtilisateurTable(this);
        int id = utilisateurs.ajouter(nom, email, telephone, motDePasse,
                avocat ? Utilisateur.Role.AVOCAT : Utilisateur.Role.CLIENT);
        if (id == -1) { erreur("Cet e-mail est déjà utilisé"); return; }

        if (avocat) {
            Spinner spinner = findViewById(R.id.spinnerSpecialite);
            new AvocatTable(this).ajouter(id, nom, spinner.getSelectedItem().toString(),
                    ville, prix, telephone);
        }
        Session.connecter(this, utilisateurs.getById(id));
    }

    private String texte(int champ) {
        return ((EditText) findViewById(champ)).getText().toString().trim();
    }

    private void erreur(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
