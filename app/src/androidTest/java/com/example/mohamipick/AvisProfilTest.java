package com.example.mohamipick;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.app.Instrumentation;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.inspector.WindowInspector;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.mohamipick.activities.AvisActivity;
import com.example.mohamipick.activities.ProfilAvocatActivity;
import com.example.mohamipick.activities.ProfilUtilisateurActivity;
import com.example.mohamipick.database.AvisTable;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.PhotoAvocat;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.Avis;
import com.example.mohamipick.models.Avocat;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/** Teste F8 (avis) et F9 (profil) avec un client et un avocat créés puis supprimés par le test. */
@RunWith(AndroidJUnit4.class)
public class AvisProfilTest {

    private static final String EMAIL = "test.client@mohamipick.ma";
    private static final String EMAIL_AVOCAT = "test.avocat@mohamipick.ma";

    private Context context;
    private UtilisateurTable utilisateurs;
    private SharedPreferences session;
    private int ancienneSession;
    private int clientId;
    private int avocatId;
    private int rdvId;

    @Before
    public void preparer() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        utilisateurs = new UtilisateurTable(context);
        clientId = utilisateurs.ajouter("Test Client", EMAIL, "+212611111111", "secret1",
                Utilisateur.Role.CLIENT);
        avocatId = utilisateurs.ajouter("Me Test Avocat", EMAIL_AVOCAT, "+212622222222", "secret1",
                Utilisateur.Role.AVOCAT);
        new AvocatTable(context).ajouter(avocatId, "Me Test Avocat", "Famille", "Rabat", "100",
                "+212622222222");
        rdvId = new RendezVousTable(context).ajouter(clientId, avocatId, RendezVous.Type.VISIO,
                System.currentTimeMillis(), "Test");

        session = context.getSharedPreferences("session", Context.MODE_PRIVATE);
        ancienneSession = session.getInt("utilisateur_id", -1);
        session.edit().putInt("utilisateur_id", clientId).commit();
    }

    @After
    public void nettoyer() {
        PhotoAvocat.supprimer(context, avocatId);
        for (int id : new int[]{clientId, avocatId}) {
            Utilisateur u = utilisateurs.getById(id);
            if (u != null) utilisateurs.supprimer(u);
        }
        if (ancienneSession == -1) session.edit().clear().commit();
        else session.edit().putInt("utilisateur_id", ancienneSession).commit();
    }

    @Test
    public void f8_publierUnAvis() {
        AvisTable table = new AvisTable(context);
        Intent intent = new Intent(context, AvisActivity.class)
                .putExtra(AvisActivity.EXTRA_RDV_ID, rdvId)
                .putExtra(AvisActivity.EXTRA_AVOCAT_ID, avocatId);
        try (ActivityScenario<AvisActivity> ecran = ActivityScenario.launch(intent)) {
            ecran.onActivity(a -> {
                assertEquals("Me Test Avocat", texte(a.findViewById(R.id.tv_nom)));
                a.findViewById(R.id.btn_publish).performClick(); // sans note : refusé
                assertFalse(table.existe(rdvId));

                a.findViewById(R.id.star4).performClick();
                assertEquals("Très bien", texte(a.findViewById(R.id.tv_rating_label)));
            });
            ecran.recreate(); // rotation : la note reste
            ecran.onActivity(a -> {
                assertEquals("Très bien", texte(a.findViewById(R.id.tv_rating_label)));
                Chip chip = (Chip) ((ChipGroup) a.findViewById(R.id.chip_group)).getChildAt(1);
                chip.performClick();
                assertTrue(chip.isChecked());
                ((EditText) a.findViewById(R.id.et_comment)).setText("Très utile");
                a.findViewById(R.id.btn_publish).performClick();
            });
        }

        Avis avis = table.getRecents(avocatId).get(0);
        assertEquals("Test Client", avis.auteur);
        assertEquals(4, avis.note);
        assertEquals("Ponctuel\nTrès utile", avis.getTexte());
        assertEquals(1, table.compterParClient(clientId));
        assertEquals(4.0, avocat().note, 0.001);
        assertEquals(1, avocat().nbAvis);

        // Un seul avis par rendez-vous : la moyenne ne change pas
        assertFalse(table.ajouter(rdvId, clientId, avocatId, 1, "", "", false));
        assertEquals(4.0, avocat().note, 0.001);

        // Deuxième avis, anonyme : moyenne (4 + 5) / 2
        int rdv2 = new RendezVousTable(context).ajouter(clientId, avocatId,
                RendezVous.Type.APPEL,
                System.currentTimeMillis() + 2 * RendezVous.DUREE_MILLIS, "Test 2");
        assertTrue(table.ajouter(rdv2, clientId, avocatId, 5, "", "", true));
        assertEquals("Client anonyme", table.getRecents(avocatId).get(0).auteur);
        assertEquals(4.5, avocat().note, 0.001);
    }

    @Test
    public void f9_modifierLeProfil() {
        try (ActivityScenario<ProfilUtilisateurActivity> ecran =
                     ActivityScenario.launch(ProfilUtilisateurActivity.class)) {
            ecran.onActivity(a -> {
                EditText nom = a.findViewById(R.id.et_name);
                EditText email = a.findViewById(R.id.et_email);
                assertFalse(nom.isEnabled());
                a.findViewById(R.id.btn_edit).performClick();
                assertTrue(nom.isEnabled());

                // E-mail d'un autre compte : refusé, rien n'est modifié
                nom.setText("Nouveau Nom");
                email.setText(EMAIL_AVOCAT);
                a.findViewById(R.id.btn_save).performClick();
                assertNotNull(((TextInputLayout) a.findViewById(R.id.til_email)).getError());
                assertEquals("Test Client", utilisateurs.getById(clientId).nom);

                email.setText(EMAIL);
                ((EditText) a.findViewById(R.id.et_phone)).setText("06 12 34 56 78");
                a.findViewById(R.id.btn_save).performClick();
                assertFalse(nom.isEnabled());
                assertEquals("Nouveau Nom", texte(a.findViewById(R.id.tv_name_header)));
                assertEquals(View.VISIBLE, a.findViewById(R.id.btn_edit).getVisibility());
            });
        }
        assertEquals("Nouveau Nom", utilisateurs.getById(clientId).nom);
        assertEquals("0612345678", utilisateurs.getById(clientId).telephone);
    }

    @Test
    public void f9_ficheAvocat() {
        // Un client ne voit ni la fiche ni le bouton photo
        try (ActivityScenario<ProfilUtilisateurActivity> ecran =
                     ActivityScenario.launch(ProfilUtilisateurActivity.class)) {
            ecran.onActivity(a -> {
                assertEquals(View.GONE, a.findViewById(R.id.layout_avocat).getVisibility());
                assertEquals(View.GONE, a.findViewById(R.id.btn_photo).getVisibility());
            });
        }

        session.edit().putInt("utilisateur_id", avocatId).commit();
        try (ActivityScenario<ProfilUtilisateurActivity> ecran =
                     ActivityScenario.launch(ProfilUtilisateurActivity.class)) {
            ecran.onActivity(a -> {
                EditText prix = a.findViewById(R.id.et_price);
                Spinner specialite = a.findViewById(R.id.sp_specialite);
                assertEquals("100", texte(prix));
                assertEquals("Famille", specialite.getSelectedItem());
                assertFalse(prix.isEnabled());

                a.findViewById(R.id.btn_edit).performClick();
                assertTrue(prix.isEnabled());
                specialite.setSelection(1); // Pénal
                ((EditText) a.findViewById(R.id.et_city)).setText("Fès");
                ((EditText) a.findViewById(R.id.et_experience)).setText("7");
                ((EditText) a.findViewById(R.id.et_languages)).setText("Arabe, Anglais");

                prix.setText("0"); // refusé : rien n'est enregistré
                a.findViewById(R.id.btn_save).performClick();
                assertNotNull(((TextInputLayout) a.findViewById(R.id.til_price)).getError());
                assertEquals("Rabat", avocat().ville);

                prix.setText("450");
            });
            ecran.recreate(); // rotation : les valeurs saisies restent
            ecran.onActivity(a -> {
                assertEquals("450", texte(a.findViewById(R.id.et_price)));
                a.findViewById(R.id.btn_save).performClick();
                assertFalse(a.findViewById(R.id.et_price).isEnabled());
            });
        }
        Avocat fiche = avocat();
        assertEquals("Pénal", fiche.specialite);
        assertEquals("Spécialité : Pénal", fiche.specialiteDetail);
        assertEquals("Fès", fiche.ville);
        assertEquals("450 DH", fiche.prix);
        assertEquals("7 ans", fiche.experience);
        assertEquals("Arabe, Anglais", fiche.langues);
    }

    @Test
    public void f9_photoAvocat() throws IOException {
        File image = new File(context.getCacheDir(), "test_photo.png");
        Bitmap bleu = Bitmap.createBitmap(3000, 1500, Bitmap.Config.ARGB_8888);
        bleu.eraseColor(Color.BLUE);
        try (OutputStream sortie = new FileOutputStream(image)) {
            bleu.compress(Bitmap.CompressFormat.PNG, 100, sortie);
        }
        assertFalse(PhotoAvocat.enregistrer(context, avocatId,
                Uri.fromFile(new File(context.getCacheDir(), "absente.png"))));
        assertNull(PhotoAvocat.lire(context, avocatId));
        assertTrue(PhotoAvocat.enregistrer(context, avocatId, Uri.fromFile(image)));
        assertTrue(PhotoAvocat.lire(context, avocatId).getWidth() < 1100); // réduite
        image.delete();

        // Visible dans « Mon profil » (F9) et sur le profil public (F4)
        session.edit().putInt("utilisateur_id", avocatId).commit();
        try (ActivityScenario<ProfilUtilisateurActivity> ecran =
                     ActivityScenario.launch(ProfilUtilisateurActivity.class)) {
            ecran.onActivity(a -> {
                assertEquals(View.VISIBLE, a.findViewById(R.id.btn_photo).getVisibility());
                assertEquals(View.VISIBLE, a.findViewById(R.id.iv_photo).getVisibility());
            });
        }
        try (ActivityScenario<ProfilAvocatActivity> ecran = ActivityScenario.launch(
                new Intent(context, ProfilAvocatActivity.class)
                        .putExtra(ProfilAvocatActivity.EXTRA_AVOCAT_ID, avocatId))) {
            ecran.onActivity(a -> assertEquals(View.VISIBLE,
                    a.findViewById(R.id.iv_photo).getVisibility()));
        }
    }

    @Test
    public void f9_motDePasseEtSuppression() {
        assertFalse(utilisateurs.verifierMotDePasse(clientId, "faux"));
        assertTrue(utilisateurs.verifierMotDePasse(clientId, "secret1"));
        utilisateurs.changerMotDePasse(clientId, "secret2");
        assertNull(utilisateurs.connecter(EMAIL, "secret1"));
        assertNotNull(utilisateurs.connecter(EMAIL, "secret2"));

        assertTrue(utilisateurs.supprimer(utilisateurs.getById(clientId)));
        assertNull(utilisateurs.getById(clientId));
        assertNull(new RendezVousTable(context).getById(rdvId));
    }

    /** Comme un utilisateur : glisser vers le bas, ouvrir la fenêtre, se tromper, puis réussir. */
    @Test
    public void f9_fenetreMotDePasse() {
        try (ActivityScenario<ProfilUtilisateurActivity> ecran =
                     ActivityScenario.launch(ProfilUtilisateurActivity.class)) {
            attendre(1500);
            // Bouton en haut du profil
            toucher(R.id.btn_password);
            assertNotNull(vue(R.id.et_ancien));
            toucher(android.R.id.button2); // Annuler
            assertNull(vue(R.id.et_ancien));

            // Ligne « Changer le mot de passe », tout en bas
            glisser();
            glisser();
            assertTrue(vue(R.id.row_password).getGlobalVisibleRect(new Rect()));
            toucher(R.id.row_password);

            saisir(R.id.et_ancien, "mauvais");
            saisir(R.id.et_nouveau, "nouveau1");
            saisir(R.id.et_confirmation, "nouveau1");
            toucher(android.R.id.button1); // refusé : la fenêtre reste ouverte
            assertNotNull(vue(R.id.et_ancien));
            assertTrue(utilisateurs.verifierMotDePasse(clientId, "secret1"));
            attendre(1500);

            saisir(R.id.et_ancien, "secret1");
            toucher(android.R.id.button1);
            assertNull(vue(R.id.et_ancien));
            assertTrue(utilisateurs.verifierMotDePasse(clientId, "nouveau1"));
            attendre(2000);
        }
    }

    // ---------- Gestes ----------
    private final Instrumentation robot = InstrumentationRegistry.getInstrumentation();

    /** Cherche une vue dans toutes les fenêtres ouvertes (écran et boîte de dialogue). */
    private View vue(int id) {
        View[] resultat = new View[1];
        robot.runOnMainSync(() -> {
            for (View racine : WindowInspector.getGlobalWindowViews()) {
                View v = racine.findViewById(id);
                if (v != null && v.isShown()) resultat[0] = v;
            }
        });
        return resultat[0];
    }

    private void toucher(int id) {
        View v = vue(id);
        assertNotNull(v);
        int[] p = new int[2];
        robot.runOnMainSync(() -> v.getLocationOnScreen(p));
        float x = p[0] + v.getWidth() / 2f;
        float y = p[1] + v.getHeight() / 2f;
        long debut = SystemClock.uptimeMillis();
        envoyer(debut, MotionEvent.ACTION_DOWN, x, y);
        attendre(120);
        envoyer(debut, MotionEvent.ACTION_UP, x, y);
        attendre(1200);
    }

    /** Glisse le doigt du bas vers le haut de l'écran. */
    private void glisser() {
        int largeur = context.getResources().getDisplayMetrics().widthPixels;
        int hauteur = context.getResources().getDisplayMetrics().heightPixels;
        long debut = SystemClock.uptimeMillis();
        float x = largeur / 2f;
        envoyer(debut, MotionEvent.ACTION_DOWN, x, hauteur * 0.75f);
        for (int i = 1; i <= 30; i++) {
            attendre(16);
            envoyer(debut, MotionEvent.ACTION_MOVE, x, hauteur * (0.75f - 0.5f * i / 30));
        }
        envoyer(debut, MotionEvent.ACTION_UP, x, hauteur * 0.25f);
        attendre(1200);
    }

    private void envoyer(long debut, int action, float x, float y) {
        MotionEvent e = MotionEvent.obtain(debut, SystemClock.uptimeMillis(), action, x, y, 0);
        e.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        robot.getUiAutomation().injectInputEvent(e, true);
        e.recycle();
    }

    private void saisir(int id, String texte) {
        EditText champ = (EditText) vue(id);
        robot.runOnMainSync(() -> champ.setText(""));
        for (char c : texte.toCharArray()) {
            robot.runOnMainSync(() -> champ.append(String.valueOf(c)));
            attendre(90);
        }
        attendre(300);
    }

    private static void attendre(long ms) {
        SystemClock.sleep(ms);
    }

    private Avocat avocat() {
        for (Avocat a : new AvocatTable(context).getTous()) if (a.id == avocatId) return a;
        throw new AssertionError("Avocat introuvable");
    }

    private static String texte(View v) {
        return ((TextView) v).getText().toString();
    }
}
