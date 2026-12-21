package com.example.theproject.background;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.theproject.Utils;
import com.example.theproject.model.Expense;
import com.example.theproject.model.Project;
import com.example.theproject.model.ProjectCalc;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;
import java.util.concurrent.TimeUnit;

// [AI] נכתב בעזרת Claude
/**
 * עבודת רקע (WorkManager) שרצה פעמיים ביום, גם כשהאפליקציה סגורה:
 * בודקת בכל הפרויקטים שלי אם ההוצאות עברו את התקציב, ואם כן - מציגה התראה.
 */
public class BudgetCheckWorker extends Worker {

    public BudgetCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    /** תזמון הבדיקה כל 12 שעות. KEEP = אם כבר תוזמנה, לא מתזמנים שוב. */
    public static void schedule(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(BudgetCheckWorker.class, 12, TimeUnit.HOURS)
                .build();
        WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork("budget_check", ExistingPeriodicWorkPolicy.KEEP, request);
    }

    @NonNull
    @Override
    public Result doWork() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return Result.success(); // אף אחד לא מחובר
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        try {
            // ה-Worker רץ ברקע, ולכן מותר לחכות כאן לתשובה מהשרת (Tasks.await)
            QuerySnapshot projects = Tasks.await(db.collection("projects").whereArrayContains("memberIds", uid).get());
            for (DocumentSnapshot doc : projects.getDocuments()) {
                Project project = doc.toObject(Project.class);
                List<Expense> expenses = Tasks.await(doc.getReference().collection("expenses").get())
                        .toObjects(Expense.class);
                double spent = ProjectCalc.approvedTotal(expenses);
                if (spent > project.getBudget()) {
                    NotificationHelper.show(getApplicationContext(), doc.getId().hashCode(),
                            "⚠ חריגה מהתקציב: " + project.getName(),
                            "הוצאו " + Utils.money(spent) + " מתוך " + Utils.money(project.getBudget()));
                }
            }
            return Result.success();
        } catch (Exception e) {
            return Result.retry(); // למשל אין אינטרנט - ננסה שוב מאוחר יותר
        }
    }
}
