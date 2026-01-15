package com.lifelink.app.network.services;

import com.lifelink.app.models.Donation;
import com.lifelink.app.models.Donor;
import com.lifelink.app.models.HospitalStats;
import com.lifelink.app.network.dto.request.CreateDonationRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface DonationApiService {

    @POST("donations")
    Call<Donation> createDonation(@Body CreateDonationRequest donationRequest);

    @DELETE("donations/{donationId}")
    Call<Void> deleteDonation(@Path("donationId") int donationId);

    @PUT("donations/{donationId}/confirm")
    Call<Donation> confirmDonation(@Path("donationId") int donationId);

    @GET("donations/user/{id}")
    Call<List<Donation>> getDonationsByUser(@Path("id") int userId);

    @GET("donations/hospital/{hospitalId}")
    Call<List<Donor>> getDonorsByHospital(@Path("hospitalId") int hospitalId);

    @GET("donations/stats/hospital/annonce/{annonceId}")
    Call<HospitalStats> getHospitalStatsByAnnonce(
            @Header("Authorization") String token,
            @Path("annonceId") int annonceId
    );

    @GET("donations/stats/user/{userId}")
    Call<Long> getUserConfirmedCount(@Header("Authorization") String token, @Path("userId") int userId);


}
