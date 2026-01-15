package com.lifelink.app.network.dto.response;

import com.google.gson.annotations.SerializedName;
import com.lifelink.app.models.Role;

public class LoginResponse {

    @SerializedName("id")
    private int id;

    @SerializedName("role")
    private String role;




    @SerializedName("username")
    private String username;

    @SerializedName("email")
    private String email;

    @SerializedName("token")
    private String token;

    // Getters
    public int getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getToken() {
        return token;
    }
}