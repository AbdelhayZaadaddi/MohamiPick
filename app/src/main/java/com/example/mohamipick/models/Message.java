package com.example.mohamipick.models;

public class Message {
    private final boolean envoye;        // true = envoyé par le client, false = par l'avocat
    private final String texte;
    private final String documentNom;    // null si message texte
    private final long timeMillis;

    public Message(boolean envoye, String texte, String documentNom, long timeMillis) {
        this.envoye = envoye;
        this.texte = texte;
        this.documentNom = documentNom;
        this.timeMillis = timeMillis;
    }

    public boolean isEnvoye() { return envoye; }
    public String getTexte() { return texte; }
    public String getDocumentNom() { return documentNom; }
    public long getTimeMillis() { return timeMillis; }
}
