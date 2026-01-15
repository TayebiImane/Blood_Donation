package com.lifelink.app.models;

public class FcmToken {
    private String token;

    public FcmToken(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
