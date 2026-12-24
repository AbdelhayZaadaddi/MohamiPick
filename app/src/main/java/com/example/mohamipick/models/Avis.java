package com.example.mohamipick.models;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Un avis laissé par un client après une consultation. */
public class Avis {

    public final String auteur;       // « Client anonyme » si le client a choisi l'anonymat
    public final int note;            // de 1 à 5
    public final String points;       // ce que le client a apprécié, ex. « Ponctuel · À l'écoute »
    public final String commentaire;
    public final long dateMillis;

    public Avis(String auteur, int note, String points, String commentaire, long dateMillis) {
        this.auteur = auteur;
        this.note = note;
        this.points = points;
        this.commentaire = commentaire;
        this.dateMillis = dateMillis;
    }

    public String getDateFormatee() {
        return new SimpleDateFormat("d MMMM yyyy", Locale.FRENCH).format(new Date(dateMillis));
    }

    /** Les points appréciés puis le commentaire, sans ligne vide. */
    public String getTexte() {
        if (points.isEmpty()) return commentaire;
        if (commentaire.isEmpty()) return points;
        return points + "\n" + commentaire;
    }
}
