package com.example.theproject.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.Utils;
import com.example.theproject.adapter.ExpenseAdapter;
import com.example.theproject.model.Expense;
import com.example.theproject.model.Project;
import com.example.theproject.model.ProjectCalc;
import com.example.theproject.view.BudgetChartView;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;

// [AI] נכתב בעזרת Claude
/**
 * מעקב תקציב: סיכום, גרף לפי קטגוריה ורשימת הוצאות.
 * הקבלן מוסיף הוצאה, ומהנדס או לקוח מאשרים אותה - רק אז היא נספרת בתקציב.
 */
public class BudgetActivity extends BaseActivity implements ExpenseAdapter.OnExpenseClickListener {
    private final ArrayList<Expense> expenses = new ArrayList<>();
    private ExpenseAdapter adapter;
    private Project project;
    private TextView textPlanned, textSpent, textPending, textOverrun, textEmpty;
    private BudgetChartView chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);
        setTitle("תקציב ועלויות");
        showBackButton();

        textPlanned = findViewById(R.id.textPlanned);
        textSpent = findViewById(R.id.textSpent);
        textPending = findViewById(R.id.textPending);
        textOverrun = findViewById(R.id.textOverrun);
        textEmpty = findViewById(R.id.textEmpty);
        chart = findViewById(R.id.chart);

        RecyclerView recycler = findViewById(R.id.recyclerExpenses);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter(expenses, this);
        recycler.setAdapter(adapter);

        View buttonAdd = findViewById(R.id.buttonAddExpense);
        buttonAdd.setOnClickListener(v -> showAddExpenseDialog());
        if (!user.canAddExpense()) {
            buttonAdd.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        project().addSnapshotListener(this, (doc, error) -> {
            if (doc == null || !doc.exists()) {
                return;
            }
            project = doc.toObject(Project.class);
            showSummary();
        });

        // ההוצאות, מהחדשה לישנה
        project().collection("expenses")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener(this, (value, error) -> {
                    if (value == null) {
                        return;
                    }
                    expenses.clear();
                    expenses.addAll(value.toObjects(Expense.class));
                    adapter.notifyDataSetChanged();
                    chart.setValues(ProjectCalc.totalsByCategory(expenses));
                    showSummary();
                    if (expenses.isEmpty()) {
                        textEmpty.setVisibility(View.VISIBLE);
                    } else {
                        textEmpty.setVisibility(View.GONE);
                    }
                });
    }

    private void showSummary() {
        if (project == null) {
            return;
        }
        double budget = project.getBudget();
        double spent = ProjectCalc.approvedTotal(expenses);
        textPlanned.setText("תקציב מתוכנן: " + Utils.money(budget));
        textSpent.setText("הוצא (מאושר): " + Utils.money(spent));
        textPending.setText("ממתין לאישור: " + Utils.money(ProjectCalc.pendingTotal(expenses)));

        if (spent > budget) {
            textOverrun.setText("⚠ חריגה מהתקציב: " + Utils.money(spent - budget));
            textOverrun.setVisibility(View.VISIBLE);
        } else {
            textOverrun.setVisibility(View.GONE);
        }
    }

    private void showAddExpenseDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_add_expense, null);
        EditText editDescription = form.findViewById(R.id.editDescription);
        EditText editAmount = form.findViewById(R.id.editAmount);
        Spinner spinnerCategory = form.findViewById(R.id.spinnerCategory);
        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Expense.CATEGORIES));

        new AlertDialog.Builder(this)
                .setTitle("הוצאה חדשה")
                .setView(form)
                .setPositiveButton("שמירה", (dialog, which) -> {
                    String description = editDescription.getText().toString().trim();
                    String amountText = editAmount.getText().toString().trim();
                    if (description.isEmpty() || amountText.isEmpty()) {
                        toast("חובה למלא תיאור וסכום");
                        return;
                    }
                    double amount = Double.parseDouble(amountText);
                    String category = spinnerCategory.getSelectedItem().toString();

                    Expense expense = new Expense(description, amount, category, user.getId(), user.getName());
                    project().collection("expenses").add(expense);
                    sendMessage("הוצאה חדשה ממתינה לאישור: " + description + " (" + Utils.money(amount) + ")");
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    /** לחיצה על הוצאה שעוד לא אושרה = אישור (רק למהנדס או ללקוח). */
    @Override
    public void onExpenseClick(Expense expense) {
        if (expense.isApproved()) {
            return;
        }
        if (!user.canApproveExpense()) {
            toast("ההוצאה ממתינה לאישור של מהנדס או לקוח");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("אישור הוצאה")
                .setMessage(expense.getDescription() + "\n" + Utils.money(expense.getAmount()))
                .setPositiveButton("אישור", (dialog, which) -> {
                    project().collection("expenses").document(expense.getId()).update("approved", true);
                    sendMessage("אושרה הוצאה: " + expense.getDescription()
                            + " (" + Utils.money(expense.getAmount()) + ")");
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    /** לחיצה ארוכה = מחיקה, רק של הוצאה שאני הוספתי ושעוד לא אושרה. */
    @Override
    public void onExpenseLongClick(Expense expense) {
        if (expense.isApproved() || !user.getId().equals(expense.getCreatedBy())) {
            toast("אפשר למחוק רק הוצאה שהוספת ושעוד לא אושרה");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("מחיקת הוצאה")
                .setMessage("למחוק את \"" + expense.getDescription() + "\"?")
                .setPositiveButton("מחיקה", (dialog, which) ->
                        project().collection("expenses").document(expense.getId()).delete())
                .setNegativeButton("ביטול", null)
                .show();
    }
}
