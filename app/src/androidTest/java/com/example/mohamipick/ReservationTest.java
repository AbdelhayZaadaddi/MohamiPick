package com.example.mohamipick;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.mohamipick.database.AvocatTable;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.database.UtilisateurTable;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Teste F5 : un avocat ne peut pas avoir deux rendez-vous actifs en même temps. */
@RunWith(AndroidJUnit4.class)
public class ReservationTest {

    private static final long DATE = 1_900_000_000_000L;
    private static final long HEURE = RendezVous.DUREE_MILLIS;

    private UtilisateurTable utilisateurs;
    private RendezVousTable table;
    private int clientId;
    private int avocatId;
    private int autreAvocatId;

    @Before
    public void preparer() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        utilisateurs = new UtilisateurTable(context);
        table = new RendezVousTable(context);
        clientId = utilisateurs.ajouter("Test Client", "resa.client@mohamipick.ma",
                "+212611111111", "secret1", Utilisateur.Role.CLIENT);
        avocatId = creerAvocat(context, "resa.avocat1@mohamipick.ma");
        autreAvocatId = creerAvocat(context, "resa.avocat2@mohamipick.ma");
    }

    @After
    public void nettoyer() {
        for (int id : new int[]{clientId, avocatId, autreAvocatId}) {
            utilisateurs.supprimer(utilisateurs.getById(id));
        }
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
