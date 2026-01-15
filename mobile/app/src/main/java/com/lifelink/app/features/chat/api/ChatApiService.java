package com.lifelink.app.features.chat.api;

import com.lifelink.app.features.chat.dto.ConversationDTO;
import com.lifelink.app.features.chat.dto.ConversationRequestDTO;
import com.lifelink.app.features.chat.dto.MessageDTO;
import com.lifelink.app.features.chat.dto.MessageRequestDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ChatApiService {
    @POST("/conversations")
    Call<ConversationDTO> createConversation(@Body ConversationRequestDTO request);

    @GET("/conversations/user/{userId}")
    Call<List<ConversationDTO>> getConversationsForUser(@Path("userId") Long userId);

    @GET("/messages/conversation/{conversationId}")
    Call<List<MessageDTO>> getMessagesForConversation(@Path("conversationId") Long conversationId);

    @POST("/messages")
    Call<MessageDTO> sendMessage(@Body MessageRequestDTO request);
}

