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

// F2 - Inscription
public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RadioGroup roleGroup = findViewById(R.id.roleGroup);

        // Flèche retour et « Se connecter » -> revient au login
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.linkLogin).setOnClickListener(v -> finish());

        // « S'inscrire » -> Accueil (pas encore de validation du formulaire)
        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            boolean isLawyer = roleGroup.getCheckedRadioButtonId() == R.id.tabLawyer;
            Intent intent = new Intent(this, AccueilActivity.class);
            intent.putExtra(AccueilActivity.EXTRA_ROLE,
                    isLawyer ? AccueilActivity.ROLE_AVOCAT : AccueilActivity.ROLE_CLIENT);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
