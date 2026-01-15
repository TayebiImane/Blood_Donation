package com.lifelink.app.network.services;

import com.lifelink.app.models.User;
import com.lifelink.app.network.dto.request.CreateUserRequest;
import com.lifelink.app.network.LoginRequest;
import com.lifelink.app.network.dto.response.LoginResponse;

import com.lifelink.app.network.dto.request.UpdateUserRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface AuthApiService {

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("users")
    Call<User> createUser(@Body CreateUserRequest createUserRequest);

    @GET("users/{id}")
    Call<User> getUserById(@Path("id") int id);

    @PUT("users/{id}")
    Call<User> updateUser(@Path("id") int id, @Body UpdateUserRequest updateUserRequest);
}
