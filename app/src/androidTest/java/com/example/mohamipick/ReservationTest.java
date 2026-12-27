package com.example.mohamipick;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.EditText;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.mohamipick.activities.ProfilAvocatActivity;
import com.example.mohamipick.activities.ReservationActivity;
import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Calendar;
import java.util.List;

/** Teste F5 : un avocat ne peut pas avoir deux rendez-vous actifs en même temps. */
@RunWith(AndroidJUnit4.class)
public class ReservationTest {

    private static final long DATE = 1_900_000_000_000L;
    private static final long HEURE = RendezVous.DUREE_MILLIS;

    private Context context;
    private SharedPreferences session;
    private int ancienneSession;
    private UtilisateurTable utilisateurs;
    private RendezVousTable table;
    private int clientId;
    private int avocatId;
    private int autreAvocatId;

    @Before
    public void preparer() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        utilisateurs = new UtilisateurTable(context);
        table = new RendezVousTable(context);
        clientId = utilisateurs.ajouter("Test Client", "resa.client@mohamipick.ma",
                "+212611111111", "secret1", Utilisateur.Role.CLIENT);
        avocatId = creerAvocat(context, "resa.avocat1@mohamipick.ma");
        autreAvocatId = creerAvocat(context, "resa.avocat2@mohamipick.ma");

        session = context.getSharedPreferences("session", Context.MODE_PRIVATE);
        ancienneSession = session.getInt("utilisateur_id", -1);
        session.edit().putInt("utilisateur_id", clientId).commit();
    }

    @After
    public void nettoyer() {
        for (int id : new int[]{clientId, avocatId, autreAvocatId}) {
            utilisateurs.supprimer(utilisateurs.getById(id));
        }
        if (ancienneSession == -1) session.edit().clear().commit();
        else session.edit().putInt("utilisateur_id", ancienneSession).commit();
    }

    @Test
    public void creneauDejaPris() {
        int rdv = reserver(avocatId, DATE);
        assertNotEquals(-1, rdv);

        assertEquals(-1, reserver(avocatId, DATE));             // en attente : bloqué
        table.confirmer(rdv);
        assertEquals(-1, reserver(avocatId, DATE));             // confirmé : bloqué
        assertEquals(-1, reserver(avocatId, DATE + HEURE / 2)); // chevauchement
        assertEquals(-1, reserver(avocatId, DATE - HEURE / 2));

        assertNotEquals(-1, reserver(avocatId, DATE + HEURE));  // juste après : libre
        assertNotEquals(-1, reserver(autreAvocatId, DATE));     // autre avocat : libre

        table.annuler(rdv);
        assertNotEquals(-1, reserver(avocatId, DATE));          // annulé : créneau libéré
    }

    @Test
    public void creneauxLibres() {
        Calendar jour = Calendar.getInstance();
        jour.set(2035, Calendar.JANUARY, 1, 10, 0, 0); // un lundi
        jour.set(Calendar.MILLISECOND, 0);
        assertEquals(7, table.getCreneauxLibres(avocatId, jour).size());

        reserver(avocatId, jour.getTimeInMillis());
        List<Long> libres = table.getCreneauxLibres(avocatId, jour);
        assertEquals(6, libres.size());
        assertTrue(!libres.contains(jour.getTimeInMillis()));

        jour.set(Calendar.DAY_OF_MONTH, 6); // samedi
        assertEquals(0, table.getCreneauxLibres(avocatId, jour).size());
        jour.set(Calendar.YEAR, 2020);      // jour passé
        assertEquals(0, table.getCreneauxLibres(avocatId, jour).size());
    }

    @Test
    public void reserverDepuisLEcran() {
        Intent intent = new Intent(context, ReservationActivity.class)
                .putExtra(ProfilAvocatActivity.EXTRA_AVOCAT_ID, avocatId);
        long[] choisi = new long[1];
        try (ActivityScenario<ReservationActivity> ecran = ActivityScenario.launch(intent)) {
            ecran.onActivity(a -> {
                Chip chip = (Chip) ((ChipGroup) a.findViewById(R.id.chip_creneaux)).getChildAt(2);
                chip.performClick();
                choisi[0] = (long) chip.getTag();
                a.findViewById(R.id.rb_visio).performClick();
                a.findViewById(R.id.btn_confirmer).performClick(); // sans motif : refusé
                assertEquals(0, table.getPourAvocat(avocatId).size());
            });
            ecran.recreate(); // rotation : le créneau reste choisi
            ecran.onActivity(a -> {
                ChipGroup chips = a.findViewById(R.id.chip_creneaux);
                assertEquals(choisi[0], chips.findViewById(chips.getCheckedChipId()).getTag());

                // Un autre client prend le créneau : refusé, la puce disparaît, le motif reste
                ((EditText) a.findViewById(R.id.et_motif)).setText("Mon motif");
                int nombre = chips.getChildCount();
                reserver(avocatId, choisi[0]);
                a.findViewById(R.id.btn_confirmer).performClick();
                assertEquals(1, table.getPourAvocat(avocatId).size());
                assertEquals(nombre - 1, chips.getChildCount());
                assertEquals("Mon motif",
                        ((EditText) a.findViewById(R.id.et_motif)).getText().toString());

                chips.getChildAt(0).performClick();
                a.findViewById(R.id.btn_confirmer).performClick();
            });
        }
        RendezVous rdv = table.getPourAvocat(avocatId).get(0);
        assertEquals(2, table.getPourAvocat(avocatId).size());
        assertEquals("Mon motif", rdv.getMotif());
        assertEquals(RendezVous.Type.VISIO, rdv.getType());
        assertEquals(RendezVous.Statut.EN_ATTENTE, rdv.getStatut());
    }

    @Test
    public void barreEtatEtClavier() {
        Intent profil = new Intent(context, ProfilAvocatActivity.class)
                .putExtra(ProfilAvocatActivity.EXTRA_AVOCAT_ID, avocatId);
        try (ActivityScenario<ProfilAvocatActivity> ecran = ActivityScenario.launch(profil)) {
            ecran.onActivity(a -> verifierBords(a, R.id.btn_reserver, 0));
        }
        Intent resa = new Intent(context, ReservationActivity.class)
                .putExtra(ProfilAvocatActivity.EXTRA_AVOCAT_ID, avocatId);
        try (ActivityScenario<ReservationActivity> ecran = ActivityScenario.launch(resa)) {
            ecran.onActivity(a -> verifierBords(a, R.id.btn_confirmer, 600));
        }
    }

    /** Simule les barres système et le clavier : rien d'utile ne doit passer dessous. */
    private static void verifierBords(Activity a, int bouton, int clavier) {
        View main = a.findViewById(R.id.main);
        ViewCompat.dispatchApplyWindowInsets(main, new WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(0, 80, 0, 48))
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, clavier))
                .build());
        main.measure(View.MeasureSpec.makeMeasureSpec(main.getWidth(), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(main.getHeight(), View.MeasureSpec.EXACTLY));
        main.layout(main.getLeft(), main.getTop(), main.getRight(), main.getBottom());

        int[] ecran = new int[2];
        int[] vue = new int[2];
        main.getLocationInWindow(ecran);
        a.findViewById(R.id.btn_back).getLocationInWindow(vue);
        assertTrue(vue[1] - ecran[1] >= 80);

        View b = a.findViewById(bouton);
        b.getLocationInWindow(vue);
        assertTrue(vue[1] - ecran[1] + b.getHeight()
                <= main.getHeight() - Math.max(48, clavier));
    }

    private int reserver(int avocat, long date) {
        return table.ajouter(clientId, avocat, RendezVous.Type.VISIO, date, "Test");
    }

    private int creerAvocat(Context context, String email) {
        int id = utilisateurs.ajouter("Me Test", email, "+212622222222", "secret1",
                Utilisateur.Role.AVOCAT);
        new AvocatTable(context).ajouter(id, "Me Test", "Famille", "Rabat", "100", "+212622222222");
        return id;
    }
}
