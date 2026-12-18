package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;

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
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RadioGroup roleGroup = findViewById(R.id.roleGroup);

        // « Se connecter » -> Accueil (pas encore de vérification des identifiants)
        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            boolean isLawyer = roleGroup.getCheckedRadioButtonId() == R.id.tabLawyer;
            Intent intent = new Intent(this, AccueilActivity.class);
            intent.putExtra(AccueilActivity.EXTRA_ROLE,
                    isLawyer ? AccueilActivity.ROLE_AVOCAT : AccueilActivity.ROLE_CLIENT);
            // Vide la pile : le bouton Retour ne revient pas au login
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // « Créer un compte » -> Inscription
        findViewById(R.id.linkRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}
