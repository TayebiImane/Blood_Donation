package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class User implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("username")
    private String username;

    @SerializedName("address")
    private String address;

    @SerializedName("role")
    private Role role;

    @SerializedName("bloodType")
    private String bloodType;

    @SerializedName("score")
    private Double score; // Using Double for potential null value

    @SerializedName("email")
    private String email;

    @SerializedName("phoneNumber")
    private String phoneNumber;

    @SerializedName("sex")
    private Sex sex;

    @SerializedName("hospitalId")
    private Integer hospitalId; // Using Integer for potential null value

    @SerializedName("villeId")
    private int villeId;

    @SerializedName("location")
    private City location;

    @SerializedName("hospital")
    private HospitalInfo hospital;


    // Nested class for the hospital info inside User
    public static class HospitalInfo implements Serializable {
        @SerializedName("id")
        private int id;

        @SerializedName("hospital_nom")
        private String hospitalNom;

        @SerializedName("hospital_num")
        private String hospitalNum;

        public int getId() {
            return id;
        }

        public String getHospitalNom() {
            return hospitalNom;
        }

        public String getHospitalNum() {
            return hospitalNum;
        }
    }


    // Getters
    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getAddress() {
        return address;
    }

    public Role getRole() {
        return role;
    }

    public String getBloodType() {
        return bloodType;
    }

    public Double getScore() {
        return score;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Sex getSex() {
        return sex;
    }

    public Integer getHospitalId() {
        return hospitalId;
    }

    public int getVilleId() {
        return villeId;
    }

    public City getLocation() {
        return location;
    }



    public HospitalInfo getHospital() {
        return hospital;
    }
}