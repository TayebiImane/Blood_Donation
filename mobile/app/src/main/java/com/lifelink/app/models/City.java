package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class City implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("ville")
    private String ville;

    // Getters
    public int getId() {
        return id;
    }

    public String getVille() {
        return ville;
    }
}
