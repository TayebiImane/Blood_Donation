package com.lifelink.app.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;

import com.lifelink.app.models.FcmToken;
import com.lifelink.app.network.RetrofitClient;
import com.lifelink.app.network.services.UserApiService;
import com.lifelink.app.session.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {

    private static final String TAG = "UserRepository";
    private static final String PREF_FCM = "fcm_preferences";
    private static final String KEY_FAILED_TOKEN = "failed_fcm_token";
    
    private UserApiService userApiService;
    private SessionManager sessionManager;
    private Context context;

    public UserRepository(SessionManager sessionManager) {
        this.userApiService = RetrofitClient.getUserApiService();
        this.sessionManager = sessionManager;
    }

    public UserRepository(SessionManager sessionManager, Context context) {
        this.userApiService = RetrofitClient.getUserApiService();
        this.sessionManager = sessionManager;
        this.context = context;
    }

    public void updateFcmToken(String fcmToken) {
        if (!sessionManager.isLoggedIn()) {
            Log.d(TAG, "Not logged in, skipping FCM token update.");
            return;
        }

        String authToken = sessionManager.getAuthToken();
        if (authToken == null || authToken.isEmpty()) {
            Log.e(TAG, "Auth token is null or empty, cannot update FCM token.");
            return;
        }

        FcmToken tokenObject = new FcmToken(fcmToken);
        userApiService.updateFcmToken(tokenObject, "Bearer " + authToken)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                        if (response.isSuccessful()) {
                            Log.d(TAG, "FCM token updated successfully on server.");
                            clearFailedToken();
                        } else if (response.code() == 400 || response.code() == 401) {
                            Log.e(TAG, "FCM token rejected by server (code: " + response.code() + "). Token may be invalid.");
                            // Log the invalid token for debugging
                            saveFailedToken(fcmToken);
                        } else {
                            Log.e(TAG, "Failed to update FCM token. Code: " + response.code() + ", Message: " + response.message());
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                        Log.e(TAG, "Error updating FCM token: " + t.getMessage(), t);
                    }
                });
    }

    private void saveFailedToken(String token) {
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(PREF_FCM, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_FAILED_TOKEN, token).apply();
        }
    }

    private void clearFailedToken() {
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences(PREF_FCM, Context.MODE_PRIVATE);
            prefs.edit().remove(KEY_FAILED_TOKEN).apply();
        }
    }
}
