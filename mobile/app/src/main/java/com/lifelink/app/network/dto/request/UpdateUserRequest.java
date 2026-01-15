package com.lifelink.app.network.dto.request;

import com.google.gson.annotations.SerializedName;

// This is based on the CreateUserRequest, assuming the update payload is similar.
// The API contract should be updated to officially include this.
public class UpdateUserRequest {

    @SerializedName("address")
    private String address;

    @SerializedName("bloodType")
    private String bloodType;

    @SerializedName("email")
    private String email;

    @SerializedName("phoneNumber")
    private String phoneNumber;

    @SerializedName("sex")
    private String sex;

    @SerializedName("username")
    private String username;

    @SerializedName("villeId")
    private int villeId;

    public UpdateUserRequest(String address, String bloodType, String email, String phoneNumber, String sex, String username, int villeId) {
        this.address = address;
        this.bloodType = bloodType;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.sex = sex;
        this.username = username;
        this.villeId = villeId;
    }
}