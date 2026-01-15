package com.lifelink.app.network.services;

import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.models.Donation;
import com.lifelink.app.models.Hospital;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;


public interface HospitalApiService {


        @GET("hospital")
        Call<List<Hospital>> getAllHospitals();


    // Récupérer toutes les BloodRequests d'un hôpital
    @GET("blood-requests/hospital/{hospitalId}")
    Call<List<BloodRequest>> getBloodRequestsByHospital(
            @Header("Authorization") String token,
            @Path("hospitalId") int hospitalId
    );

    // Récupérer toutes les donations d'un hôpital
    @GET("donations/hospital/{hospitalId}")
    Call<List<Donation>> getDonationsByHospital(
            @Header("Authorization") String token,
            @Path("hospitalId") int hospitalId
    );
}
