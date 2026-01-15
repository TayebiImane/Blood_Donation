package com.lifelink.app.network.dto.request;

public class RegisterRequest {
    private String username;
    private String address;
    private String password;
    private double score; // Assuming score is a double
    private String role;
    private String sex;
    private String email;
    private String bloodType;
    private Integer villeId; // Assuming villeId is an int
    private long phoneNumber; // Assuming phoneNumber is a long
    private int hospitalId; // Assuming hospitalId is an int, can be 0 or -1 if not hospital

    public RegisterRequest(String username, String address, String password, double score, String role, String sex, String email, String bloodType, int villeId, long phoneNumber, int hospitalId) {
        this.username = username;
        this.address = address;
        this.password = password;
        this.score = score;
        this.role = role;
        this.sex = sex;
        this.email = email;
        this.bloodType = bloodType;
        this.villeId = villeId;
        this.phoneNumber = phoneNumber;
        this.hospitalId = hospitalId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public int getVilleId() {
        return villeId;
    }

    public void setVilleId(int villeId) {
        this.villeId = villeId;
    }

    public long getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(long phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public int getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(int hospitalId) {
        this.hospitalId = hospitalId;
    }
}
