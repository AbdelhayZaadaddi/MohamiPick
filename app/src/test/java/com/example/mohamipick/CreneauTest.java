package com.example.mohamipick;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.mohamipick.models.RendezVous;

import org.junit.Test;

import java.util.Calendar;

/** F5 : horaires de réservation. Le 4 janvier 2027 est un lundi. */
public class CreneauTest {

    @Test
    public void horairesDeReservation() {
        assertTrue(ouvert(4, 9, 0));
        assertTrue(ouvert(4, 11, 0));
        assertTrue(ouvert(4, 14, 0));
        assertTrue(ouvert(8, 17, 0));   // vendredi

        assertFalse(ouvert(4, 8, 0));
        assertFalse(ouvert(4, 12, 0));
        assertFalse(ouvert(4, 13, 0));
        assertFalse(ouvert(4, 18, 0));
        assertFalse(ouvert(4, 10, 30)); // pas à l'heure pile
        assertFalse(ouvert(9, 10, 0));  // samedi
        assertFalse(ouvert(10, 10, 0)); // dimanche
    }

    private static boolean ouvert(int jour, int heure, int minute) {
        Calendar c = Calendar.getInstance();
        c.set(2027, Calendar.JANUARY, jour, heure, minute, 0);
        return RendezVous.isCreneauOuvert(c);
    }
}
