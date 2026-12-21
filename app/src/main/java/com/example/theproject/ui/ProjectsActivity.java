package com.example.theproject.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.Session;
import com.example.theproject.adapter.ProjectAdapter;
import com.example.theproject.model.Project;
import com.example.theproject.model.Stage;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.ArrayList;
import java.util.Random;

// [AI] נכתב בעזרת Claude
/** רשימת הפרויקטים של המשתמש. קבלן פותח פרויקט חדש, וכל השאר מצטרפים עם קוד. */
public class ProjectsActivity extends BaseActivity {
    private final ArrayList<Project> projects = new ArrayList<>();
    private ProjectAdapter adapter;
    private TextView textEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_projects);
        setTitle("הפרויקטים שלי");
        getSupportActionBar().setSubtitle(user.getName() + " · " + user.getRole());

        textEmpty = findViewById(R.id.textEmpty);
        RecyclerView recycler = findViewById(R.id.recyclerProjects);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProjectAdapter(projects, project -> openProject(project.getId()));
        recycler.setAdapter(adapter);

        findViewById(R.id.buttonNewProject).setOnClickListener(v -> showNewProjectDialog());
        findViewById(R.id.buttonJoinProject).setOnClickListener(v -> showJoinDialog());
    }

    @Override
    protected void onStart() {
        super.onStart();
        // האזנה בזמן אמת לפרויקטים שאני חבר בהם. ההאזנה נעצרת לבד כשיוצאים מהמסך.
        db.collection("projects")
                .whereArrayContains("memberIds", user.getId())
                .addSnapshotListener(this, (value, error) -> {
                    if (value == null) {
                        return;
                    }
                    projects.clear();
                    projects.addAll(value.toObjects(Project.class));
                    adapter.notifyDataSetChanged();
                    if (projects.isEmpty()) {
                        textEmpty.setVisibility(View.VISIBLE);
                    } else {
                        textEmpty.setVisibility(View.GONE);
                    }
                });
    }

    private void openProject(String id) {
        Session.setProjectId(this, id);
        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }

    private void showNewProjectDialog() {
        if (!user.canCreateProject()) {
            new AlertDialog.Builder(this)
                    .setTitle("פרויקט חדש")
                    .setMessage("רק קבלן פותח פרויקט חדש.\nבקשו מהקבלן את קוד הפרויקט ולחצו על \"הצטרפות לפרויקט\".")
                    .setPositiveButton("הבנתי", null)
                    .show();
            return;
        }

        View form = getLayoutInflater().inflate(R.layout.dialog_new_project, null);
        EditText editName = form.findViewById(R.id.editProjectName);
        EditText editAddress = form.findViewById(R.id.editAddress);
        EditText editBudget = form.findViewById(R.id.editBudget);

        new AlertDialog.Builder(this)
                .setTitle("פרויקט חדש")
                .setView(form)
                .setPositiveButton("יצירה", (dialog, which) -> {
                    String name = editName.getText().toString().trim();
                    String address = editAddress.getText().toString().trim();
                    String budgetText = editBudget.getText().toString().trim();
                    if (name.isEmpty() || budgetText.isEmpty()) {
                        toast("חובה למלא שם ותקציב");
                        return;
                    }
                    createProject(name, address, Double.parseDouble(budgetText));
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void createProject(String name, String address, double budget) {
        // קוד הצטרפות אקראי בן 6 ספרות (100000 עד 999999)
        String joinCode = String.valueOf(100000 + new Random().nextInt(900000));
        Project project = new Project(name, address, budget, user.getId(), joinCode);

        db.collection("projects").add(project)
                .addOnSuccessListener(ref -> {
                    // כל פרויקט חדש מתחיל עם שלבי הבנייה הרגילים
                    String[] stageNames = {"יסודות", "שלד", "חשמל ואינסטלציה", "טיח וריצוף", "גמר"};
                    for (int i = 0; i < stageNames.length; i++) {
                        ref.collection("stages").add(new Stage(stageNames[i], System.currentTimeMillis() + i));
                    }
                    toast("הפרויקט נוצר! קוד ההצטרפות לצוות: " + joinCode);
                    openProject(ref.getId());
                })
                .addOnFailureListener(e -> toast("יצירת הפרויקט נכשלה"));
    }

    private void showJoinDialog() {
        EditText input = new EditText(this);
        input.setHint("קוד בן 6 ספרות");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);

        new AlertDialog.Builder(this)
                .setTitle("הצטרפות לפרויקט")
                .setView(input)
                .setPositiveButton("הצטרפות", (dialog, which) -> joinProject(input.getText().toString().trim()))
                .setNegativeButton("ביטול", null)
                .show();
    }

    /** מחפשים פרויקט עם הקוד, ומוסיפים את עצמנו לרשימת חברי הצוות שלו. */
    private void joinProject(String code) {
        if (code.length() != 6) {
            toast("הקוד הוא 6 ספרות");
            return;
        }
        db.collection("projects").whereEqualTo("joinCode", code).get()
                .addOnSuccessListener(result -> {
                    if (result.isEmpty()) {
                        toast("לא נמצא פרויקט עם הקוד הזה");
                        return;
                    }
                    DocumentSnapshot doc = result.getDocuments().get(0);
                    // arrayUnion מוסיף את המזהה שלי לרשימה (אם הוא עוד לא שם)
                    doc.getReference().update("memberIds", FieldValue.arrayUnion(user.getId()))
                            .addOnSuccessListener(unused -> {
                                projectId = doc.getId();
                                sendMessage(user.getName() + " (" + user.getRole() + ") הצטרף/ה לפרויקט");
                                openProject(projectId);
                            })
                            .addOnFailureListener(e -> toast("ההצטרפות נכשלה"));
                })
                .addOnFailureListener(e -> toast("אין חיבור לשרת"));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_projects, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
