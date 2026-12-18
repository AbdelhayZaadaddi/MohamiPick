package com.example.mohamipick.adapters;

import com.example.mohamipick.R;
import com.example.mohamipick.models.RendezVous;
import com.example.mohamipick.models.Utilisateur;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/** Rendez-vous vus par l'avocat (même carte que le client : item_rendez_vous.xml). */
public class DemandeAdapter extends RecyclerView.Adapter<DemandeAdapter.VH> {

    public interface Listener {
        void onAccepter(RendezVous r);
        void onRefuser(RendezVous r);
        void onDiscuter(RendezVous r);
    }

    private final List<RendezVous> items = new ArrayList<>();
    private final Listener listener;

    public DemandeAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<RendezVous> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_rendez_vous, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        RendezVous r = items.get(position);

        h.tvInitiales.setText(new Utilisateur(0, r.getClientNom(), "", "",
                Utilisateur.Role.CLIENT).getInitiales());
        h.tvNom.setText(r.getClientNom());
        h.tvTelephone.setText(r.getClientTelephone());
        h.tvDate.setText(r.getDateFormatee());
        h.tvTypeMotif.setText(r.getTypeLibelle() + " · " + r.getMotif());
        RendezVousAdapter.appliquerStatut(h.tvStatut, r.getStatut());

        boolean enAttente = r.isAVenir() && r.getStatut() == RendezVous.Statut.EN_ATTENTE;
        boolean confirme = r.isAVenir() && r.getStatut() == RendezVous.Statut.CONFIRME;

        h.layoutActions.setVisibility(enAttente || confirme ? View.VISIBLE : View.GONE);
        h.btnRefuser.setVisibility(enAttente ? View.VISIBLE : View.GONE);
        h.btnAccepter.setVisibility(enAttente ? View.VISIBLE : View.GONE);
        h.btnDiscuter.setVisibility(confirme ? View.VISIBLE : View.GONE);

        h.btnRefuser.setText("Refuser");
        h.btnAccepter.setText("Accepter");
        h.btnDiscuter.setText("Discuter");
        h.btnRefuser.setOnClickListener(v -> listener.onRefuser(r));
        h.btnAccepter.setOnClickListener(v -> listener.onAccepter(r));
        h.btnDiscuter.setOnClickListener(v -> listener.onDiscuter(r));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvInitiales, tvNom, tvTelephone, tvStatut, tvDate, tvTypeMotif;
        final View layoutActions;
        final MaterialButton btnRefuser, btnAccepter, btnDiscuter;

        VH(@NonNull View v) {
            super(v);
            tvInitiales = v.findViewById(R.id.tv_initiales);
            tvNom = v.findViewById(R.id.tv_nom);
            tvTelephone = v.findViewById(R.id.tv_specialite);
            tvStatut = v.findViewById(R.id.tv_statut);
            tvDate = v.findViewById(R.id.tv_date);
            tvTypeMotif = v.findViewById(R.id.tv_type_motif);
            layoutActions = v.findViewById(R.id.layout_actions);
            btnRefuser = v.findViewById(R.id.btn_annuler);
            btnAccepter = v.findViewById(R.id.btn_reporter);
            btnDiscuter = v.findViewById(R.id.btn_rejoindre);
        }
    }
}
