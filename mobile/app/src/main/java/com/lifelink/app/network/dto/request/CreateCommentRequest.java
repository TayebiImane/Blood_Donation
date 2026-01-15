package com.lifelink.app.network.dto.request;

public class CreateCommentRequest {
    private String content;
    private int userId;
    private int announcementId;

    public CreateCommentRequest(String content, int userId, int announcementId) {
        this.content = content;
        this.userId = userId;
        this.announcementId = announcementId;
    }

    // Getters and setters
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getAnnouncementId() {
        return announcementId;
    }

    public void setAnnouncementId(int announcementId) {
        this.announcementId = announcementId;
    }
}
