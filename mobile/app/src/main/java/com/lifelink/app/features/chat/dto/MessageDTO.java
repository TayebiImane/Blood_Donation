package com.lifelink.app.features.chat.dto;

import java.io.Serializable;

public class MessageDTO implements Serializable {
    public Long id;
    public Long conversationId;
    public String senderRole;
    public String text;
    public String createdAt;
    // Add other fields if needed
}

