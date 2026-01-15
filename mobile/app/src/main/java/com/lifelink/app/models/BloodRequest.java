package com.lifelink.app.models;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.Date;

public class BloodRequest implements Serializable {

    @SerializedName("id")
    private int id;

    @SerializedName("bloodType")
    private String bloodType;

    @SerializedName("description")
    private String description;

    @SerializedName("urgentLevel")
    private UrgentLevel urgentLevel;

    @SerializedName("requestDate")
    private Date requestDate;

    @SerializedName("deadline")
    private Date deadline;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("location")
    private City location;

    @SerializedName("hospital")
    private HospitalInfo hospital;

    @SerializedName("user")
    private UserInfo user;

    // Nested class for HospitalInfo in a Request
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

    // Nested class for UserInfo in a Request
    public static class UserInfo implements Serializable {
        @SerializedName("id")
        private int id;

        @SerializedName("phoneNumber")
        private String phoneNumber;

        @SerializedName("email")
        private String email;

        @SerializedName("address")
        private String address;

        public int getId() {
            return id;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public String getEmail() {
            return email;
        }

        public String getAddress() {
            return address;
        }
    }


    // Getters
    public int getId() {
        return id;
    }

    public String getBloodType() {
        return bloodType;
    }

    public String getDescription() {
        return description;
    }

    public UrgentLevel getUrgentLevel() {
        return urgentLevel;
    }

    public Date getRequestDate() {
        return requestDate;
    }

    public Date getDeadline() {
        return deadline;
    }

    public int getQuantity() {
        return quantity;
    }

    public City getLocation() {
        return location;
    }

    public HospitalInfo getHospital() {
        return hospital;
    }

    public UserInfo getUser() {
        return user;
    }
}
