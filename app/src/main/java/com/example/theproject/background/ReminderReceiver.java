package com.example.theproject.background;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// [AI] נכתב בעזרת Claude
/**
 * תזכורת לשלב בנייה: AlarmManager "מעיר" את ה-BroadcastReceiver הזה בזמן שנבחר,
 * והוא מציג התראה - גם אם האפליקציה סגורה.
 */
public class ReminderReceiver extends BroadcastReceiver {

    /** קביעת תזכורת. requestCode שונה לכל שלב, כדי שתזכורת חדשה לא תמחק תזכורת של שלב אחר. */
    public static void schedule(Context context, String stageId, String stageName, long time) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("stageName", stageName);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, stageId.hashCode(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent);
    }

    /** נקרא כשמגיע זמן התזכורת. */
    @Override
    public void onReceive(Context context, Intent intent) {
        String stageName = intent.getStringExtra("stageName");
        NotificationHelper.show(context, (int) System.currentTimeMillis(), "⏰ תזכורת", "לבדוק את השלב: " + stageName);
    }
}
