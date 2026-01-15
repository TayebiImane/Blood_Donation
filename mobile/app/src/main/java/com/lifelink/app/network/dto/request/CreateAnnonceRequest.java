package com.lifelink.app.network.dto.request;

import com.google.gson.annotations.SerializedName;
import com.lifelink.app.models.UrgentLevel;

public class CreateAnnonceRequest {

    @SerializedName("bloodType")
    private String bloodType;

    @SerializedName("quantity")
    private String quantity;

    @SerializedName("urgentLevel")
    private UrgentLevel urgentLevel;

    @SerializedName("description")
    private String description;

    @SerializedName("deadline")
    private String deadline; // Using String for date format consistency

    @SerializedName("userId")
    private int userId;

    @SerializedName("hospitalId")
    private int hospitalId;

    @SerializedName("locationId")
    private int locationId;

    public CreateAnnonceRequest(String bloodType, String quantity, UrgentLevel urgentLevel, String description, String deadline, int userId, int hospitalId, int locationId) {
        this.bloodType = bloodType;
        this.quantity = quantity;
        this.urgentLevel = urgentLevel;
        this.description = description;
        this.deadline = deadline;
        this.userId = userId;
        this.hospitalId = hospitalId;
        this.locationId = locationId;
    }
}
