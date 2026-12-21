package com.example.theproject.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.model.SiteDocument;

import java.util.List;

// [AI] נכתב בעזרת Claude
/** מציג את המסמכים החשובים. לחיצה = פתיחה, לחיצה ארוכה = מחיקה. */
public class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.ViewHolder> {

    public interface OnDocumentClickListener {
        void onDocumentClick(SiteDocument document);

        void onDocumentLongClick(SiteDocument document);
    }

    private final List<SiteDocument> documents;
    private final OnDocumentClickListener listener;

    public DocumentAdapter(List<SiteDocument> documents, OnDocumentClickListener listener) {
        this.documents = documents;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_document, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SiteDocument document = documents.get(position);
        holder.textName.setText("📄 " + document.getName());
        holder.itemView.setOnClickListener(v -> listener.onDocumentClick(document));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onDocumentLongClick(document);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return documents.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName;

        ViewHolder(View itemView) {
            super(itemView);
            textName = (TextView) itemView;
        }
    }
}
