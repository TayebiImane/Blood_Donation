package com.lifelink.app.network.dto.response;

public class RegisterResponse {
    private String token;
    private int id; // Added id field
    private String role;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public int getId() { // Getter for id
        return id;
    }

    public void setId(int id) { // Setter for id
        this.id = id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
