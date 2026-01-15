package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

public class Hospital {

    @SerializedName("id")
    private Long id;

    @SerializedName("hospital_nom")
    private String hospitalNom;

    @SerializedName("hospital_num")
    private String hospitalNumero;

    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("longitude")
    private Double longitude;

    // Getters
    public Long getId() {
        return id;
    }

    public String getHospitalNom() {
        return hospitalNom;
    }

    public String getHospitalNumero() {
        return hospitalNumero;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}
