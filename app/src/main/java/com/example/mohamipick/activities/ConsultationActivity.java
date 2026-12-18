package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import com.example.mohamipick.adapters.MessageAdapter;
import com.example.mohamipick.database.MessageTable;
import com.example.mohamipick.database.RendezVousTable;
import com.example.mohamipick.models.Message;
import com.example.mohamipick.models.RendezVous;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class ConsultationActivity extends AppCompatActivity {

    public static final String EXTRA_RDV_ID = "rdv_id";
    public static final String EXTRA_AVOCAT_ID = "avocat_id";

    private RendezVousTable rendezVousTable;
    private MessageTable messageTable;
    private RendezVous rdv;
    private List<Message> messages;
    private MessageAdapter adapter;
    private RecyclerView rv;
    private EditText etMessage;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Sélecteur de document (partage de pièces : contrat, PV, justificatifs…)
    private final ActivityResultLauncher<String[]> pickDocument =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) envoyer(null, nomFichier(uri));
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_consultation);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        rendezVousTable = new RendezVousTable(this);
        messageTable = new MessageTable(this);
        rdv = rendezVousTable.getById(getIntent().getIntExtra(EXTRA_RDV_ID, -1));
        if (rdv == null) { // rendez-vous introuvable
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tv_avocat_nom)).setText(rdv.getAvocatNom());
        ((TextView) findViewById(R.id.tv_sous_titre))
                .setText(rdv.getTypeLibelle() + " · " + rdv.getDateFormatee());

        messages = messageTable.getMessages(rdv.getId());
        if (messages.isEmpty()) { // première ouverture : message d'accueil de l'avocat
            Message accueil = new Message(false, "Bonjour, je suis disponible pour notre consultation.",
                    null, System.currentTimeMillis());
            messageTable.ajouter(rdv.getId(), accueil);
            messages.add(accueil);
        }
        adapter = new MessageAdapter(messages);
        rv = findViewById(R.id.rv_messages);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        lm.setStackFromEnd(true);
        rv.setLayoutManager(lm);
        rv.setAdapter(adapter);

        etMessage = findViewById(R.id.et_message);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_send).setOnClickListener(v -> {
            String t = etMessage.getText().toString().trim();
            if (t.isEmpty()) return;
            envoyer(t, null);
            etMessage.setText("");
            simulerReponse();
        });
        findViewById(R.id.btn_attach).setOnClickListener(v -> pickDocument.launch(new String[]{"*/*"}));
        findViewById(R.id.btn_call).setOnClickListener(v -> appeler());
        findViewById(R.id.btn_video).setOnClickListener(v -> lancerVisio());
        findViewById(R.id.btn_terminer).setOnClickListener(v -> confirmerFin());
    }

    // ---------- Messagerie ----------
    private void envoyer(String texte, String documentNom) {
        Message m = new Message(true, texte, documentNom, System.currentTimeMillis());
        ajouterMessage(m);
    }

    /** Démo : l'avocat répond automatiquement. À supprimer quand un vrai backend sera branché. */
    private void simulerReponse() {
        handler.postDelayed(() -> {
            ajouterMessage(new Message(false,
                    "Bien reçu, merci. Je regarde cela.", null, System.currentTimeMillis()));
        }, 1500);
    }

    /** Enregistre le message dans la base puis l'affiche. */
    private void ajouterMessage(Message m) {
        messageTable.ajouter(rdv.getId(), m);
        messages.add(m);
        adapter.notifyItemInserted(messages.size() - 1);
        rv.scrollToPosition(messages.size() - 1);
    }

    private String nomFichier(Uri uri) {
        String nom = null;
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) nom = c.getString(i);
            }
        }
        return nom != null ? nom : "document";
    }

    // ---------- Appel / Visio ----------
    private void appeler() {
        // ACTION_DIAL ouvre le composeur sans demander de permission
        Intent i = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + rdv.getAvocatTelephone()));
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Aucune application d'appel disponible", Toast.LENGTH_SHORT).show();
        }
    }

    private void lancerVisio() {
        // Salle Jitsi Meet unique par rendez-vous, ouverte dans le navigateur (gratuit, sans clé API)
        Uri salle = Uri.parse("https://meet.jit.si/MohamiPick-RDV-" + rdv.getId());
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, salle));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Aucun navigateur disponible", Toast.LENGTH_SHORT).show();
        }
    }

    // ---------- Fin de consultation -> AvisActivity (F8) ----------
    private void confirmerFin() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Terminer la consultation ?")
                .setPositiveButton("Terminer", (d, w) -> {
                    rendezVousTable.terminer(rdv.getId());
                    Intent i = new Intent(this, AvisActivity.class);
                    i.putExtra(EXTRA_RDV_ID, rdv.getId());
                    i.putExtra(EXTRA_AVOCAT_ID, rdv.getAvocatId());
                    startActivity(i);
                    finish();
                })
                .setNegativeButton("Continuer", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
