package com.example.theproject.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.Utils;
import com.example.theproject.adapter.StageAdapter;
import com.example.theproject.background.ReminderReceiver;
import com.example.theproject.model.ProjectCalc;
import com.example.theproject.model.Stage;

import java.util.ArrayList;
import java.util.Calendar;

// [AI] נכתב בעזרת Claude
/**
 * שלבי הבנייה (RecyclerView). עדכון סטטוס נשמר ב-Firestore,
 * וההאזנה בזמן אמת מעדכנת את הרשימה אצל כל הצוות מיד.
 */
public class StagesActivity extends BaseActivity {
    private final ArrayList<Stage> stages = new ArrayList<>();
    private StageAdapter adapter;
    private TextView textSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stages);
        setTitle("שלבי בנייה");
        showBackButton();

        textSummary = findViewById(R.id.textSummary);
        RecyclerView recycler = findViewById(R.id.recyclerStages);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StageAdapter(stages, stage -> showStageOptions(stage));
        recycler.setAdapter(adapter);

        View buttonAddStage = findViewById(R.id.buttonAddStage);
        buttonAddStage.setOnClickListener(v -> showAddStageDialog());
        if (!user.canEditStages()) {
            buttonAddStage.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        project().collection("stages")
                .orderBy("createdAt")
                .addSnapshotListener(this, (value, error) -> {
                    if (value == null) {
                        return;
                    }
                    stages.clear();
                    stages.addAll(value.toObjects(Stage.class));
                    adapter.notifyDataSetChanged();
                    textSummary.setText("התקדמות הפרויקט: " + ProjectCalc.progressPercent(stages) + "%");
                });
    }

    /** לחיצה על שלב פותחת רשימת פעולות. */
    private void showStageOptions(Stage stage) {
        if (!user.canEditStages()) {
            // ללקוח יש רק אפשרות של תזכורת
            String[] options = {"⏰ תזכורת"};
            new AlertDialog.Builder(this)
                    .setTitle(stage.getName())
                    .setItems(options, (dialog, which) -> pickReminder(stage))
                    .show();
            return;
        }

        String[] options = {Stage.NOT_STARTED, Stage.IN_PROGRESS, Stage.DONE, "⏰ תזכורת", "🗑 מחיקת השלב"};
        new AlertDialog.Builder(this)
                .setTitle(stage.getName())
                .setItems(options, (dialog, which) -> {
                    if (which <= 2) {
                        changeStatus(stage, options[which]);
                    } else if (which == 3) {
                        pickReminder(stage);
                    } else {
                        confirmDelete(stage);
                    }
                })
                .show();
    }

    private void changeStatus(Stage stage, String newStatus) {
        if (newStatus.equals(stage.getStatus())) {
            return;
        }
        project().collection("stages").document(stage.getId()).update("status", newStatus);
        sendMessage("עדכון: השלב \"" + stage.getName() + "\" - " + newStatus);
    }

    /** בוחרים תאריך ואז שעה, ו-AlarmManager יקפיץ התראה בזמן הזה. */
    private void pickReminder(Stage stage) {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (datePicker, year, month, day) -> {
            calendar.set(year, month, day);
            new TimePickerDialog(this, (timePicker, hour, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);
                long time = calendar.getTimeInMillis();
                if (time <= System.currentTimeMillis()) {
                    toast("יש לבחור זמן עתידי");
                    return;
                }
                ReminderReceiver.schedule(this, stage.getId(), stage.getName(), time);
                toast("נקבעה תזכורת ל-" + Utils.dateTime(time));
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void confirmDelete(Stage stage) {
        new AlertDialog.Builder(this)
                .setTitle("מחיקת שלב")
                .setMessage("למחוק את השלב \"" + stage.getName() + "\"?")
                .setPositiveButton("מחיקה", (dialog, which) ->
                        project().collection("stages").document(stage.getId()).delete())
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void showAddStageDialog() {
        EditText input = new EditText(this);
        input.setHint("שם השלב (למשל: פיתוח שטח)");

        new AlertDialog.Builder(this)
                .setTitle("שלב חדש")
                .setView(input)
                .setPositiveButton("הוספה", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        toast("נא להזין שם לשלב");
                        return;
                    }
                    project().collection("stages").add(new Stage(name, System.currentTimeMillis()));
                })
                .setNegativeButton("ביטול", null)
                .show();
    }
}
