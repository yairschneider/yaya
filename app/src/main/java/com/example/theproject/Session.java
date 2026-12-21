package com.example.theproject;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.theproject.model.User;

// [AI] נכתב בעזרת Claude
/**
 * שמירת פרטי המשתמש המחובר והפרויקט שנבחר בזיכרון הטלפון (SharedPreferences),
 * כדי שכל מסך יוכל לקרוא אותם בלי לפנות שוב לענן.
 */
public class Session {
    private static final String FILE = "session";

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static void saveUser(Context context, User user) {
        prefs(context).edit()
                .putString("userId", user.getId())
                .putString("userName", user.getName())
                .putString("userPhone", user.getPhone())
                .putString("userRole", user.getRole())
                .apply();
    }

    /** מחזיר את המשתמש המחובר, או null אם אף אחד לא מחובר. */
    public static User getUser(Context context) {
        SharedPreferences p = prefs(context);
        String id = p.getString("userId", null);
        if (id == null) {
            return null;
        }
        User user = new User(p.getString("userName", ""), "", p.getString("userPhone", ""),
                p.getString("userRole", User.CLIENT));
        user.setId(id);
        return user;
    }

    public static void setProjectId(Context context, String projectId) {
        prefs(context).edit().putString("projectId", projectId).apply();
    }

    /** מחזיר את מזהה הפרויקט שנבחר, או null אם עוד לא נבחר. */
    public static String getProjectId(Context context) {
        return prefs(context).getString("projectId", null);
    }

    /** ביציאה מהחשבון מוחקים הכל. */
    public static void clear(Context context) {
        prefs(context).edit().clear().apply();
    }
}
