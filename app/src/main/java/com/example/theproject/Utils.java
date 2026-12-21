package com.example.theproject;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// [AI] נכתב בעזרת Claude
/** פונקציות עזר: הצגת כסף ותאריכים, והמרת תמונה לטקסט (Base64) ובחזרה. */
public class Utils {

    /** למשל: 12,500 ₪ */
    public static String money(double amount) {
        return String.format(Locale.US, "%,.0f ₪", amount);
    }

    /** למשל: 21/12/2026 */
    public static String date(long millis) {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(new Date(millis));
    }

    /** למשל: 21/12 14:30 */
    public static String dateTime(long millis) {
        return new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(new Date(millis));
    }

    /** מקטין את התמונה, דוחס אותה ל-JPEG והופך אותה לטקסט שאפשר לשמור ב-Firestore. */
    public static String bitmapToBase64(Bitmap bitmap) {
        int maxSize = 800; // הצלע הארוכה תהיה לכל היותר 800 פיקסלים
        float scale = Math.min(1f, (float) maxSize / Math.max(bitmap.getWidth(), bitmap.getHeight()));
        int width = Math.round(bitmap.getWidth() * scale);
        int height = Math.round(bitmap.getHeight() * scale);
        Bitmap small = Bitmap.createScaledBitmap(bitmap, width, height, true);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        small.compress(Bitmap.CompressFormat.JPEG, 70, out);
        return Base64.encodeToString(out.toByteArray(), Base64.DEFAULT);
    }

    /** הופך את הטקסט ששמרנו בחזרה לתמונה. */
    public static Bitmap base64ToBitmap(String text) {
        byte[] bytes = Base64.decode(text, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }
}
