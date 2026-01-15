package com.lifelink.app.models;

import java.io.Serializable;

public class Location implements Serializable {

    private long id;
    private String ville;

    public long getId() {
        return id;
    }

    public String getVille() {
        return ville;
    }

    // 🔹 Ajouter cette méthode pour que AutoCompleteTextView affiche la ville
    @Override
    public String toString() {
        return ville;
    }
}
