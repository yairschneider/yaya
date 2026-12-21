package com.example.theproject.background;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.theproject.R;
import com.example.theproject.ui.LoginActivity;

// [AI] נכתב בעזרת Claude
/** הצגת התראה (Notification). לחיצה על ההתראה פותחת את האפליקציה. */
public class NotificationHelper {
    private static final String CHANNEL_ID = "construction";

    public static void show(Context context, int id, String title, String text) {
        // מ-Android 13 צריך הרשאה כדי להציג התראות
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // ערוץ התראות (חובה מ-Android 8). אם הוא כבר קיים - לא קורה כלום
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID, "עדכוני הפרויקט",
                NotificationManager.IMPORTANCE_HIGH));

        // מה ייפתח כשלוחצים על ההתראה
        Intent intent = new Intent(context, LoginActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, id, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_build)
                .setContentTitle(title)
                .setContentText(text)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);
        manager.notify(id, builder.build());
    }
}
