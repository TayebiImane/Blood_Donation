package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

public class HospitalStats {

    @SerializedName("active_requests")
    private int activeRequests;

    @SerializedName("incoming_donors")
    private int incomingDonors;

    @SerializedName("fulfilled_percentage")
    private float fulfilledPercentage;

    @SerializedName("unfulfilled_percentage")
    private float unfulfilledPercentage;

    // Getters
    public int getActiveRequests() {
        return activeRequests;
    }

    public int getIncomingDonors() {
        return incomingDonors;
    }

    public float getFulfilledPercentage() {
        return fulfilledPercentage;
    }

    public float getUnfulfilledPercentage() {
        return unfulfilledPercentage;
    }
}
