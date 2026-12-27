package com.example.mohamipick.database;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Photo choisie par un avocat : un fichier JPEG dans le dossier privé de l'application. */
public class PhotoAvocat {

    private static final int TAILLE_MAX = 512; // pixels : suffisant pour un avatar

    private static File fichier(Context context, int avocatId) {
        return new File(context.getFilesDir(), "photo_avocat_" + avocatId + ".jpg");
    }

    /** La photo enregistrée, ou null si l'avocat n'en a pas choisi. */
    public static Bitmap lire(Context context, int avocatId) {
        return BitmapFactory.decodeFile(fichier(context, avocatId).getPath());
    }

    public static void supprimer(Context context, int avocatId) {
        fichier(context, avocatId).delete();
    }

    /** Copie l'image choisie, réduite et remise à l'endroit. Retourne false si elle est illisible. */
    public static boolean enregistrer(Context context, int avocatId, Uri image) {
        try {
            Bitmap photo = decoder(context, image);
            if (photo == null) return false;
            try (OutputStream sortie = new FileOutputStream(fichier(context, avocatId))) {
                return photo.compress(Bitmap.CompressFormat.JPEG, 90, sortie);
            }
        } catch (IOException | SecurityException e) {
            return false;
        }
    }

    private static Bitmap decoder(Context context, Uri image) throws IOException {
        // 1. Lire seulement la taille, pour ne pas charger une très grande photo en mémoire
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream flux = context.getContentResolver().openInputStream(image)) {
            BitmapFactory.decodeStream(flux, null, options);
        }
        int cote = Math.max(options.outWidth, options.outHeight);
        if (cote <= 0) return null;

        // 2. Charger l'image réduite
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (cote / (options.inSampleSize * 2) >= TAILLE_MAX) options.inSampleSize *= 2;
        Bitmap photo;
        try (InputStream flux = context.getContentResolver().openInputStream(image)) {
            photo = BitmapFactory.decodeStream(flux, null, options);
        }
        if (photo == null) return null;

        // 3. Les téléphones enregistrent souvent la photo couchée, avec l'angle à part (EXIF)
        int angle = angle(context, image);
        if (angle == 0) return photo;
        Matrix rotation = new Matrix();
        rotation.postRotate(angle);
        return Bitmap.createBitmap(photo, 0, 0, photo.getWidth(), photo.getHeight(), rotation, true);
    }

    private static int angle(Context context, Uri image) {
        try (InputStream flux = context.getContentResolver().openInputStream(image)) {
            switch (new ExifInterface(flux).getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL)) {
                case ExifInterface.ORIENTATION_ROTATE_90:  return 90;
                case ExifInterface.ORIENTATION_ROTATE_180: return 180;
                case ExifInterface.ORIENTATION_ROTATE_270: return 270;
                default: return 0;
            }
        } catch (IOException e) {
            return 0; // pas d'information : on garde l'image telle quelle
        }
    }
}
