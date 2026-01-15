package com.lifelink.app.features.chat.repository;

import android.util.Log;
import com.lifelink.app.models.User;
import com.lifelink.app.network.services.UserApiService;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;

public class UserRepository {
    private final UserApiService apiService;
    private final String token;
    private final Map<Integer, User> userCache = new HashMap<>();

    public UserRepository(UserApiService apiService, String token) {
        this.apiService = apiService;
        this.token = token;
    }

    public void getUserById(int userId, Callback<User> callback) {
        Log.d("LifeLinkChat", "UserRepository: getUserById called for userId=" + userId);
        if (userCache.containsKey(userId)) {
            Log.d("LifeLinkChat", "UserRepository: returning cached user for userId=" + userId);
            callback.onResponse(null, retrofit2.Response.success(userCache.get(userId)));
        } else {
            Log.d("LifeLinkChat", "UserRepository: fetching user from API for userId=" + userId);
            apiService.getUserById(userId, token).enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, retrofit2.Response<User> response) {
                    Log.d("LifeLinkChat", "UserRepository: API response for userId=" + userId + ", code=" + response.code());
                    if (response.isSuccessful() && response.body() != null) {
                        userCache.put(userId, response.body());
                        Log.d("LifeLinkChat", "UserRepository: user cached for userId=" + userId);
                    }
                    callback.onResponse(call, response);
                }
                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    Log.e("LifeLinkChat", "UserRepository: API failure for userId=" + userId, t);
                    callback.onFailure(call, t);
                }
            });
        }
    }
}
