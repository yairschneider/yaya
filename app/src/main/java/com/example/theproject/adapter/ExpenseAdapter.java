package com.example.theproject.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.Utils;
import com.example.theproject.model.Expense;

import java.util.List;

// [AI] נכתב בעזרת Claude
/** מציג את רשימת ההוצאות. לחיצה = אישור, לחיצה ארוכה = מחיקה. */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);

        void onExpenseLongClick(Expense expense);
    }

    private final List<Expense> expenses;
    private final OnExpenseClickListener listener;

    public ExpenseAdapter(List<Expense> expenses, OnExpenseClickListener listener) {
        this.expenses = expenses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.textDescription.setText(expense.getDescription());
        holder.textAmount.setText(Utils.money(expense.getAmount()));
        holder.textDetails.setText(expense.getCategory() + " · " + expense.getCreatedByName()
                + " · " + Utils.date(expense.getCreatedAt()));

        if (expense.isApproved()) {
            holder.textStatus.setText("✔ אושר");
            holder.textStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.green));
        } else {
            holder.textStatus.setText("⏳ ממתין לאישור");
            holder.textStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.yellow));
        }

        holder.itemView.setOnClickListener(v -> listener.onExpenseClick(expense));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onExpenseLongClick(expense);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textDescription, textAmount, textDetails, textStatus;

        ViewHolder(View itemView) {
            super(itemView);
            textDescription = itemView.findViewById(R.id.textDescription);
            textAmount = itemView.findViewById(R.id.textAmount);
            textDetails = itemView.findViewById(R.id.textDetails);
            textStatus = itemView.findViewById(R.id.textStatus);
        }
    }
}
