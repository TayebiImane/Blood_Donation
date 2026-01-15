package com.lifelink.app.data.repository;

import androidx.annotation.NonNull;

import com.lifelink.app.models.User;
import com.lifelink.app.network.dto.request.CreateUserRequest;
import com.lifelink.app.network.dto.request.UpdateUserRequest;
import com.lifelink.app.network.services.AuthApiService;
import com.lifelink.app.network.LoginRequest;
import com.lifelink.app.network.dto.response.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private final AuthApiService authApiService;

    public AuthRepository(AuthApiService authApiService) {
        this.authApiService = authApiService;
    }

    public interface AuthCallback<T> {
        void onSuccess(T result);
        void onFailure(String errorMessage);
    }

    public void login(String emailOrUsername, String password, AuthCallback<LoginResponse> callback) {
        LoginRequest loginRequest = new LoginRequest(emailOrUsername, password);
        authApiService.login(loginRequest).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Login failed: " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginResponse> call, @NonNull Throwable t) {
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void createUser(CreateUserRequest createUserRequest, AuthCallback<User> callback) {
        authApiService.createUser(createUserRequest).enqueue(new Callback<User>() {
            @Override
            public void onResponse(@NonNull Call<User> call, @NonNull Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Registration failed: " + response.code() + " " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<User> call, @NonNull Throwable t) {
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void getUserById(int id, AuthCallback<User> callback) {
        authApiService.getUserById(id).enqueue(new Callback<User>() {
            @Override
            public void onResponse(@NonNull Call<User> call, @NonNull Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Failed to get user: " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<User> call, @NonNull Throwable t) {
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }

    public void updateUser(int id, UpdateUserRequest request, AuthCallback<User> callback) {
        authApiService.updateUser(id, request).enqueue(new Callback<User>() {
            @Override
            public void onResponse(@NonNull Call<User> call, @NonNull Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onFailure("Failed to update user: " + response.message());
                }
            }

            @Override
            public void onFailure(@NonNull Call<User> call, @NonNull Throwable t) {
                callback.onFailure("Network error: " + t.getMessage());
            }
        });
    }
}
