package com.harshaapps.hstream.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;
import java.io.IOException;

public class AuthProvider {
    private static final String TAG = "AuthProvider";
    private static final String PREFS_NAME = "JioTVCredentials";
    private static final String KEY_CREDENTIALS = "user_credentials";
    private static final String KEY_CHANNEL_TO_PLAY = "channel_to_play_after_login";

    private final Context context;
    private final Gson gson;
    private final OkHttpClient client;
    private JsonObject credsData;

    public AuthProvider(Context context) {
        this.context = context;
        this.gson = new Gson();
        this.client = new OkHttpClient();
        loadCredentials();
    }

    private void loadCredentials() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String credentials = prefs.getString(KEY_CREDENTIALS, null);

        if (credentials != null) {
            try {
                credsData = JsonParser.parseString(credentials).getAsJsonObject();
                Log.d(TAG, "Credentials loaded successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error parsing credentials: " + e.getMessage());
                credsData = new JsonObject();
            }
        } else {
            Log.d(TAG, "No credentials found in SharedPreferences");
            credsData = new JsonObject();
        }
    }

    public boolean refreshLogin() {
        if (!isLoggedIn()) {
            Log.e(TAG, "Cannot refresh login - user not logged in");
            return false;
        }

        try {
            String refreshUrl = "https://auth.media.jio.com/tokenservice/apis/v1/refreshtoken";

            JsonObject refreshBody = new JsonObject();
            refreshBody.addProperty("appName", "RJIL_JioTV");
            refreshBody.addProperty("deviceId", getDeviceId());
            refreshBody.addProperty("refreshToken", getRefreshToken());

            String jsonBody = refreshBody.toString();

            Request request = new Request.Builder()
                    .url(refreshUrl)
                    .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                    .addHeader("accesstoken", getAuthToken())
                    .addHeader("uniqueId", getUniqueId())
                    .addHeader("os", "android")
                    .addHeader("devicetype", "phone")
                    .addHeader("versionCode", "338")
                    .addHeader("content-type", "application/json")
                    .addHeader("user-agent", "okhttp/4.9.3")
                    .build();

            Log.d(TAG, "Refreshing login token...");

            try (Response response = client.newCall(request).execute()) {
                int statusCode = response.code();
                Log.d(TAG, "Refresh token response code: " + statusCode);

                if (statusCode == 200) {
                    String responseBody = response.body().string();
                    Log.d(TAG, "Refresh token response: " + responseBody);

                    JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                    if (jsonResponse.has("authToken")) {
                        String newAuthToken = jsonResponse.get("authToken").getAsString();

                        // Update the auth token in credentials
                        credsData.addProperty("authToken", newAuthToken);

                        // Save updated credentials to SharedPreferences
                        saveCredentials(credsData.toString());

                        Log.d(TAG, "Login refreshed successfully");
                        return true;
                    } else {
                        Log.e(TAG, "No authToken in refresh response");
                        return false;
                    }
                } else {
                    Log.e(TAG, "Refresh token failed with status: " + statusCode);
                    return false;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error refreshing login: " + e.getMessage());
            return false;
        }
    }

    public void saveCredentials(String credentials) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_CREDENTIALS, credentials).apply();

        try {
            credsData = JsonParser.parseString(credentials).getAsJsonObject();
            Log.d(TAG, "Credentials saved successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error parsing saved credentials: " + e.getMessage());
            credsData = new JsonObject();
        }
    }

    public void saveChannelToPlayAfterLogin(String channelId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_CHANNEL_TO_PLAY, channelId).apply();
        Log.d(TAG, "Saved channel to play after login: " + channelId);
    }

    public String getChannelToPlayAfterLogin() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_CHANNEL_TO_PLAY, null);
    }

    public void clearChannelToPlayAfterLogin() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_CHANNEL_TO_PLAY).apply();
        Log.d(TAG, "Cleared channel to play after login");
    }

    public boolean isLoggedIn() {
        try {
            boolean loggedIn = credsData.has("sessionAttributes") &&
                    credsData.getAsJsonObject("sessionAttributes").has("user") &&
                    credsData.has("authToken") &&
                    credsData.has("refreshToken");
            Log.d(TAG, "isLoggedIn: " + loggedIn);
            return loggedIn;
        } catch (Exception e) {
            Log.e(TAG, "Error checking login status: " + e.getMessage());
            return false;
        }
    }

    public String getAuthToken() {
        try {
            return credsData.get("authToken").getAsString();
        } catch (Exception e) {
            Log.e(TAG, "Error getting auth token: " + e.getMessage());
            return null;
        }
    }

    public String getRefreshToken() {
        try {
            return credsData.get("refreshToken").getAsString();
        } catch (Exception e) {
            Log.e(TAG, "Error getting refresh token: " + e.getMessage());
            return null;
        }
    }

    public String getDeviceId() {
        try {
            return credsData.get("deviceId").getAsString();
        } catch (Exception e) {
            Log.e(TAG, "Error getting device ID: " + e.getMessage());
            return null;
        }
    }

    public String getUniqueId() {
        try {
            return credsData.getAsJsonObject("sessionAttributes")
                    .getAsJsonObject("user")
                    .get("unique").getAsString();
        } catch (Exception e) {
            Log.e(TAG, "Error getting unique ID: " + e.getMessage());
            return null;
        }
    }

    public AuthModels.User getUser() {
        try {
            JsonObject userJson = credsData.getAsJsonObject("sessionAttributes")
                    .getAsJsonObject("user");
            return gson.fromJson(userJson, AuthModels.User.class);
        } catch (Exception e) {
            Log.e(TAG, "Error getting user: " + e.getMessage());
            return null;
        }
    }

    public void logout() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .remove(KEY_CREDENTIALS)
                .remove(KEY_CHANNEL_TO_PLAY)
                .apply();
        credsData = new JsonObject();
        Log.d(TAG, "User logged out successfully");
    }
}