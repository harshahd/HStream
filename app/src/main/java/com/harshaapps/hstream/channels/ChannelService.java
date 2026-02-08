package com.harshaapps.hstream.channels;

import android.content.Context;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.harshaapps.hstream.auth.AuthProvider;
import com.harshaapps.hstream.auth.AuthModels;
import okhttp3.*;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChannelService {
    private static final String TAG = "ChannelService";

    // URLs
    private static final String CHANNELS_URL = "https://jiotv.data.cdn.jio.com/apis/v1.4/getMobileChannelList/get/?os=android&devicetype=phone";
    private static final String CHANNEL_STREAM_URL = "https://jiotvapi.media.jio.com/playback/apis/v1/geturl";

    // Headers constants
    private static final String APP_KEY = "NzNiMDhlYzQyNjJm";
    private static final String USER_GROUP = "tvYR7NSNn7rymo3F";
    private static final String VERSION_CODE = "338";

    private final Context context;
    private final OkHttpClient client;
    private final Gson gson;
    private final AuthProvider authProvider;
    private final ExecutorService executor;

    public ChannelService(Context context) {
        this.context = context;
        this.client = new OkHttpClient();
        this.gson = new Gson();
        this.authProvider = new AuthProvider(context);
        this.executor = Executors.newSingleThreadExecutor();
        Log.d(TAG, "ChannelService initialized");
    }

    // Callback interfaces
    public interface ChannelsCallback {
        void onSuccess(List<Channel> channels);
        void onError(String error);
    }

    public interface ChannelUrlCallback {
        void onSuccess(String channelUrl);
        void onError(String error);
    }

    /**
     * Fetches the list of all available channels
     */
    public void fetchChannels(ChannelsCallback callback) {
        Log.d(TAG, "Starting to fetch channels from: " + CHANNELS_URL);

        executor.execute(() -> {
            try {
                Request request = new Request.Builder()
                        .url(CHANNELS_URL)
                        .addHeader("User-Agent", "okhttp/4.9.3")
                        .build();

                Log.d(TAG, "Executing network request for channels");
                try (Response response = client.newCall(request).execute()) {
                    Log.d(TAG, "Channels response received. Code: " + response.code() + ", Message: " + response.message());

                    if (response.isSuccessful() && response.body() != null) {
                        String responseBody = response.body().string();
                        Log.d(TAG, "Channels response body length: " + responseBody.length());

                        if (responseBody.length() < 1000) {
                            Log.d(TAG, "Channels response body: " + responseBody);
                        }

                        // Parse as JSON object first to check structure
                        JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                        Log.d(TAG, "JSON keys in channels response: " + jsonResponse.keySet());

                        if (jsonResponse.has("result")) {
                            JsonArray channelsArray = jsonResponse.getAsJsonArray("result");
                            Log.d(TAG, "Number of channels in result array: " + channelsArray.size());

                            List<Channel> channels = new ArrayList<>();
                            for (int i = 0; i < channelsArray.size(); i++) {
                                JsonObject channelObj = channelsArray.get(i).getAsJsonObject();
                                Channel channel = gson.fromJson(channelObj, Channel.class);
                                channels.add(channel);

                                // Log first few channels for debugging
                                if (i < 3) {
                                    Log.d(TAG, "Channel[" + i + "]: " +
                                            "ID=" + channel.getChannelId() +
                                            ", Name=" + channel.getChannelName() +
                                            ", LangID=" + channel.getChannelLanguageId() +
                                            ", CatID=" + channel.getChannelCategoryId() +
                                            ", Lang=" + channel.getChannelLanguage() +
                                            ", Cat=" + channel.getChannelCategory());
                                }
                            }

                            Log.d(TAG, "Successfully parsed " + channels.size() + " channels");
                            callback.onSuccess(channels);
                        } else {
                            String errorMsg = "No 'result' field in channels response. Available fields: " + jsonResponse.keySet();
                            Log.e(TAG, errorMsg);
                            callback.onError(errorMsg);
                        }
                    } else {
                        String errorMsg = "HTTP error fetching channels: " + response.code() + " - " + response.message();
                        Log.e(TAG, errorMsg);
                        callback.onError(errorMsg);
                    }
                }
            } catch (Exception e) {
                String errorMsg = "Network error fetching channels: " + e.getMessage();
                Log.e(TAG, errorMsg, e);
                callback.onError(errorMsg);
            }
        });
    }

    /**
     * Fetches the stream URL for a specific channel
     */
    public void getChannelUrl(String channelId, ChannelUrlCallback callback) {
        if (!authProvider.isLoggedIn()) {
            callback.onError("User not logged in");
            return;
        }

        executor.execute(() -> {
            try {
                String channelUrl = fetchChannelUrl(channelId, false);
                if (channelUrl != null) {
                    callback.onSuccess(channelUrl);
                } else {
                    callback.onError("Failed to get channel URL");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error getting channel URL: " + e.getMessage());
                callback.onError(e.getMessage());
            }
        });
    }

    /**
     * Internal method to fetch channel URL with retry logic for token refresh
     */
    private String fetchChannelUrl(String channelId, boolean isRetry) {
        try {
            String channelData = "stream_type=Seek&channel_id=" + channelId;
            Log.d(TAG, "Channel data: " + channelData);

            RequestBody body = RequestBody.create(
                    channelData,
                    MediaType.parse("application/x-www-form-urlencoded")
            );

            // Get user info for headers
            AuthModels.User user = authProvider.getUser();
            if (user == null) {
                Log.e(TAG, "User information not available for channel URL request");
                return null;
            }

            // Log all headers for debugging
            Log.d(TAG, "Request Headers:");
            Log.d(TAG, "  deviceid: " + authProvider.getDeviceId());
            Log.d(TAG, "  uniqueid: " + authProvider.getUniqueId());
            Log.d(TAG, "  userid: " + user.subscriberId);
            Log.d(TAG, "  crmid: " + user.subscriberId);
            Log.d(TAG, "  accesstoken: " + (authProvider.getAuthToken() != null ?
                    authProvider.getAuthToken().substring(0, Math.min(20, authProvider.getAuthToken().length())) + "..." : "NULL"));

            Request request = new Request.Builder()
                    .url(CHANNEL_STREAM_URL)
                    .post(body)
                    .addHeader("user-agent", "okhttp/4.9.3")
                    .addHeader("appkey", APP_KEY)
                    .addHeader("devicetype", "phone")
                    .addHeader("os", "android")
                    .addHeader("deviceid", authProvider.getDeviceId())
                    .addHeader("uniqueid", authProvider.getUniqueId())
                    .addHeader("usergroup", USER_GROUP)
                    .addHeader("userid", user.subscriberId)
                    .addHeader("crmid", user.subscriberId)
                    .addHeader("content-type", "application/x-www-form-urlencoded")
                    .addHeader("versioncode", VERSION_CODE)
                    .addHeader("accesstoken", authProvider.getAuthToken())
                    .build();

            Log.d(TAG, "Making request to: " + CHANNEL_STREAM_URL);

            try (Response response = client.newCall(request).execute()) {
                int statusCode = response.code();
                String responseBody = response.body() != null ? response.body().string() : "null";

                Log.d(TAG, "=== CHANNEL URL RESPONSE ===");
                Log.d(TAG, "Status Code: " + statusCode);
                Log.d(TAG, "Response Body: " + responseBody);
                Log.d(TAG, "Response Headers: " + response.headers());

                if (statusCode == 419 && !isRetry) {
                    // Token expired, try to refresh and retry
                    Log.d(TAG, "Token expired (419), refreshing login...");
                    boolean refreshed = authProvider.refreshLogin();
                    if (refreshed && authProvider.isLoggedIn()) {
                        Log.d(TAG, "Login refreshed successfully, retrying channel URL request");
                        return fetchChannelUrl(channelId, true); // Retry with new token
                    } else {
                        Log.e(TAG, "Authentication error after refresh");
                        return null;
                    }
                } else if (statusCode == 200) {
                    JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                    if (jsonResponse.has("result")) {
                        String channelUrl = jsonResponse.get("result").getAsString();
                        Log.d(TAG, "Got channel stream URL successfully for: " + channelId);
                        Log.d(TAG, "Stream URL: " + channelUrl);
                        return channelUrl;
                    } else {
                        Log.e(TAG, "No result field in channel URL response. Full response: " + responseBody);
                        return null;
                    }
                } else if (statusCode == 403) {
                    Log.e(TAG, "Channel stream not allowed (403) for: " + channelId);
                    return null;
                } else if (statusCode == 419 && isRetry) {
                    Log.e(TAG, "Token refresh didn't help, still getting 419 for: " + channelId);
                    return null;
                } else {
                    Log.e(TAG, "Unexpected status code for channel URL: " + statusCode + " for: " + channelId);
                    Log.e(TAG, "Response: " + responseBody);
                    return null;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception in fetchChannelUrl for " + channelId + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    /**
     * Shutdown the executor service
     */
    public void shutdown() {
        executor.shutdown();
        Log.d(TAG, "ChannelService shutdown");
    }

    /**
     * Check if the service is running (executor not shutdown)
     */
    public boolean isRunning() {
        return !executor.isShutdown();
    }
}