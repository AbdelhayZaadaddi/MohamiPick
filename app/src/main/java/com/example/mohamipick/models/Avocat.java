package com.example.mohamipick.models;

import java.text.Normalizer;
import java.util.Locale;

/** Un avocat affiché dans les listes (lu depuis la base SQLite). */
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
        return Utilisateur.initiales(nom);
    }

    public String getNoteTexte() {
        return String.format(Locale.FRANCE, "%.1f", note);
    }

    /** Vrai si le mot-clé apparaît dans le nom, la spécialité ou la ville. */
    public boolean correspond(String motCle) {
        String fiche = nom + " " + specialiteDetail + " " + specialite + " " + ville;
        return simplifier(fiche).contains(simplifier(motCle));
    }

    /** Minuscules et sans accents : « Pénal » -> « penal ». */
    private static String simplifier(String texte) {
        // NFD sépare la lettre et son accent, puis on supprime les accents (\p{M})
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.FRANCE);
    }
}
