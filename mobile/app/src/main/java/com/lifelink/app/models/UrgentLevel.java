package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

public enum UrgentLevel {
    @SerializedName("LOW")
    LOW,

    @SerializedName("MEDIUM")
    MEDIUM,

    @SerializedName("CRITICAL")
    CRITICAL
}