package com.lifelink.app.network.dto.request;

import com.google.gson.annotations.SerializedName;
import com.lifelink.app.models.Role;

public class CreateUserRequest {

    @SerializedName("address")
    private String address;

    @SerializedName("bloodType")
    private String bloodType;

    @SerializedName("email")
    private String email;

    @SerializedName("hospitalId")
    private String hospitalId;

    @SerializedName("password")
    private String password;

    @SerializedName("phoneNumber")
    private String phoneNumber;

    @SerializedName("sex")
    private String sex;

    @SerializedName("username")
    private String username;

    @SerializedName("villeId")
    private String villeId;

    @SerializedName("role")
    private Role role;

    public CreateUserRequest(String address, String bloodType, String email, String hospitalId, String password, String phoneNumber, String sex, String username, String villeId, Role role) {
        this.address = address;
        this.bloodType = bloodType;
        this.email = email;
        this.hospitalId = hospitalId;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.sex = sex;
        this.username = username;
        this.villeId = villeId;
        this.role = role;
    }
}
