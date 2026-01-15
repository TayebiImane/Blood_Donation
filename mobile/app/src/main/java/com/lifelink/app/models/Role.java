package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

public enum Role {
    @SerializedName("user")
    USER,

    @SerializedName("hospital")
    HOSPITAL,

    @SerializedName("admin")
    ADMIN

}
