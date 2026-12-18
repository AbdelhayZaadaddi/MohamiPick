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

    public String getRoleLibelle() {
        switch (role) {
            case AVOCAT: return "Avocat";
            case ADMIN:  return "Administrateur";
            default:     return "Client";
        }
    }

    /** « Me Salma Benjelloun » -> « SB ». */
    public String getInitiales() {
        StringBuilder sb = new StringBuilder();
        for (String mot : nom.replaceFirst("^Me\\s+", "").split("\\s+")) {
            if (!mot.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(mot.charAt(0)));
        }
        return sb.toString();
    }
}
