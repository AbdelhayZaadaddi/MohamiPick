package com.example.mohamipick;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.mohamipick.activities.ProfilAvocatActivity;
import com.example.mohamipick.database.AvisTable;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Teste F4 : le profil affiche l'avocat demandé, sa note et ses avis. */
@RunWith(AndroidJUnit4.class)
public class ProfilAvocatTest {

    private Context context;
    private UtilisateurTable utilisateurs;
    private int clientId;
    private int avocatId;

    @Before
    public void preparer() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        utilisateurs = new UtilisateurTable(context);
        clientId = utilisateurs.ajouter("Test Client", "profil.client@mohamipick.ma",
                "+212611111111", "secret1", Utilisateur.Role.CLIENT);
        avocatId = utilisateurs.ajouter("Me Test Avocat", "profil.avocat@mohamipick.ma",
                "+212622222222", "secret1", Utilisateur.Role.AVOCAT);
        new AvocatTable(context).ajouter(avocatId, "Me Test Avocat", "Famille", "Rabat", "100",
                "+212622222222");
    }

    @After
    public void nettoyer() {
        for (int id : new int[]{clientId, avocatId}) {
            utilisateurs.supprimer(utilisateurs.getById(id));
        }
    }

    @Test
    public void afficheAvocatEtAvis() {
        try (ActivityScenario<ProfilAvocatActivity> ecran = ouvrir(avocatId)) {
            ecran.onActivity(a -> {
                assertEquals("TA", texte(a, R.id.tv_initiales)); // sans photo : les initiales
                assertEquals(View.VISIBLE, a.findViewById(R.id.tv_initiales).getVisibility());
                assertEquals(View.GONE, a.findViewById(R.id.iv_photo).getVisibility());
                assertEquals("Me Test Avocat", texte(a, R.id.tv_nom_avocat));
                assertEquals("Tarif : 100 DH / consultation", texte(a, R.id.tv_prix));
                assertEquals("Aucun avis", texte(a, R.id.tv_avis));
            });
        }

        int rdvId = new RendezVousTable(context).ajouter(clientId, avocatId,
                RendezVous.Type.VISIO, System.currentTimeMillis(), "Test");
        assertTrue(new AvisTable(context).ajouter(rdvId, clientId, avocatId, 4, "", "Très utile",
                false));

        try (ActivityScenario<ProfilAvocatActivity> ecran = ouvrir(avocatId)) {
            ecran.onActivity(a -> {
                assertEquals("★ 4,0/5 (1 avis)", texte(a, R.id.tv_avis));
                assertEquals(1, ((LinearLayout) a.findViewById(R.id.list_avis)).getChildCount());
                assertEquals("Test Client", texte(a, R.id.tv_author));
                assertEquals("Très utile", texte(a, R.id.tv_comment));
            });
        }
    }

    @Test
    public void affichePhoto() {
        try (ActivityScenario<ProfilAvocatActivity> ecran = ouvrir(11)) { // Me Salma (exemple)
            ecran.onActivity(a -> {
                assertEquals(View.VISIBLE, a.findViewById(R.id.iv_photo).getVisibility());
                assertEquals("Photo de Me Salma Benjelloun",
                        a.findViewById(R.id.iv_photo).getContentDescription());
                assertEquals(View.GONE, a.findViewById(R.id.tv_initiales).getVisibility());
            });
        }
    }

    @Test
    public void avocatIntrouvable() {
        try (ActivityScenario<ProfilAvocatActivity> ecran = ouvrir(-1)) {
            assertEquals(Lifecycle.State.DESTROYED, ecran.getState());
        }
    }

    private ActivityScenario<ProfilAvocatActivity> ouvrir(int id) {
        return ActivityScenario.launch(new Intent(context, ProfilAvocatActivity.class)
                .putExtra(ProfilAvocatActivity.EXTRA_AVOCAT_ID, id));
    }

    private static String texte(ProfilAvocatActivity a, int id) {
        return ((TextView) a.findViewById(id)).getText().toString();
    }
}
