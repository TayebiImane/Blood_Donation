package com.lifelink.app.features.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.lifelink.app.R;
import com.lifelink.app.features.chat.dto.ConversationDTO;
import com.lifelink.app.models.User;
import com.lifelink.app.features.chat.repository.UserRepository;
import android.os.Handler;
import android.os.Looper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder> {
    private List<ConversationDTO> conversations;
    private final OnConversationClickListener listener;
    private final UserRepository userRepository;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final int currentUserId;
    private final String currentUserRole;
    private final Map<Integer, String> userNameCache = new HashMap<>();

    public interface OnConversationClickListener {
        void onConversationClick(ConversationDTO conversation, String receiverName);
    }

    public ConversationAdapter(List<ConversationDTO> conversations, OnConversationClickListener listener, UserRepository userRepository, int currentUserId, String currentUserRole) {
        this.conversations = conversations;
        this.listener = listener;
        this.userRepository = userRepository;
        this.currentUserId = currentUserId;
        this.currentUserRole = currentUserRole;
    }

    public void setConversations(List<ConversationDTO> conversations) {
        this.conversations = conversations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversation, parent, false);
        return new ConversationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        ConversationDTO conversation = conversations.get(position);
        final Integer senderId = conversation.senderId != null ? conversation.senderId.intValue() : null;
        final Integer receiverId = conversation.receiverId != null ? conversation.receiverId.intValue() : null;
        final int otherUserId;
        if (senderId != null && senderId == currentUserId && receiverId != null && receiverId > 0) {
            otherUserId = receiverId;
        } else if (receiverId != null && receiverId == currentUserId && senderId != null && senderId > 0) {
            otherUserId = senderId;
        } else if (senderId != null && senderId != currentUserId) {
            otherUserId = senderId;
        } else if (receiverId != null && receiverId != currentUserId) {
            otherUserId = receiverId;
        } else {
            otherUserId = -1;
        }
        final String cachedName = userNameCache.get(otherUserId);
        String placeholder;
        if ("user".equalsIgnoreCase(currentUserRole)) {
            placeholder = "Hospital " + (otherUserId > 0 ? otherUserId : "");
        } else if ("hospital".equalsIgnoreCase(currentUserRole)) {
            placeholder = "User " + (otherUserId > 0 ? otherUserId : "");
        } else {
            placeholder = "User";
        }
        if (cachedName != null) {
            holder.tvTitle.setText(cachedName);
        } else {
            holder.tvTitle.setText(placeholder);
            if (otherUserId > 0) {
                userRepository.getUserById(otherUserId, new retrofit2.Callback<User>() {
                    @Override
                    public void onResponse(retrofit2.Call<User> call, retrofit2.Response<User> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            final String displayName;
                            User user = response.body();
                            if (user.getUsername() != null && !user.getUsername().isEmpty()) {
                                displayName = user.getUsername();
                            } else if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                                displayName = user.getEmail();
                            } else if (user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()) {
                                displayName = user.getPhoneNumber();
                            } else {
                                displayName = placeholder;
                            }
                            userNameCache.put(otherUserId, displayName);
                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    holder.tvTitle.setText(displayName);
                                }
                            });
                        }
                    }
                    @Override
                    public void onFailure(retrofit2.Call<User> call, Throwable t) {
                        // Do nothing, fallback already set
                    }
                });
            }
        }
        holder.tvLastMessage.setText("Tap to open chat");
        holder.tvTime.setText("");
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = userNameCache.getOrDefault(otherUserId, placeholder);
                listener.onConversationClick(conversation, name);
            }
        });
    }

    @Override
    public int getItemCount() {
        return conversations != null ? conversations.size() : 0;
    }

    static class ConversationViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvLastMessage, tvTime;
        ImageView avatar;
        ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_conversation_title);
            tvLastMessage = itemView.findViewById(R.id.tv_conversation_last_message);
            tvTime = itemView.findViewById(R.id.tv_conversation_time);
            avatar = itemView.findViewById(R.id.conversation_avatar);
        }
    }
}
