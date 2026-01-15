package com.lifelink.app.models;

public class UserStats {
    private int totalDonations;
    private int livesSaved;
    private int daysUntilNextDonation;

    // getters et setters
    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }

    public int getLivesSaved() { return livesSaved; }
    public void setLivesSaved(int livesSaved) { this.livesSaved = livesSaved; }

    public int getDaysUntilNextDonation() { return daysUntilNextDonation; }

}
