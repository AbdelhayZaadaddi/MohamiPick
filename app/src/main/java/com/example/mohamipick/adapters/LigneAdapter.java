package com.example.mohamipick.adapters;

import com.example.mohamipick.R;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Liste simple « titre + détail ». Chaque ligne est un tableau {titre, détail}. */
public class LigneAdapter extends RecyclerView.Adapter<LigneAdapter.VH> {

    private final List<String[]> lignes = new ArrayList<>();

    public void setLignes(List<String[]> nouvelles) {
        lignes.clear();
        lignes.addAll(nouvelles);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ligne, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        h.titre.setText(lignes.get(position)[0]);
        h.detail.setText(lignes.get(position)[1]);
    }

    @Override
    public int getItemCount() { return lignes.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView titre, detail;

        VH(@NonNull View v) {
            super(v);
            titre = v.findViewById(R.id.tvLigneTitre);
            detail = v.findViewById(R.id.tvLigneDetail);
        }
    }
}
