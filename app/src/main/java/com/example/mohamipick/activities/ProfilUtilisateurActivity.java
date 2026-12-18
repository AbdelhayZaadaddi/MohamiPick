package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;
import com.example.mohamipick.session.Session;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// F9 - Gestion du profil (navigation seulement pour l'instant)
public class ProfilUtilisateurActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Même couleur que l'espace de l'utilisateur
        Utilisateur.Role role = Session.getUtilisateur(this).role;
        if (role == Utilisateur.Role.AVOCAT) setTheme(R.style.Theme_MohamiPick_Avocat);
        if (role == Utilisateur.Role.ADMIN) setTheme(R.style.Theme_MohamiPick_Admin);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profil_utilisateur);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        afficherCompte(Session.getUtilisateur(this));
        BarreNavigation.installer(this, R.id.nav_profil);

        // « Mes rendez-vous » -> F6
        findViewById(R.id.row_my_rdv).setOnClickListener(v ->
                startActivity(new Intent(this, MesRendezVousActivity.class)));

        // « Se déconnecter » -> Login, en vidant la pile d'écrans
        findViewById(R.id.row_logout).setOnClickListener(v -> Session.deconnecter(this));
    }

    private void afficherCompte(Utilisateur moi) {
        texte(R.id.tv_avatar, moi.getInitiales());
        texte(R.id.tv_name_header, moi.nom);
        texte(R.id.tv_email_header, moi.email);
        texte(R.id.tv_member_since, moi.getRoleLibelle());
        texte(R.id.et_name, moi.nom);
        texte(R.id.et_email, moi.email);
        texte(R.id.et_phone, moi.telephone);

        // Les statistiques et « Mes rendez-vous » ne concernent que le client
        if (moi.role != Utilisateur.Role.CLIENT) {
            findViewById(R.id.card_stats).setVisibility(View.GONE);
            findViewById(R.id.row_my_rdv).setVisibility(View.GONE);
            couleur(moi.role == Utilisateur.Role.ADMIN ? R.color.admin : R.color.avocat);
            return;
        }
        RendezVousTable table = new RendezVousTable(this);
        List<RendezVous> tous = table.getAVenir(moi.id);
        tous.addAll(table.getPasses(moi.id));
        Set<Integer> avocats = new HashSet<>();
        for (RendezVous r : tous) avocats.add(r.getAvocatId());
        texte(R.id.tv_stat_rdv, String.valueOf(tous.size()));
        texte(R.id.tv_stat_avocats, String.valueOf(avocats.size()));
        texte(R.id.tv_stat_avis, "0"); // les avis ne sont pas encore enregistrés
    }

    private void couleur(int couleur) {
        findViewById(R.id.header_profil)
                .setBackgroundColor(ContextCompat.getColor(this, couleur));
    }

    private void texte(int champ, String valeur) {
        ((TextView) findViewById(champ)).setText(valeur);
    }
}
