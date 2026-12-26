package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.session.Session;
import com.example.mohamipick.adapters.RendezVousAdapter;
import com.example.mohamipick.database.AvisTable;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.RendezVous;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;

import java.util.Calendar;
import java.util.List;

public class MesRendezVousActivity extends AppCompatActivity implements RendezVousAdapter.Listener {

    private RendezVousTable repo;
    private RendezVousAdapter adapter;
    private TabLayout tabs;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mes_rendez_vous);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        BarreNavigation.installer(this, R.id.nav_rendez_vous);
        repo = new RendezVousTable(this);

        tvEmpty = findViewById(R.id.tv_empty);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        adapter = new RendezVousAdapter(this, new AvisTable(this));
        RecyclerView rv = findViewById(R.id.rv_rdv);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        tabs = findViewById(R.id.tabs);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { refresh(); }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        boolean aVenir = tabs.getSelectedTabPosition() <= 0;
        List<RendezVous> list = aVenir
                ? repo.getAVenir(Session.getId(this)) : repo.getPasses(Session.getId(this));
        adapter.setItems(list);
        tvEmpty.setText(aVenir ? R.string.empty_upcoming : R.string.empty_past);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ---------- Actions ----------
    @Override
    public void onAnnuler(RendezVous r) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Annuler le rendez-vous ?")
                .setMessage(r.getAvocatNom() + "\n" + r.getDateFormatee())
                .setPositiveButton("Oui, annuler", (d, w) -> {
                    repo.annuler(r.getId());
                    Toast.makeText(this, "Rendez-vous annulé", Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .setNegativeButton("Non", null)
                .show();
    }

    @Override
    public void onReporter(RendezVous r) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(r.getDateMillis());

        DatePickerDialog dp = new DatePickerDialog(this, (view, y, m, d) ->
                new TimePickerDialog(this, (tp, h, min) -> {
                    Calendar n = Calendar.getInstance();
                    n.set(y, m, d, h, min, 0);
                    n.set(Calendar.MILLISECOND, 0);
                    String erreur = repo.verifierDate(
                            r.getAvocatId(), n.getTimeInMillis(), r.getId());
                    if (erreur != null) {
                        Toast.makeText(this, erreur, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    repo.reporter(r.getId(), n.getTimeInMillis());
                    Toast.makeText(this, "Rendez-vous reporté, en attente de confirmation",
                            Toast.LENGTH_LONG).show();
                    refresh();
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show(),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dp.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dp.show();
    }

    @Override
    public void onRejoindre(RendezVous r) {
        Intent i = new Intent(this, ConsultationActivity.class);
        i.putExtra(ConsultationActivity.EXTRA_RDV_ID, r.getId());
        i.putExtra(ConsultationActivity.EXTRA_AVOCAT_ID, r.getAvocatId());
        startActivity(i);
    }

    @Override
    public void onDonnerAvis(RendezVous r) {
        Intent i = new Intent(this, AvisActivity.class);
        i.putExtra(AvisActivity.EXTRA_RDV_ID, r.getId());
        startActivity(i);
    }
}
