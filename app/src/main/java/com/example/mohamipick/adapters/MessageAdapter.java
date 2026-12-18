package com.example.mohamipick.adapters;

import com.example.mohamipick.R;
import com.example.mohamipick.models.Message;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.VH> {

    private static final int TYPE_SENT = 1;
    private static final int TYPE_RECEIVED = 2;

    private final List<Message> items; // liste "vivante" de la conversation
    private final SimpleDateFormat heure = new SimpleDateFormat("HH:mm", Locale.FRENCH);

    private final boolean moiAvocat; // qui lit la conversation ?

    public MessageAdapter(List<Message> items, boolean moiAvocat) {
        this.items = items;
        this.moiAvocat = moiAvocat;
    }

    @Override
    public int getItemViewType(int position) {
        boolean deMoi = items.get(position).isEnvoye() != moiAvocat;
        return deMoi ? TYPE_SENT : TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_SENT ? R.layout.item_message_sent : R.layout.item_message_received;
        return new VH(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Message m = items.get(position);
        h.tvMessage.setText(m.getDocumentNom() != null ? "📎 " + m.getDocumentNom() : m.getTexte());
        h.tvTime.setText(heure.format(new Date(m.getTimeMillis())));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvMessage, tvTime;
        VH(@NonNull View v) {
            super(v);
            tvMessage = v.findViewById(R.id.tv_message);
            tvTime = v.findViewById(R.id.tv_time);
        }
    }
}
