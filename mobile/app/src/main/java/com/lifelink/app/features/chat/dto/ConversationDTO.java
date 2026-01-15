package com.lifelink.app.features.chat.dto;

import java.io.Serializable;

public class ConversationDTO implements Serializable {
    public Long id;
    public Long senderId;
    public Long receiverId;
    public String createdAt;
    // Add other fields if needed
}

