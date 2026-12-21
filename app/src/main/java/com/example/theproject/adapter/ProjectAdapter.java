package com.example.theproject.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.model.Project;

import java.util.List;

// [AI] נכתב בעזרת Claude
/** מציג את רשימת הפרויקטים. */
public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ViewHolder> {

    /** מה קורה כשלוחצים על פרויקט - המסך מחליט. */
    public interface OnProjectClickListener {
        void onProjectClick(Project project);
    }

    private final List<Project> projects;
    private final OnProjectClickListener listener;

    public ProjectAdapter(List<Project> projects, OnProjectClickListener listener) {
        this.projects = projects;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_project, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Project project = projects.get(position);
        holder.textName.setText(project.getName());
        holder.textAddress.setText(project.getAddress());
        holder.textCode.setText("קוד הצטרפות: " + project.getJoinCode());
        holder.itemView.setOnClickListener(v -> listener.onProjectClick(project));
    }

    @Override
    public int getItemCount() {
        return projects.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textAddress, textCode;

        ViewHolder(View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
            textAddress = itemView.findViewById(R.id.textAddress);
            textCode = itemView.findViewById(R.id.textCode);
        }
    }
}
