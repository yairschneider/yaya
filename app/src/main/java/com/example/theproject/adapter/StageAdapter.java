package com.example.theproject.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.model.Stage;

import java.util.List;

// [AI] נכתב בעזרת Claude
/** מציג את שלבי הבנייה, כל שלב עם הסטטוס שלו בצבע. */
public class StageAdapter extends RecyclerView.Adapter<StageAdapter.ViewHolder> {

    public interface OnStageClickListener {
        void onStageClick(Stage stage);
    }

    private final List<Stage> stages;
    private final OnStageClickListener listener;

    public StageAdapter(List<Stage> stages, OnStageClickListener listener) {
        this.stages = stages;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stage, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Stage stage = stages.get(position);
        holder.textName.setText(stage.getName());
        holder.textStatus.setText(stage.getStatus());

        // צבע לפי הסטטוס: ירוק = הושלם, צהוב = בביצוע, אפור = לא התחיל
        int color;
        if (Stage.DONE.equals(stage.getStatus())) {
            color = R.color.green;
        } else if (Stage.IN_PROGRESS.equals(stage.getStatus())) {
            color = R.color.yellow;
        } else {
            color = R.color.gray;
        }
        holder.textStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), color));

        holder.itemView.setOnClickListener(v -> listener.onStageClick(stage));
    }

    @Override
    public int getItemCount() {
        return stages.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textStatus;

        ViewHolder(View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textStatus = itemView.findViewById(R.id.textStatus);
        }
    }
}
