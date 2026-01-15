package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

import java.util.Date;

public class Donor {

    @SerializedName("id")
    private int id;

    @SerializedName("confirmed")
    private boolean confirmed;

    @SerializedName("applicationDate")
    private Date applicationDate;

    @SerializedName("user")
    private UserInfo user;

    @SerializedName("annonce")
    private AnnonceInfo annonce;


    public static class UserInfo {
        @SerializedName("id")
        private int id;

        @SerializedName("username")
        private String username;

        @SerializedName("bloodType")
        private String bloodType;

        @SerializedName("phoneNumber")
        private String phoneNumber;

        @SerializedName("email")
        private String email;

        @SerializedName("sex")
        private Sex sex;

        public int getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getBloodType() {
            return bloodType;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public String getEmail() {
            return email;
        }

        public Sex getSex() {
            return sex;
        }
    }

    public static class AnnonceInfo {
        @SerializedName("id")
        private int id;

        @SerializedName("quantity")
        private int quantity;

        public int getId() {
            return id;
        }

        public int getQuantity() {
            return quantity;
        }
    }


    // Getters
    public int getId() {
        return id;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Date getApplicationDate() {
        return applicationDate;
    }

    public UserInfo getUser() {
        return user;
    }

    public AnnonceInfo getAnnonce() {
        return annonce;
    }
}
