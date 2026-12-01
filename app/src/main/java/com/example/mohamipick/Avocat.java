package com.example.mohamipick;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Un avocat affiché dans les listes (données d'exemple en attendant une vraie source). */
public class Avocat {

    public final int id;
    public final String nom;
    public final String specialite;        // libellé court, identique aux puces : « Famille », « Pénal »…
    public final String specialiteDetail;  // ex. « Droit de la famille »
    public final String ville;
    public final double note;
    public final int nbAvis;
    public final String prix;
    public final String telephone;
    public final String experience;
    public final String langues;

    public Avocat(int id, String nom, String specialite, String specialiteDetail, String ville,
                  double note, int nbAvis, String prix, String telephone,
                  String experience, String langues) {
        this.id = id;
        this.nom = nom;
        this.specialite = specialite;
        this.specialiteDetail = specialiteDetail;
        this.ville = ville;
        this.note = note;
        this.nbAvis = nbAvis;
        this.prix = prix;
        this.telephone = telephone;
        this.experience = experience;
        this.langues = langues;
    }

    /** Initiales sans le « Me » : « Me Salma Benjelloun » -> « SB ». */
    public String getInitiales() {
        StringBuilder sb = new StringBuilder();
        for (String mot : nom.replaceFirst("^Me\\s+", "").split("\\s+")) {
            if (!mot.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(mot.charAt(0)));
        }
        return sb.toString();
    }

    public String getNoteTexte() {
        return String.format(Locale.FRANCE, "%.1f", note);
    }

    /** Vrai si le mot-clé apparaît dans le nom, la spécialité ou la ville. */
    public boolean correspond(String motCle) {
        String m = motCle.toLowerCase(Locale.FRANCE);
        return nom.toLowerCase(Locale.FRANCE).contains(m)
                || specialiteDetail.toLowerCase(Locale.FRANCE).contains(m)
                || specialite.toLowerCase(Locale.FRANCE).contains(m)
                || ville.toLowerCase(Locale.FRANCE).contains(m);
    }

    public static List<Avocat> exemples() {
        return new ArrayList<>(Arrays.asList(
                new Avocat(11, "Me Salma Benjelloun", "Famille", "Droit de la famille", "Casablanca",
                        4.8, 35, "300 DH", "+212600000001", "8 ans", "Arabe, Français, Anglais"),
                new Avocat(12, "Me Karim Bennani", "Pénal", "Droit pénal", "Rabat",
                        4.7, 52, "400 DH", "+212600000002", "12 ans", "Arabe, Français"),
                new Avocat(13, "Me Yasmine El Idrissi", "Affaires", "Droit des affaires", "Casablanca",
                        4.9, 41, "500 DH", "+212600000003", "10 ans", "Arabe, Français, Anglais"),
                new Avocat(14, "Me Omar Tazi", "Travail", "Droit du travail", "Marrakech",
                        4.6, 28, "250 DH", "+212600000004", "6 ans", "Arabe, Français"),
                new Avocat(15, "Me Nadia Chraibi", "Immobilier", "Droit immobilier", "Tanger",
                        4.5, 19, "350 DH", "+212600000005", "9 ans", "Arabe, Français, Espagnol"),
                new Avocat(16, "Me Hamza Alaoui", "Fiscal", "Droit fiscal", "Fès",
                        4.7, 23, "450 DH", "+212600000006", "11 ans", "Arabe, Français")
        ));
    }
}
