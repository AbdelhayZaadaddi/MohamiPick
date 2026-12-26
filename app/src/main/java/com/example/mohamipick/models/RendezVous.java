package com.example.mohamipick.models;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class RendezVous {

    public enum Type { CABINET, APPEL, VISIO }
    public enum Statut { EN_ATTENTE, CONFIRME, ANNULE, TERMINE }

    /** Durée d'une consultation : le rendez-vous reste actif pendant ce temps après son heure de début. */
    public static final long DUREE_MILLIS = 60 * 60_000L;

    /** Horaires communs à tous les avocats (voir isCreneauOuvert). */
    public static final String HORAIRES = "Du lundi au vendredi, 9h-12h et 14h-18h";

    private final int id;
    private final String clientNom;
    private final String clientTelephone;
    private final int avocatId;
    private final String avocatNom;
    private final String specialite;
    private final String avocatTelephone;
    private final Type type;
    private final long dateMillis;
    private final String motif;
    private final Statut statut;

    public RendezVous(int id, String clientNom, String clientTelephone, int avocatId, String avocatNom, String specialite,
                      String avocatTelephone, Type type, long dateMillis,
                      String motif, Statut statut) {
        this.id = id;
        this.clientNom = clientNom;
        this.clientTelephone = clientTelephone;
        this.avocatId = avocatId;
        this.avocatNom = avocatNom;
        this.specialite = specialite;
        this.avocatTelephone = avocatTelephone;
        this.type = type;
        this.dateMillis = dateMillis;
        this.motif = motif;
        this.statut = statut;
    }

    public int getId() { return id; }
    public String getClientNom() { return clientNom; }
    public String getClientTelephone() { return clientTelephone; }
    public int getAvocatId() { return avocatId; }
    public String getAvocatNom() { return avocatNom; }
    public String getSpecialite() { return specialite; }
    public String getAvocatTelephone() { return avocatTelephone; }
    public Type getType() { return type; }
    public long getDateMillis() { return dateMillis; }
    public String getMotif() { return motif; }
    public Statut getStatut() { return statut; }

    /** Rendez-vous à venir ou en cours, et encore actif (en attente ou confirmé). */
    public boolean isAVenir() {
        return System.currentTimeMillis() < dateMillis + DUREE_MILLIS
                && (statut == Statut.EN_ATTENTE || statut == Statut.CONFIRME);
    }

    /** Vrai dès que l'heure de début est passée. */
    public boolean isCommence() { return System.currentTimeMillis() >= dateMillis; }

    /** Vrai si la date tombe un samedi ou un dimanche. */
    public static boolean isWeekend(long dateMillis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(dateMillis);
        int jour = c.get(Calendar.DAY_OF_WEEK);
        return jour == Calendar.SATURDAY || jour == Calendar.SUNDAY;
    }

    /** Vrai si un rendez-vous d'une heure peut commencer à ce moment, selon HORAIRES. */
    public static boolean isCreneauOuvert(Calendar c) {
        int jour = c.get(Calendar.DAY_OF_WEEK);
        int heure = c.get(Calendar.HOUR_OF_DAY);
        return jour != Calendar.SATURDAY && jour != Calendar.SUNDAY
                && c.get(Calendar.MINUTE) == 0
                && (heure >= 9 && heure < 12 || heure >= 14 && heure < 18);
    }

    public String getDateFormatee() {
        String s = new SimpleDateFormat("EEE d MMM yyyy 'à' HH:mm", Locale.FRENCH)
                .format(new Date(dateMillis));
        return s.substring(0, 1).toUpperCase(Locale.FRENCH) + s.substring(1);
    }

    public String getTypeLibelle() {
        switch (type) {
            case APPEL: return "Appel";
            case VISIO: return "Visio";
            default:    return "Au cabinet";
        }
    }
}
