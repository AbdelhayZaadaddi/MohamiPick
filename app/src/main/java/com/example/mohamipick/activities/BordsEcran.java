package com.example.mohamipick.activities;

import com.example.mohamipick.R;
import android.app.Activity;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Marges des écrans F4 et F5 : rien n'est caché sous les barres système ou le clavier. */
class BordsEcran {

    /** zones : ce que l'écran doit éviter, par exemple WindowInsetsCompat.Type.systemBars(). */
    static void installer(Activity ecran, int zones) {
        ViewCompat.setOnApplyWindowInsetsListener(ecran.findViewById(R.id.main), (v, insets) -> {
            Insets bords = insets.getInsets(zones);
            v.setPadding(bords.left, bords.top, bords.right, bords.bottom);
            return insets;
        });
    }
}
