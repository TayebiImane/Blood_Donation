package com.lifelink.app.network.services;

import retrofit2.Call;
import retrofit2.http.*;
import com.lifelink.app.models.User;
import com.lifelink.app.network.dto.request.UpdateUserRequest;
import com.lifelink.app.network.dto.request.CreateUserRequest;
import com.lifelink.app.network.dto.request.LoginRequest;
import com.lifelink.app.network.dto.response.LoginResponse;

import java.util.List;

public interface UserApiService {

    @GET("users")
    Call<List<User>> getAllUsers(@Header("Authorization") String token);

    @GET("users/{id}")
    Call<User> getUserById(@Path("id") int userId, @Header("Authorization") String token);

    @GET("users/{id}")
    Call<User> getUserById(@Path("id") int userId);

    @PUT("users/{id}/update")
    Call<User> updateUser(
            @Path("id") int userId,
            @Body UpdateUserRequest request,
            @Header("Authorization") String token
    );

    @PUT("users/fcm-token")
    Call<Void> updateFcmToken(@Body com.lifelink.app.models.FcmToken fcmToken, @Header("Authorization") String token);


    @POST("email-verification/send")
    Call<Void> sendEmailVerification(@Query("email") String email, @Header("Authorization") String token);

    @POST("email-verification/verify")
    Call<Void> verifyEmail(@Query("email") String email, @Query("code") String code);

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @DELETE("users/{id}")
    Call<Void> deleteUser(@Path("id") int userId, @Header("Authorization") String token);

    @POST("users")
    Call<User> createUser(@Body CreateUserRequest request);

}
