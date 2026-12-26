package com.example.mohamipick.models;

/** Un compte : client, avocat ou administrateur. */
public class Utilisateur {

    public enum Role { CLIENT, AVOCAT, ADMIN }

    public final int id;
    public final String nom;
    public final String email;
    public final String telephone;
    public final Role role;

    public Utilisateur(int id, String nom, String email, String telephone, Role role) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
        this.role = role;
    }

    /** « 06 12-34.56 78 » -> « 0612345678 ». */
    public static String nettoyerTelephone(String telephone) {
        return telephone.replaceAll("[\\s.-]", "");
    }

    /** De 8 à 15 chiffres, avec ou sans « + » au début. */
    public static boolean telephoneValide(String telephone) {
        return telephone.matches("\\+?[0-9]{8,15}");
    }

    public String getRoleLibelle() {
        switch (role) {
            case AVOCAT: return "Avocat";
            case ADMIN:  return "Administrateur";
            default:     return "Client";
        }
    }

    public String getInitiales() {
        return initiales(nom);
    }

    /** « Me Salma Benjelloun » -> « SB » : la première lettre des 2 premiers mots, sans « Me ». */
    public static String initiales(String nom) {
        StringBuilder sb = new StringBuilder();
        for (String mot : nom.replaceFirst("^Me\\s+", "").split("\\s+")) {
            if (!mot.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(mot.charAt(0)));
        }
        return sb.toString();
    }
}
