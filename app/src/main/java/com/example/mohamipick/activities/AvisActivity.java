package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// F8 - Avis et notation (navigation seulement pour l'instant)
public class AvisActivity extends AppCompatActivity {

    // Mêmes clés que ConsultationActivity, qui ouvre cet écran
    public static final String EXTRA_RDV_ID = ConsultationActivity.EXTRA_RDV_ID;
    public static final String EXTRA_AVOCAT_ID = ConsultationActivity.EXTRA_AVOCAT_ID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_avis);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // « Envoyer l'avis » -> Accueil
        findViewById(R.id.btn_publish).setOnClickListener(v -> {
            Toast.makeText(this, R.string.review_sent, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, AccueilActivity.class);
            // Revient à l'accueil déjà ouvert au lieu d'en créer un nouveau
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
