package com.example.theproject.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.model.User;

import java.util.List;

// [AI] נכתב בעזרת Claude
/** מציג את חברי הצוות. לחיצה על איש קשר מחייגת אליו. */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {

    public interface OnContactClickListener {
        void onContactClick(User user);
    }

    private final List<User> contacts;
    private final OnContactClickListener listener;

    public ContactAdapter(List<User> contacts, OnContactClickListener listener) {
        this.contacts = contacts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = contacts.get(position);
        holder.textName.setText(user.getName() + " (" + user.getRole() + ")");
        holder.itemView.setOnClickListener(v -> listener.onContactClick(user));
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName;

        ViewHolder(View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textName);
        }
    }
}
