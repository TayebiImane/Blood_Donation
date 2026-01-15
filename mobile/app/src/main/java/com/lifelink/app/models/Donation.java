package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

import java.util.Date;

public class Donation {

    @SerializedName("id")
    private int id;

    @SerializedName("userId")
    private int userId;

    @SerializedName("applicationDate")
    private Date applicationDate;

    @SerializedName("confirmed")
    private boolean confirmed;

    @SerializedName("annonce")
    private AnnonceInfo annonce;

    public static class AnnonceInfo {
        @SerializedName("id")
        private int id;

        @SerializedName("bloodType")
        private String bloodType;

        @SerializedName("hospitalId")
        private int hospitalId;

        @SerializedName("hospital")
        private HospitalInfo hospital;

        public int getId() {
            return id;
        }

        public String getBloodType() {
            return bloodType;
        }

        public int getHospitalId() {
            return hospitalId;
        }

        public HospitalInfo getHospital() {
            return hospital;
        }
    }

    public static class HospitalInfo {
        @SerializedName("id")
        private int id;

        @SerializedName("hospital_nom")
        private String hospitalNom;

        @SerializedName("hospital_numero")
        private String hospitalNumero;

        public int getId() {
            return id;
        }

        public String getHospitalNom() {
            return hospitalNom;
        }

        public String getHospitalNumero() {
            return hospitalNumero;
        }
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public Date getApplicationDate() {
        return applicationDate;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public AnnonceInfo getAnnonce() {
        return annonce;
    }
}