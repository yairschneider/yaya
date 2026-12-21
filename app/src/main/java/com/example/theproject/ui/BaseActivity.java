package com.example.theproject.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.theproject.Session;
import com.example.theproject.model.Message;
import com.example.theproject.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

// [AI] נכתב בעזרת Claude
/** מחלקת בסיס לכל המסכים: כאן נמצא מה שכל המסכים צריכים, כדי לא לכתוב אותו שוב ושוב. */
public class BaseActivity extends AppCompatActivity {
    protected FirebaseFirestore db;  // מסד הנתונים בענן
    protected User user;             // המשתמש המחובר
    protected String projectId;      // הפרויקט שנבחר

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // כל המסכים מימין לשמאל (עברית), גם אם שפת הטלפון אנגלית
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        db = FirebaseFirestore.getInstance();
        user = Session.getUser(this);
        projectId = Session.getProjectId(this);
    }

    /** מציג חץ חזרה בסרגל העליון. */
    protected void showBackButton() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    /** לחיצה על חץ החזרה סוגרת את המסך. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /** הפרויקט שנבחר ב-Firestore (מכאן מגיעים לשלבים, להוצאות, לתמונות...). */
    protected DocumentReference project() {
        return db.collection("projects").document(projectId);
    }

    /** שולח הודעה לצוות. היא מופיעה מיד בדשבורד אצל כולם. */
    protected void sendMessage(String text) {
        Message message = new Message(text, user.getName(), user.getRole());
        project().collection("messages").add(message);
    }

    protected void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    /** יציאה מהחשבון וחזרה למסך ההתחברות. */
    protected void logout() {
        FirebaseAuth.getInstance().signOut();
        Session.clear(this);
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
