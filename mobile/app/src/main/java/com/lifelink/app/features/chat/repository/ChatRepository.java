package com.lifelink.app.features.chat.repository;

import com.lifelink.app.features.chat.api.ChatApiService;
import com.lifelink.app.features.chat.dto.ConversationDTO;
import com.lifelink.app.features.chat.dto.ConversationRequestDTO;
import com.lifelink.app.features.chat.dto.MessageDTO;
import com.lifelink.app.features.chat.dto.MessageRequestDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatRepository {
    private final ChatApiService apiService;

    public ChatRepository(ChatApiService apiService) {
        this.apiService = apiService;
    }

    public void createConversation(ConversationRequestDTO request, Callback<ConversationDTO> callback) {
        apiService.createConversation(request).enqueue(callback);
    }

    public void getConversationsForUser(Long userId, Callback<List<ConversationDTO>> callback) {
        apiService.getConversationsForUser(userId).enqueue(callback);
    }

    public void getMessagesForConversation(Long conversationId, Callback<List<MessageDTO>> callback) {
        apiService.getMessagesForConversation(conversationId).enqueue(callback);
    }

    public void sendMessage(MessageRequestDTO request, Callback<MessageDTO> callback) {
        apiService.sendMessage(request).enqueue(callback);
    }
}

