package com.example.theproject.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.theproject.R;
import com.example.theproject.Utils;
import com.example.theproject.model.Message;

import java.util.List;

// [AI] נכתב בעזרת Claude
/** מציג את ההודעות האחרונות של הצוות. */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {

    private final List<Message> messages;

    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Message message = messages.get(position);
        holder.textAuthor.setText(message.getAuthorName() + " (" + message.getAuthorRole() + ") · "
                + Utils.dateTime(message.getTime()));
        holder.textMessage.setText(message.getText());
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textAuthor, textMessage;

        ViewHolder(View itemView) {
            super(itemView);
            textAuthor = itemView.findViewById(R.id.textAuthor);
            textMessage = itemView.findViewById(R.id.textMessage);
        }
    }
}
