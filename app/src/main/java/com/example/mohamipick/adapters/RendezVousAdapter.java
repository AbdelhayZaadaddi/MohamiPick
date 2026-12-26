package com.example.mohamipick.adapters;

import com.example.mohamipick.R;
import com.example.mohamipick.database.AvisTable;
import com.example.mohamipick.models.RendezVous;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class RendezVousAdapter extends RecyclerView.Adapter<RendezVousAdapter.VH> {

    public interface Listener {
        void onAnnuler(RendezVous r);
        void onReporter(RendezVous r);
        void onRejoindre(RendezVous r);
        void onDonnerAvis(RendezVous r);
    }

    private final List<RendezVous> items = new ArrayList<>();
    private final Listener listener;
    private final AvisTable avisTable;

    public RendezVousAdapter(Listener listener, AvisTable avisTable) {
        this.listener = listener;
        this.avisTable = avisTable;
    }

    public void setItems(List<RendezVous> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_rendez_vous, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        RendezVous r = items.get(position);

        h.tvInitiales.setText(initiales(r.getAvocatNom()));
        h.tvNom.setText(r.getAvocatNom());
        h.tvSpecialite.setText(r.getSpecialite());
        h.tvDate.setText(r.getDateFormatee());
        h.tvTypeMotif.setText(r.getTypeLibelle() + " · " + r.getMotif());
        appliquerStatut(h.tvStatut, r.getStatut());

        boolean actif = r.isAVenir();
        // Une consultation commencée ne peut plus être annulée ni reportée
        boolean modifiable = actif && !r.isCommence();
        boolean rejoindre = actif && r.getStatut() == RendezVous.Statut.CONFIRME;
        // Un seul avis par consultation terminée
        boolean donnerAvis = r.getStatut() == RendezVous.Statut.TERMINE
                && !avisTable.existe(r.getId());

        h.layoutActions.setVisibility(
                modifiable || rejoindre || donnerAvis ? View.VISIBLE : View.GONE);
        h.btnAnnuler.setVisibility(modifiable ? View.VISIBLE : View.GONE);
        h.btnReporter.setVisibility(modifiable ? View.VISIBLE : View.GONE);
        // Le même bouton sert à discuter avant la fin, puis à donner un avis
        h.btnRejoindre.setVisibility(rejoindre || donnerAvis ? View.VISIBLE : View.GONE);
        h.btnRejoindre.setText(donnerAvis ? "Donner un avis" : "Discuter");

        h.btnAnnuler.setOnClickListener(v -> listener.onAnnuler(r));
        h.btnReporter.setOnClickListener(v -> listener.onReporter(r));
        h.btnRejoindre.setOnClickListener(v -> {
            if (donnerAvis) listener.onDonnerAvis(r);
            else listener.onRejoindre(r);
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    private String initiales(String nom) {
        StringBuilder sb = new StringBuilder();
        for (String p : nom.split("\\s+")) {
            if (p.isEmpty() || p.equalsIgnoreCase("Me")) continue;
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (sb.length() == 2) break;
        }
        return sb.toString();
    }

    static void appliquerStatut(TextView tv, RendezVous.Statut statut) {
        Context c = tv.getContext();
        int bg, txt;
        String label;
        switch (statut) {
            case CONFIRME:
                bg = R.color.status_confirmed_bg; txt = R.color.status_confirmed_text; label = "Confirmé"; break;
            case ANNULE:
                bg = R.color.status_cancelled_bg; txt = R.color.status_cancelled_text; label = "Annulé"; break;
            case TERMINE:
                bg = R.color.status_done_bg; txt = R.color.status_done_text; label = "Terminé"; break;
            default:
                bg = R.color.status_pending_bg; txt = R.color.status_pending_text; label = "En attente";
        }
        tv.setText(label);
        tv.setTextColor(ContextCompat.getColor(c, txt));
        tv.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(c, bg)));
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvInitiales, tvNom, tvSpecialite, tvStatut, tvDate, tvTypeMotif;
        final View layoutActions;
        final MaterialButton btnAnnuler, btnReporter, btnRejoindre;

        VH(@NonNull View v) {
            super(v);
            tvInitiales = v.findViewById(R.id.tv_initiales);
            tvNom = v.findViewById(R.id.tv_nom);
            tvSpecialite = v.findViewById(R.id.tv_specialite);
            tvStatut = v.findViewById(R.id.tv_statut);
            tvDate = v.findViewById(R.id.tv_date);
            tvTypeMotif = v.findViewById(R.id.tv_type_motif);
            layoutActions = v.findViewById(R.id.layout_actions);
            btnAnnuler = v.findViewById(R.id.btn_annuler);
            btnReporter = v.findViewById(R.id.btn_reporter);
            btnRejoindre = v.findViewById(R.id.btn_rejoindre);
        }
    }
}
