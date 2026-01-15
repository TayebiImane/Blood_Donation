package com.lifelink.app.data.repository;

import androidx.annotation.NonNull;

import com.lifelink.app.models.Donation;
import com.lifelink.app.models.Donor;
import com.lifelink.app.network.dto.request.CreateDonationRequest;
import com.lifelink.app.network.services.DonationApiService;
import android.util.Log;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DonationRepository {

    private final DonationApiService donationApiService;
    private static final String TAG = "DonationRepository";

    public DonationRepository(DonationApiService donationApiService) {
        this.donationApiService = donationApiService;
    }

    public interface DonationCallback<T> {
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

    public void createDonation(CreateDonationRequest request, DonationCallback<Donation> callback) {
        donationApiService.createDonation(request).enqueue(new Callback<Donation>() {
            @Override
            public void onResponse(@NonNull Call<Donation> call, @NonNull Response<Donation> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "createDonation success: " + response.body());
                    callback.onSuccess(response.body());
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "createDonation failure: " + errorMessage);
                    callback.onFailure("Failed to create donation: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<Donation> call, @NonNull Throwable t) {
                Log.e(TAG, "createDonation network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void deleteDonation(int donationId, DonationCallback<Void> callback) {
        donationApiService.deleteDonation(donationId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "deleteDonation success");
                    callback.onSuccess(null);
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "deleteDonation failure: " + errorMessage);
                    callback.onFailure("Failed to delete donation: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                Log.e(TAG, "deleteDonation network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void confirmDonation(int donationId, DonationCallback<Void> callback) {
        donationApiService.confirmDonation(donationId).enqueue(new Callback<Donation>() {
            @Override
            public void onResponse(@NonNull Call<Donation> call, @NonNull Response<Donation> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "confirmDonation success");
                    callback.onSuccess(null);
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "confirmDonation failure: " + errorMessage);
                    callback.onFailure("Failed to confirm donation: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<Donation> call, @NonNull Throwable t) {
                Log.e(TAG, "confirmDonation network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void getDonationsByUser(int userId, DonationCallback<List<Donation>> callback) {
        donationApiService.getDonationsByUser(userId).enqueue(new Callback<List<Donation>>() {
            @Override
            public void onResponse(@NonNull Call<List<Donation>> call, @NonNull Response<List<Donation>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "getDonationsByUser success: " + response.body().size() + " items");
                    callback.onSuccess(response.body());
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "getDonationsByUser failure: " + errorMessage);
                    callback.onFailure("Failed to get user donations: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Donation>> call, @NonNull Throwable t) {
                Log.e(TAG, "getDonationsByUser network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void getDonorsByHospital(int hospitalId, DonationCallback<List<Donor>> callback) {
        donationApiService.getDonorsByHospital(hospitalId).enqueue(new Callback<List<Donor>>() {
            @Override
            public void onResponse(@NonNull Call<List<Donor>> call, @NonNull Response<List<Donor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.d(TAG, "getDonorsByHospital success: " + response.body().size() + " items");
                    callback.onSuccess(response.body());
                } else {
                    String errorMessage = getErrorMessage(response);
                    Log.e(TAG, "getDonorsByHospital failure: " + errorMessage);
                    callback.onFailure("Failed to get hospital donors: " + errorMessage);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Donor>> call, @NonNull Throwable t) {
                Log.e(TAG, "getDonorsByHospital network error: " + t.getMessage(), t);
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
}
