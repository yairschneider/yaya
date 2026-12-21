package com.example.theproject.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;

import com.example.theproject.R;
import com.example.theproject.Session;
import com.example.theproject.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

// [AI] נכתב בעזרת Claude
/** מסך התחברות והרשמה. בהרשמה בוחרים תפקיד, שקובע מה מותר לעשות באפליקציה. */
public class LoginActivity extends BaseActivity {
    private FirebaseAuth auth;
    private EditText editName, editEmail, editPassword, editPhone;
    private LinearLayout registerSection;
    private RadioGroup radioGroupRole;
    private Button buttonSubmit;
    private TextView textToggleMode;
    private ProgressBar progress;
    private boolean registerMode = false; // false = התחברות, true = הרשמה

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();

        // כבר מחובר? מדלגים על המסך
        if (auth.getCurrentUser() != null && user != null) {
            goNext();
            return;
        }

        setContentView(R.layout.activity_login);
        setTitle("התחברות והרשמה");

        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editPhone = findViewById(R.id.editPhone);
        registerSection = findViewById(R.id.registerSection);
        radioGroupRole = findViewById(R.id.radioGroupRole);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        textToggleMode = findViewById(R.id.textToggleMode);
        progress = findViewById(R.id.progress);

        textToggleMode.setOnClickListener(v -> setRegisterMode(!registerMode));
        buttonSubmit.setOnClickListener(v -> {
            if (registerMode) {
                register();
            } else {
                login();
            }
        });
    }

    /** מעבר בין מצב התחברות למצב הרשמה. */
    private void setRegisterMode(boolean register) {
        registerMode = register;
        if (register) {
            editName.setVisibility(View.VISIBLE);
            registerSection.setVisibility(View.VISIBLE);
            buttonSubmit.setText("הרשמה");
            textToggleMode.setText("כבר רשום? להתחברות");
        } else {
            editName.setVisibility(View.GONE);
            registerSection.setVisibility(View.GONE);
            buttonSubmit.setText("התחבר");
            textToggleMode.setText("אין לך חשבון? להרשמה");
        }
    }

    /** בדיקת האימייל והסיסמה. מחזיר true אם הם תקינים. */
    private boolean checkEmailAndPassword(String email, String password) {
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("כתובת אימייל לא תקינה");
            return false;
        }
        if (password.length() < 6) {
            editPassword.setError("לפחות 6 תווים");
            return false;
        }
        return true;
    }

    private void login() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString();
        if (!checkEmailAndPassword(email, password)) {
            return;
        }

        showLoading(true);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> loadUser(result.getUser().getUid()))
                .addOnFailureListener(e -> {
                    showLoading(false);
                    toast("אימייל או סיסמה שגויים");
                });
    }

    /** אחרי התחברות: קוראים את פרטי המשתמש (שם, תפקיד) מ-Firestore. */
    private void loadUser(String uid) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    User loaded = doc.toObject(User.class);
                    if (loaded == null) {
                        showLoading(false);
                        toast("לא נמצאו פרטי המשתמש");
                        return;
                    }
                    Session.saveUser(this, loaded);
                    toast("שלום " + loaded.getName());
                    goNext();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    toast("אין חיבור לשרת");
                });
    }

    private void register() {
        String name = editName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString();
        String phone = editPhone.getText().toString().trim();

        if (name.length() < 2) {
            editName.setError("נא להזין שם");
            return;
        }
        if (!checkEmailAndPassword(email, password)) {
            return;
        }
        if (!phone.matches("0\\d{8,9}")) {
            editPhone.setError("מספר טלפון, למשל 0501234567");
            return;
        }

        String role;
        int checked = radioGroupRole.getCheckedRadioButtonId();
        if (checked == R.id.radioEngineer) {
            role = User.ENGINEER;
        } else if (checked == R.id.radioClient) {
            role = User.CLIENT;
        } else {
            role = User.CONTRACTOR;
        }

        showLoading(true);
        // שלב 1: יצירת חשבון ב-Firebase Authentication (שם נשמרת הסיסמה)
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    // שלב 2: שמירת הפרטים (שם, טלפון, תפקיד) ב-Firestore, באוסף users
                    User newUser = new User(name, email, phone, role);
                    newUser.setId(result.getUser().getUid());
                    db.collection("users").document(newUser.getId()).set(newUser)
                            .addOnSuccessListener(unused -> {
                                Session.saveUser(this, newUser);
                                toast("נרשמת בהצלחה כ" + role);
                                goNext();
                            })
                            .addOnFailureListener(e -> {
                                showLoading(false);
                                toast("שמירת הפרטים נכשלה");
                            });
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    if (e instanceof FirebaseAuthUserCollisionException) {
                        editEmail.setError("האימייל הזה כבר רשום");
                    } else {
                        toast("ההרשמה נכשלה. בדקו את החיבור לאינטרנט");
                    }
                });
    }

    private void showLoading(boolean loading) {
        if (loading) {
            progress.setVisibility(View.VISIBLE);
            buttonSubmit.setEnabled(false);
        } else {
            progress.setVisibility(View.GONE);
            buttonSubmit.setEnabled(true);
        }
    }

    /** אם כבר נבחר פרויקט - ישר לדשבורד, אחרת לרשימת הפרויקטים. */
    private void goNext() {
        if (Session.getProjectId(this) != null) {
            startActivity(new Intent(this, DashboardActivity.class));
        } else {
            startActivity(new Intent(this, ProjectsActivity.class));
        }
        finish();
    }
}
