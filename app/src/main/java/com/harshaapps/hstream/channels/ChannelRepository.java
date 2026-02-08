package com.harshaapps.hstream.channels;

import android.content.Context;
import android.util.Log;
import java.util.List;
import java.util.ArrayList;

public class ChannelRepository {
    private static final String TAG = "ChannelRepository";
    private final Context context;
    private final ChannelService channelService;
    private List<Channel> cachedChannels;

    public ChannelRepository(Context context) {
        this.context = context;
        this.channelService = new ChannelService(context);
        Log.d(TAG, "ChannelRepository initialized");
    }

    public interface DataLoadCallback {
        void onChannelsLoaded(List<Channel> channels);
        void onError(String error);
    }

    public void loadChannels(DataLoadCallback callback) {
        Log.d(TAG, "Loading channels from repository");

        // If we have cached channels, return them immediately
        if (cachedChannels != null && !cachedChannels.isEmpty()) {
            Log.d(TAG, "Returning cached channels: " + cachedChannels.size());
            callback.onChannelsLoaded(cachedChannels);
            return;
        }

        // Otherwise fetch from network
        refreshChannels(callback);
    }

    public void refreshChannels(DataLoadCallback callback) {
        Log.d(TAG, "Refreshing channels from network");

        channelService.fetchChannels(new ChannelService.ChannelsCallback() {
            @Override
            public void onSuccess(List<Channel> channels) {
                Log.d(TAG, "Channels fetched successfully: " + channels.size());

                // Cache the channels
                cachedChannels = channels;

                // Return through callback
                callback.onChannelsLoaded(channels);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error fetching channels: " + error);
                callback.onError(error);
            }
        });
    }

    public List<Channel> getCachedChannels() {
        return cachedChannels != null ? new ArrayList<>(cachedChannels) : new ArrayList<>();
    }

    public void clearCache() {
        cachedChannels = null;
        Log.d(TAG, "Channel cache cleared");
    }

    public void cleanup() {
        if (channelService != null) {
            channelService.shutdown();
        }
        Log.d(TAG, "ChannelRepository cleanup completed");
    }
}