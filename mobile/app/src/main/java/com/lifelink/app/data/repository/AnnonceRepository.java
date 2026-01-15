package com.lifelink.app.data.repository;

import androidx.annotation.NonNull;

import com.lifelink.app.models.BloodRequest;
import com.lifelink.app.network.dto.request.CreateAnnonceRequest;
import com.lifelink.app.network.services.AnnonceApiService;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.util.Log;

public class AnnonceRepository {

    private final AnnonceApiService annonceApiService;
    private static final String TAG = "AnnonceRepository";

    public AnnonceRepository(AnnonceApiService annonceApiService) {
        this.annonceApiService = annonceApiService;
    }

    public interface AnnonceCallback<T> {
        void onSuccess(T result);
        void onFailure(String errorMessage);
    }

    private String getErrorMessage(Response<?> response) {
        if (response.errorBody() != null) {
            try {
                return response.errorBody().string();
            } catch (IOException e) {
                return "Error parsing error body: " + e.getMessage();
            }
        }
        return response.message();
    }

    public void createAnnonce(String token, CreateAnnonceRequest request, AnnonceCallback<BloodRequest> callback) {
        annonceApiService.createAnnonce(request, "Bearer " + token).enqueue(new Callback<BloodRequest>() {
            @Override
            public void onResponse(@NonNull Call<BloodRequest> call, @NonNull Response<BloodRequest> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "createAnnonce success: " + response.body());
                    callback.onSuccess(response.body());
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "createAnnonce failure: " + errorMessage);
                    callback.onFailure("Failed to create request: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<BloodRequest> call, @NonNull Throwable t) {
                Log.e(TAG, "createAnnonce network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void getAllAnnonces(AnnonceCallback<List<BloodRequest>> callback) {
        annonceApiService.getAllAnnonces().enqueue(new Callback<List<BloodRequest>>() {
            @Override
            public void onResponse(@NonNull Call<List<BloodRequest>> call, @NonNull Response<List<BloodRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "getAllAnnonces success: " + response.body().size() + " items");
                    callback.onSuccess(response.body());
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "getAllAnnonces failure: " + errorMessage);
                    callback.onFailure("Failed to get requests: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<BloodRequest>> call, @NonNull Throwable t) {
                Log.e(TAG, "getAllAnnonces network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void getAnnonceById(int id, AnnonceCallback<BloodRequest> callback) {
        annonceApiService.getAnnonceById(id).enqueue(new Callback<BloodRequest>() {
            @Override
            public void onResponse(@NonNull Call<BloodRequest> call, @NonNull Response<BloodRequest> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "getAnnonceById success: " + response.body());
                    callback.onSuccess(response.body());
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "getAnnonceById failure: " + errorMessage);
                    callback.onFailure("Failed to get request details: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<BloodRequest> call, @NonNull Throwable t) {
                Log.e(TAG, "getAnnonceById network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void getAnnoncesByHospital(int hospitalId, AnnonceCallback<List<BloodRequest>> callback) {
        annonceApiService.getAnnoncesByHospital(hospitalId).enqueue(new Callback<List<BloodRequest>>() {
            @Override
            public void onResponse(@NonNull Call<List<BloodRequest>> call, @NonNull Response<List<BloodRequest>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "getAnnoncesByHospital success: " + response.body().size() + " items");
                    callback.onSuccess(response.body());
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "getAnnoncesByHospital failure: " + errorMessage);
                    callback.onFailure("Failed to get hospital requests: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<BloodRequest>> call, @NonNull Throwable t) {
                Log.e(TAG, "getAnnoncesByHospital network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void deleteAnnonce(int annonceId, AnnonceCallback<Void> callback) {
        annonceApiService.deleteAnnonce(annonceId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "deleteAnnonce success");
                    callback.onSuccess(null);
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "deleteAnnonce failure: " + errorMessage);
                    callback.onFailure("Failed to delete request: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "deleteAnnonce network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
}



