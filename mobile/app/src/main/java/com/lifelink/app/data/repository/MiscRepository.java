package com.lifelink.app.data.repository;

import androidx.annotation.NonNull;

import com.lifelink.app.models.City;
import com.lifelink.app.models.Hospital;
import com.lifelink.app.network.services.MiscApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MiscRepository {

    private final MiscApiService miscApiService;

    public MiscRepository(MiscApiService miscApiService) {
        this.miscApiService = miscApiService;
    }

    public interface MiscCallback<T> {
        void onSuccess(T result);
        void onFailure(String errorMessage);
    }

    public void getLocations(MiscCallback<List<City>> callback) {
        miscApiService.getLocations().enqueue(new Callback<List<City>>() {
            @Override
            public void onResponse(@NonNull Call<List<City>> call, @NonNull Response<List<City>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Failed to fetch locations: " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<City>> call, @NonNull Throwable t) {
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void getHospitals(MiscCallback<List<Hospital>> callback) {
        miscApiService.getHospitals().enqueue(new Callback<List<Hospital>>() {
            @Override
            public void onResponse(@NonNull Call<List<Hospital>> call, @NonNull Response<List<Hospital>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Failed to fetch hospitals: " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Hospital>> call, @NonNull Throwable t) {
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
}
