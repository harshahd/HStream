package com.harshaapps.hstream.channels;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.util.Log;

public class ChannelApiService {
    private static final String TAG = "ChannelApiService";
    private static final String CHANNELS_URL = "https://jiotv.data.cdn.jio.com/apis/v1.4/getMobileChannelList/get/?os=android&devicetype=phone";
    private final OkHttpClient client;
    private final Gson gson;
    private final ExecutorService executor;

    public ChannelApiService() {
        this.client = new OkHttpClient();
        this.gson = new Gson();
        this.executor = Executors.newSingleThreadExecutor();
        Log.d(TAG, "ChannelApiService initialized");
    }

    public interface ChannelsCallback {
        void onSuccess(List<Channel> channels);
        void onError(String error);
    }

    public void fetchChannels(ChannelsCallback callback) {
        Log.d(TAG, "Starting to fetch channels from: " + CHANNELS_URL);

        executor.execute(() -> {
            try {
                Request request = new Request.Builder()
                        .url(CHANNELS_URL)
                        .addHeader("User-Agent", "okhttp/4.9.3")
                        .build();

                Log.d(TAG, "Executing network request");
                try (Response response = client.newCall(request).execute()) {
                    Log.d(TAG, "Response received. Code: " + response.code() + ", Message: " + response.message());

                    if (response.isSuccessful() && response.body() != null) {
                        String responseBody = response.body().string();
                        Log.d(TAG, "Response body length: " + responseBody.length());

                        if (responseBody.length() < 1000) {
                            Log.d(TAG, "Response body: " + responseBody);
                        }

                        // Parse as JSON object first to check structure
                        JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                        Log.d(TAG, "JSON keys in response: " + jsonResponse.keySet());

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
                            String errorMsg = "No 'result' field in response. Available fields: " + jsonResponse.keySet();
                            Log.e(TAG, errorMsg);
                            callback.onError(errorMsg);
                        }
                    } else {
                        String errorMsg = "HTTP error: " + response.code() + " - " + response.message();
                        Log.e(TAG, errorMsg);
                        callback.onError(errorMsg);
                    }
                }
            } catch (Exception e) {
                String errorMsg = "Network error: " + e.getMessage();
                Log.e(TAG, errorMsg, e);
                callback.onError(errorMsg);
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
        Log.d(TAG, "ChannelApiService shutdown");
    }
}