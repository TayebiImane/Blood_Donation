package com.lifelink.app.network;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {

    @SerializedName("emailOrUsername")
    private String emailOrUsername;

    @SerializedName("password")
    private String password;

    public LoginRequest(String emailOrUsername, String password) {
        this.emailOrUsername = emailOrUsername;
        this.password = password;
    }

    // Getters
    public String getEmailOrUsername() {
        return emailOrUsername;
    }

    public String getPassword() {
        return password;
    }
}
