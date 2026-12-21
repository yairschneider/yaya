package com.example.theproject.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.Session;
import com.example.theproject.Utils;
import com.example.theproject.adapter.MessageAdapter;
import com.example.theproject.background.BudgetCheckWorker;
import com.example.theproject.model.Expense;
import com.example.theproject.model.Message;
import com.example.theproject.model.Project;
import com.example.theproject.model.ProjectCalc;
import com.example.theproject.model.Stage;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

// [AI] נכתב בעזרת Claude
/** מסך ראשי: תמונת מצב של הפרויקט - התקדמות, תקציב והודעות אחרונות מהצוות. */
public class DashboardActivity extends BaseActivity {
    private ProgressBar progressBar;
    private TextView textProgress, textBudgetPlanned, textBudgetSpent, textBudgetWarning, textNoMessages;

    private Project project;
    private List<Stage> stages = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();
    private final ArrayList<Message> messages = new ArrayList<>();
    private MessageAdapter messageAdapter;

    // בקשת הרשאה להצגת התראות (נדרשת מ-Android 13)
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    toast("בלי הרשאה לא יופיעו תזכורות והתראות תקציב");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        progressBar = findViewById(R.id.progressBar);
        textProgress = findViewById(R.id.textProgress);
        textBudgetPlanned = findViewById(R.id.textBudgetPlanned);
        textBudgetSpent = findViewById(R.id.textBudgetSpent);
        textBudgetWarning = findViewById(R.id.textBudgetWarning);
        textNoMessages = findViewById(R.id.textNoMessages);

        RecyclerView recyclerMessages = findViewById(R.id.recyclerMessages);
        recyclerMessages.setLayoutManager(new LinearLayoutManager(this));
        messageAdapter = new MessageAdapter(messages);
        recyclerMessages.setAdapter(messageAdapter);

        // ניווט לשאר המסכים
        findViewById(R.id.buttonStages).setOnClickListener(v -> startActivity(new Intent(this, StagesActivity.class)));
        findViewById(R.id.cardProgress).setOnClickListener(v -> startActivity(new Intent(this, StagesActivity.class)));
        findViewById(R.id.buttonBudget).setOnClickListener(v -> startActivity(new Intent(this, BudgetActivity.class)));
        findViewById(R.id.cardBudget).setOnClickListener(v -> startActivity(new Intent(this, BudgetActivity.class)));
        findViewById(R.id.buttonPhotos).setOnClickListener(v -> startActivity(new Intent(this, PhotosActivity.class)));
        findViewById(R.id.buttonSite).setOnClickListener(v -> startActivity(new Intent(this, SiteActivity.class)));
        findViewById(R.id.buttonNewMessage).setOnClickListener(v -> showNewMessageDialog());

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
        // בדיקת חריגה מהתקציב ברקע, פעמיים ביום
        BudgetCheckWorker.schedule(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        // ארבע האזנות בזמן אמת: כל שינוי של מישהו מהצוות מופיע כאן מיד

        project().addSnapshotListener(this, (doc, error) -> {
            if (doc == null || !doc.exists()) {
                return;
            }
            project = doc.toObject(Project.class);
            setTitle(project.getName());
            getSupportActionBar().setSubtitle(user.getName() + " · " + user.getRole()
                    + " · " + project.getMemberIds().size() + " בצוות");
            showBudget();
        });

        project().collection("stages").addSnapshotListener(this, (value, error) -> {
            if (value == null) {
                return;
            }
            stages = value.toObjects(Stage.class);
            showProgress();
        });

        project().collection("expenses").addSnapshotListener(this, (value, error) -> {
            if (value == null) {
                return;
            }
            expenses = value.toObjects(Expense.class);
            showBudget();
        });

        // חמש ההודעות האחרונות, מהחדשה לישנה
        project().collection("messages")
                .orderBy("time", Query.Direction.DESCENDING)
                .limit(5)
                .addSnapshotListener(this, (value, error) -> {
                    if (value == null) {
                        return;
                    }
                    messages.clear();
                    messages.addAll(value.toObjects(Message.class));
                    messageAdapter.notifyDataSetChanged();
                    if (messages.isEmpty()) {
                        textNoMessages.setVisibility(View.VISIBLE);
                    } else {
                        textNoMessages.setVisibility(View.GONE);
                    }
                });
    }

    private void showProgress() {
        int percent = ProjectCalc.progressPercent(stages);
        int done = 0;
        for (Stage stage : stages) {
            if (Stage.DONE.equals(stage.getStatus())) {
                done++;
            }
        }
        progressBar.setProgress(percent);
        textProgress.setText(percent + "% הושלם · " + done + " מתוך " + stages.size() + " שלבים");
    }

    private void showBudget() {
        if (project == null) {
            return;
        }
        double spent = ProjectCalc.approvedTotal(expenses);
        double pending = ProjectCalc.pendingTotal(expenses);
        textBudgetPlanned.setText("תקציב מתוכנן: " + Utils.money(project.getBudget()));
        textBudgetSpent.setText("הוצא עד עכשיו: " + Utils.money(spent));

        String warning = "";
        if (spent > project.getBudget()) {
            warning = "⚠ חריגה של " + Utils.money(spent - project.getBudget()) + " מהתקציב\n";
        }
        if (pending > 0) {
            warning = warning + "⏳ " + Utils.money(pending) + " ממתינים לאישור";
        }
        textBudgetWarning.setText(warning.trim());
        if (warning.isEmpty()) {
            textBudgetWarning.setVisibility(View.GONE);
        } else {
            textBudgetWarning.setVisibility(View.VISIBLE);
        }
    }

    private void showNewMessageDialog() {
        EditText input = new EditText(this);
        input.setHint("מה חדש באתר?");

        new AlertDialog.Builder(this)
                .setTitle("הודעה לצוות")
                .setView(input)
                .setPositiveButton("שליחה", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        sendMessage(text);
                    }
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share_code && project != null) {
            // שיתוף קוד ההצטרפות בוואטסאפ, SMS וכו'
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, "הצטרפו לפרויקט \"" + project.getName()
                    + "\" באפליקציה בונים ביחד. קוד ההצטרפות: " + project.getJoinCode());
            startActivity(Intent.createChooser(share, "שיתוף קוד הפרויקט"));
            return true;
        } else if (id == R.id.action_switch_project) {
            Session.setProjectId(this, null);
            startActivity(new Intent(this, ProjectsActivity.class));
            finish();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
