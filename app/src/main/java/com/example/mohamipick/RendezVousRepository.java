package com.example.mohamipick;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Source de données en mémoire (démo).
 * Pour la suite du projet, on pourra la remplacer par SQLite/Room ou Firebase
 * sans toucher aux activités : seules ces méthodes changeraient.
 */
public class RendezVousRepository {

    private static RendezVousRepository instance;

    public static synchronized RendezVousRepository getInstance() {
        if (instance == null) instance = new RendezVousRepository();
        return instance;
    }

    private final List<RendezVous> rdvs = new ArrayList<>();
    private final Map<Integer, List<Message>> messages = new HashMap<>();
    private int nextId = 100;

    private RendezVousRepository() {
        long jour = 24L * 3600_000L;
        long now = System.currentTimeMillis();
        rdvs.add(new RendezVous(1, 11, "Me Salma Benjelloun", "Droit de la famille", "+212600000001",
                RendezVous.Type.VISIO, now + 2 * jour, "Garde d'enfants", RendezVous.Statut.CONFIRME));
        rdvs.add(new RendezVous(2, 12, "Me Youssef El Amrani", "Droit pénal", "+212600000002",
                RendezVous.Type.CABINET, now + 5 * jour, "Première consultation", RendezVous.Statut.EN_ATTENTE));
        rdvs.add(new RendezVous(3, 13, "Me Imane Tazi", "Droit du travail", "+212600000003",
                RendezVous.Type.APPEL, now + jour, "Litige de licenciement", RendezVous.Statut.CONFIRME));
        rdvs.add(new RendezVous(4, 14, "Me Karim Alaoui", "Droit des affaires", "+212600000004",
                RendezVous.Type.VISIO, now - 10 * jour, "Création de société", RendezVous.Statut.TERMINE));
        rdvs.add(new RendezVous(5, 11, "Me Salma Benjelloun", "Droit de la famille", "+212600000001",
                RendezVous.Type.CABINET, now - 20 * jour, "Procédure de divorce", RendezVous.Statut.ANNULE));
    }

    // ---------- F5 : appelé par ReservationActivity pour enregistrer un rendez-vous ----------
    public int ajouter(int avocatId, String avocatNom, String specialite, String telephone,
                       RendezVous.Type type, long dateMillis, String motif) {
        int id = nextId++;
        rdvs.add(new RendezVous(id, avocatId, avocatNom, specialite, telephone,
                type, dateMillis, motif, RendezVous.Statut.EN_ATTENTE));
        return id;
    }

    // ---------- F6 ----------
    public List<RendezVous> getAVenir() {
        List<RendezVous> out = new ArrayList<>();
        for (RendezVous r : rdvs) if (r.isAVenir()) out.add(r);
        Collections.sort(out, (a, b) -> Long.compare(a.getDateMillis(), b.getDateMillis()));
        return out;
    }

    public List<RendezVous> getPasses() {
        List<RendezVous> out = new ArrayList<>();
        for (RendezVous r : rdvs) if (!r.isAVenir()) out.add(r);
        Collections.sort(out, (a, b) -> Long.compare(b.getDateMillis(), a.getDateMillis()));
        return out;
    }

    public RendezVous getById(int id) {
        for (RendezVous r : rdvs) if (r.getId() == id) return r;
        return null;
    }

    public void annuler(int id) {
        RendezVous r = getById(id);
        if (r != null) r.setStatut(RendezVous.Statut.ANNULE);
    }

    public void reporter(int id, long nouvelleDate) {
        RendezVous r = getById(id);
        if (r != null) {
            r.setDateMillis(nouvelleDate);
            r.setStatut(RendezVous.Statut.EN_ATTENTE); // l'avocat doit reconfirmer
        }
    }

    public void terminer(int id) {
        RendezVous r = getById(id);
        if (r != null) r.setStatut(RendezVous.Statut.TERMINE);
    }

    // ---------- F7 ----------
    public List<Message> getMessages(int rdvId) {
        List<Message> list = messages.get(rdvId);
        if (list == null) {
            list = new ArrayList<>();
            list.add(new Message(false, "Bonjour, je suis disponible pour notre consultation.",
                    null, System.currentTimeMillis()));
            messages.put(rdvId, list);
        }
        return list;
    }

    public void addMessage(int rdvId, Message m) {
        getMessages(rdvId).add(m);
    }
}
