package com.example.mohamipick.adapters;

import com.example.mohamipick.R;
import com.example.mohamipick.activities.ProfilAvocatActivity;
import com.example.mohamipick.models.Avocat;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Remplit item_avocat.xml ; un clic ouvre le profil de l'avocat (F4). */
public class AvocatAdapter extends RecyclerView.Adapter<AvocatAdapter.Holder> {

    private final List<Avocat> items = new ArrayList<>();

    public void setItems(List<Avocat> avocats) {
        items.clear();
        items.addAll(avocats);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_avocat, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Avocat a = items.get(position);
        h.initiales.setText(a.getInitiales());
        h.nom.setText(a.nom);
        h.specialite.setText(a.specialiteDetail);
        h.note.setText(a.getNoteTexte());
        h.avis.setText("(" + a.nbAvis + ")");
        h.ville.setText(a.ville);
        h.prix.setText(a.prix);
        h.itemView.setOnClickListener(v -> ouvrirProfil(v.getContext(), a));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private static void ouvrirProfil(Context context, Avocat a) {
        Intent i = new Intent(context, ProfilAvocatActivity.class);
        i.putExtra(ProfilAvocatActivity.EXTRA_AVOCAT_ID, a.id);
        i.putExtra(ProfilAvocatActivity.EXTRA_NOM, a.nom);
        i.putExtra(ProfilAvocatActivity.EXTRA_SPECIALITE, a.specialiteDetail);
        i.putExtra(ProfilAvocatActivity.EXTRA_TELEPHONE, a.telephone);
        i.putExtra(ProfilAvocatActivity.EXTRA_EXPERIENCE, a.experience);
        i.putExtra(ProfilAvocatActivity.EXTRA_PRIX, a.prix);
        i.putExtra(ProfilAvocatActivity.EXTRA_LANGUES, a.langues);
        i.putExtra(ProfilAvocatActivity.EXTRA_AVIS, a.getNoteTexte() + "/5 - " + a.nbAvis + " avis");
        context.startActivity(i);
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView initiales, nom, specialite, note, avis, ville, prix;

        Holder(@NonNull View v) {
            super(v);
            initiales = v.findViewById(R.id.avatarInitials);
            nom = v.findViewById(R.id.lawyerName);
            specialite = v.findViewById(R.id.lawyerSpecialty);
            note = v.findViewById(R.id.lawyerRating);
            avis = v.findViewById(R.id.lawyerReviews);
            ville = v.findViewById(R.id.lawyerCity);
            prix = v.findViewById(R.id.lawyerPrice);
        }
    }
}
