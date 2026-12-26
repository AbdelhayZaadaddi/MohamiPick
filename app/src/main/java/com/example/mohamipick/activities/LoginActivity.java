package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.Utilisateur;
import com.example.mohamipick.session.Session;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// F1 - Authentification
public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Déjà connecté : on va directement à l'accueil
        Utilisateur connecte = Session.getUtilisateur(this);
        if (connecte != null) {
            Session.connecter(this, connecte);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            // ime() : l'écran remonte quand le clavier s'ouvre
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        EditText inputEmail = findViewById(R.id.inputEmail);
        EditText inputPassword = findViewById(R.id.inputPassword);

        // « Se connecter » : le rôle vient du compte, pas d'un choix à l'écran
        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            Utilisateur utilisateur = new UtilisateurTable(this).connecter(
                    inputEmail.getText().toString(),
                    inputPassword.getText().toString().trim()); // trim() comme à l'inscription
            if (utilisateur == null) {
                Toast.makeText(this, "E-mail ou mot de passe incorrect", Toast.LENGTH_SHORT).show();
                return;
            }
            Session.connecter(this, utilisateur);
        });

        // Pas encore disponibles : on le dit à l'utilisateur
        findViewById(R.id.forgotPassword).setOnClickListener(v -> pasDisponible());
        findViewById(R.id.btnGoogle).setOnClickListener(v -> pasDisponible());

        // « Créer un compte » -> Inscription
        findViewById(R.id.linkRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void pasDisponible() {
        Toast.makeText(this, "Pas encore disponible", Toast.LENGTH_SHORT).show();
    }
}
