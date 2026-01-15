package com.lifelink.app.features.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.lifelink.app.R;
import com.lifelink.app.features.chat.dto.MessageDTO;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;
    private final List<MessageDTO> messages;
    private final String currentUserRole;

    public MessageAdapter(List<MessageDTO> messages, String currentUserRole) {
        this.messages = messages;
        this.currentUserRole = currentUserRole;
    }

    @Override
    public int getItemViewType(int position) {
        MessageDTO message = messages.get(position);
        return message.senderRole.equals(currentUserRole) ? VIEW_TYPE_SENT : VIEW_TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_sent, parent, false);
            return new SentMessageViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_received, parent, false);
            return new ReceivedMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MessageDTO message = messages.get(position);
        if (holder instanceof SentMessageViewHolder) {
            ((SentMessageViewHolder) holder).bind(message);
        } else if (holder instanceof ReceivedMessageViewHolder) {
            ((ReceivedMessageViewHolder) holder).bind(message);
        }
    }

    @Override
    public int getItemCount() {
        return messages != null ? messages.size() : 0;
    }

    static class SentMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime;
        SentMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message_sent);
            tvTime = itemView.findViewById(R.id.tv_time_sent);
        }
        void bind(MessageDTO message) {
            tvMessage.setText(message.text);
            tvTime.setText(formatDate(message.createdAt));
        }
        private String formatDate(String isoDate) {
            try {
                SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                Date date = isoFormat.parse(isoDate.replace("Z", ""));
                SimpleDateFormat outFormat = new SimpleDateFormat("HH:mm, dd MMM", Locale.getDefault());
                return outFormat.format(date);
            } catch (ParseException | NullPointerException e) {
                return isoDate;
            }
        }
    }
    static class ReceivedMessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime;
        ReceivedMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message_received);
            tvTime = itemView.findViewById(R.id.tv_time_received);
        }
        void bind(MessageDTO message) {
            tvMessage.setText(message.text);
            tvTime.setText(formatDate(message.createdAt));
        }
        private String formatDate(String isoDate) {
            try {
                SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                Date date = isoFormat.parse(isoDate.replace("Z", ""));
                SimpleDateFormat outFormat = new SimpleDateFormat("HH:mm, dd MMM", Locale.getDefault());
                return outFormat.format(date);
            } catch (ParseException | NullPointerException e) {
                return isoDate;
            }
        }
    }
}
