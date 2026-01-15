package com.lifelink.app.network;

import com.lifelink.app.network.services.AnnonceApiService;
import com.lifelink.app.network.services.AuthApiService;
import com.lifelink.app.network.services.DonationApiService;
import com.lifelink.app.network.services.MiscApiService;
import com.lifelink.app.network.services.UserApiService;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

public class RetrofitClient {

    // Base URL for endpoints under /api/
    private static final String BASE_URL_API = "http://192.168.43.21:8888/api/";
    private static final String BASE_URL_ROOT = "http://192.168.43.21:8888/";


    private static Retrofit retrofitApi = null;
    private static Retrofit retrofitRoot = null;

    private static OkHttpClient getHttpClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        return new OkHttpClient.Builder().addInterceptor(interceptor).build();
    }

    private static Gson createGsonDateAdapter() {
        final DateFormat ISO_8601_FORMAT_MILLIS_UTC = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        ISO_8601_FORMAT_MILLIS_UTC.setTimeZone(TimeZone.getTimeZone("UTC"));

        return new GsonBuilder()
                .registerTypeAdapter(Date.class, new JsonDeserializer<Date>() {
                    @Override
                    public Date deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                        String dateString = json.getAsString();
                        if (dateString == null || dateString.isEmpty()) {
                            return null;
                        }

                        // Normalize date string:
                        // 1. Truncate fractional seconds to milliseconds (SSS) if more than 3 digits.
                        // 2. Append 'Z' if no timezone indicator is present (assuming UTC based on backend's common practice).

                        String normalizedDateString = dateString;

                        int dotIndex = normalizedDateString.lastIndexOf('.');
                        int tIndex = normalizedDateString.lastIndexOf('T');

                        if (dotIndex > tIndex && dotIndex != -1) { // Has fractional seconds
                            int timezoneIndex = -1;
                            if (normalizedDateString.endsWith("Z")) {
                                timezoneIndex = normalizedDateString.length() - 1;
                            } else if (normalizedDateString.matches(".*[+-]\\d{2}:\\d{2}$")) {
                                // Find start of timezone offset if present
                                int plusIndex = normalizedDateString.lastIndexOf('+');
                                int minusIndex = normalizedDateString.lastIndexOf('-');
                                timezoneIndex = Math.max(plusIndex, minusIndex);
                            }

                            String fractionalPart;
                            if (timezoneIndex != -1) {
                                fractionalPart = normalizedDateString.substring(dotIndex + 1, timezoneIndex);
                            } else {
                                fractionalPart = normalizedDateString.substring(dotIndex + 1);
                            }

                            if (fractionalPart.length() > 3) {
                                normalizedDateString = normalizedDateString.substring(0, dotIndex + 4); // Keep only milliseconds
                                if (timezoneIndex != -1) {
                                    normalizedDateString += dateString.substring(timezoneIndex); // Re-append timezone if existed
                                }
                            }
                        }

                        // Append 'Z' if no timezone indicator is present
                        if (!normalizedDateString.endsWith("Z") && !normalizedDateString.matches(".*[+-]\\d{2}:\\d{2}$")) {
                            normalizedDateString += "Z";
                        }

                        try {
                            return ISO_8601_FORMAT_MILLIS_UTC.parse(normalizedDateString);
                        } catch (ParseException e) {
                            throw new JsonParseException("Failed to parse date: " + dateString + " (normalized to: " + normalizedDateString + ")", e);
                        }
                    }
                })
                // Also add a serializer for consistency, though not strictly needed for this bug
                .registerTypeAdapter(Date.class, new JsonSerializer<Date>() {
                    @Override
                    public JsonElement serialize(Date src, Type typeOfSrc, JsonSerializationContext context) {
                        return new JsonPrimitive(ISO_8601_FORMAT_MILLIS_UTC.format(src));
                    }
                })
                .create();
    }

    /**
     * Gets the Retrofit client instance for the /api/ base URL.
     */
    public static Retrofit getApiClient() {
        if (retrofitApi == null) {
            retrofitApi = new Retrofit.Builder()
                    .baseUrl(BASE_URL_API)
                    .client(getHttpClient())
                    .addConverterFactory(GsonConverterFactory.create(createGsonDateAdapter()))
                    .build();
        }
        return retrofitApi;
    }

    /**
     * Gets the Retrofit client instance for the / (root) base URL.
     */
    public static Retrofit getRootClient() {
        if (retrofitRoot == null) {
            retrofitRoot = new Retrofit.Builder()
                    .baseUrl(BASE_URL_ROOT)
                    .client(getHttpClient())
                    .addConverterFactory(GsonConverterFactory.create(createGsonDateAdapter())) // Use the same adapter
                    .build();
        }
        return retrofitRoot;
    }

    // --- Service Providers using API Client ---

    public static AuthApiService getAuthApiService() {
        return getApiClient().create(AuthApiService.class);
    }

    public static UserApiService getUserApiService() {
        return getApiClient().create(UserApiService.class);
    }

    public static DonationApiService getDonationApiService() {
        return getApiClient().create(DonationApiService.class);
    }

    public static AnnonceApiService getAnnonceApiService() {
        return getApiClient().create(AnnonceApiService.class);
    }

    // --- Service Providers using ROOT Client ---

    public static MiscApiService getMiscApiService() {
        return getRootClient().create(MiscApiService.class);
    }
}
