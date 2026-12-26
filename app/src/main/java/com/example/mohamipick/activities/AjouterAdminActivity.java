package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.Utilisateur;
import com.example.mohamipick.session.Session;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Seul un administrateur peut créer un autre administrateur. */
public class AjouterAdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Utilisateur moi = Session.getUtilisateur(this);
        if (moi == null || moi.role != Utilisateur.Role.ADMIN) { // sécurité
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ajouter_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        findViewById(R.id.btnCreerAdmin).setOnClickListener(v -> creer());
    }

    private void creer() {
        String nom = texte(R.id.adminNom);
        String email = texte(R.id.adminEmail);
        String telephone = Utilisateur.nettoyerTelephone(texte(R.id.adminTelephone));
        String motDePasse = texte(R.id.adminMotDePasse);

        if (nom.isEmpty()) { message("Saisissez le nom"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { message("E-mail invalide"); return; }
        if (!Utilisateur.telephoneValide(telephone)) { message("Téléphone invalide"); return; }
        if (motDePasse.length() < 6) { message("Mot de passe : 6 caractères minimum"); return; }

        int id = new UtilisateurTable(this).ajouter(nom, email, telephone, motDePasse,
                Utilisateur.Role.ADMIN);
        if (id == -1) { message("Cet e-mail est déjà utilisé"); return; }

        message("Administrateur ajouté");
        finish();
    }

    private String texte(int champ) {
        return ((EditText) findViewById(champ)).getText().toString().trim();
    }

    private void message(String texte) {
        Toast.makeText(this, texte, Toast.LENGTH_SHORT).show();
    }
}
