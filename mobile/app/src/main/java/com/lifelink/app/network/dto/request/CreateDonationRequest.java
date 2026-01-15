package com.lifelink.app.network.dto.request;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class CreateDonationRequest implements Serializable {

    @SerializedName("userId")
    private int userId;

    @SerializedName("annonceId")
    private int annonceId;

    public CreateDonationRequest(int userId, int annonceId) {
        this.userId = userId;
        this.annonceId = annonceId;
    }

    public int getUserId() {
        return userId;
    }

    public int getAnnonceId() {
        return annonceId;
    }
}
