package com.lifelink.app.network.services;

import com.lifelink.app.models.City;
import com.lifelink.app.models.Hospital;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface MiscApiService {

    @GET("location")
    Call<List<City>> getLocations();

    @GET("hospital")
    Call<List<Hospital>> getHospitals();
}
