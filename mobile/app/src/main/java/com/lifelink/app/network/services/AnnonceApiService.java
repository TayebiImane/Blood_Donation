package com.lifelink.app.network.services;

import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.network.dto.request.CreateAnnonceRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface AnnonceApiService {

    @POST("annonces")
    Call<BloodRequest> createAnnonce(@Body CreateAnnonceRequest request, @Header("Authorization") String token);

    @GET("annonces")
    Call<List<BloodRequest>> getAllAnnonces();

    @GET("annonces/{id}")
    Call<BloodRequest> getAnnonceById(@Path("id") int id);

    @GET("annonces/hospital/{hospitalId}")
    Call<List<BloodRequest>> getAnnoncesByHospital(@Path("hospitalId") int hospitalId);

    @DELETE("annonces/{id}/delete")
    Call<Void> deleteAnnonce(@Path("id") int id);
}
