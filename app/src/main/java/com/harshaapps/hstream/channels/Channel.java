package com.harshaapps.hstream.channels;

import androidx.annotation.NonNull;
import com.google.gson.annotations.SerializedName;
import java.util.List;
import android.util.Log;

public class Channel {
    private static final String TAG = "Channel";

    @SerializedName("channel_id")
    @NonNull
    private String channelId;

    @SerializedName("channel_name")
    private String channelName;

    @SerializedName("channelLanguageId")
    private String channelLanguageId;

    @SerializedName("channelCategoryId")
    private String channelCategoryId;

    @SerializedName("logoUrl")
    private String logoUrl;

    @SerializedName("channel_order")
    private String channelOrder;

    @SerializedName("isHD")
    private boolean isHD;

    @SerializedName("isCatchupAvailable")
    private boolean isCatchupAvailable;

    @SerializedName("isCam")
    private int isCam;

    @SerializedName("screenType")
    private int screenType;

    @SerializedName("broadcasterId")
    private int broadcasterId;

    @SerializedName("packageIds")
    private List<String> packageIds;

    @SerializedName("playbackRightIds")
    private List<String> playbackRightIds;

    // Additional field for stream URL (not from JSON)
    private String channelUrl;

    // Language mapping
    private static final String[] LANGUAGES = {
            "1:Hindi", "2:Marathi", "3:Punjabi", "4:Urdu", "5:Bengali",
            "6:English", "7:Malayalam", "8:Tamil", "9:Gujarati", "10:Odia",
            "11:Telugu", "12:Bhojpuri", "13:Kannada", "14:Assamese", "15:Nepali", "16:French"
    };

    // Genre mapping
    private static final String[] GENRES = {
            "5:Entertainment", "6:Movies", "7:Kids", "8:Sports", "9:Lifestyle",
            "10:Infotainment", "11:Religious", "12:News", "13:Music", "14:Regional",
            "15:Devotional", "16:Business News", "17:Educational", "18:Shopping", "19:Jio Darshan"
    };

    public Channel() {
        this.channelId = "";
        Log.d(TAG, "Empty Channel constructor called");
    }

    public Channel(@NonNull String channelId, String channelName, String channelLanguageId,
                   String channelCategoryId, String logoUrl) {
        this.channelId = channelId;
        this.channelName = channelName;
        this.channelLanguageId = channelLanguageId;
        this.channelCategoryId = channelCategoryId;
        this.logoUrl = logoUrl;
        Log.d(TAG, "Channel created: " + channelName + " (" + channelId + ")");
    }

    @NonNull
    public String getChannelId() {
        return channelId != null ? channelId : "";
    }

    public void setChannelId(@NonNull String channelId) {
        this.channelId = channelId;
    }

    public String getChannelName() {
        return channelName != null ? channelName : "Unknown Channel";
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    public String getChannelLanguageId() {
        return channelLanguageId;
    }

    public void setChannelLanguageId(String channelLanguageId) {
        this.channelLanguageId = channelLanguageId;
    }

    public String getChannelCategoryId() {
        return channelCategoryId;
    }

    public void setChannelCategoryId(String channelCategoryId) {
        this.channelCategoryId = channelCategoryId;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getChannelUrl() {
        return channelUrl;
    }

    public void setChannelUrl(String channelUrl) {
        this.channelUrl = channelUrl;
        Log.d(TAG, "Channel URL set for: " + channelName);
    }

    // Get proper language name
    public String getChannelLanguage() {
        String language = getLanguageName(channelLanguageId);
        Log.d(TAG, "Language mapping: " + channelLanguageId + " -> " + language);
        return language;
    }

    // Get proper genre/category name
    public String getChannelCategory() {
        String category = getGenreName(channelCategoryId);
        Log.d(TAG, "Category mapping: " + channelCategoryId + " -> " + category);
        return category;
    }

    private String getLanguageName(String languageId) {
        if (languageId == null) {
            Log.w(TAG, "Language ID is null");
            return "Unknown";
        }

        for (String language : LANGUAGES) {
            String[] parts = language.split(":");
            if (parts[0].equals(languageId)) {
                return parts[1];
            }
        }
        Log.w(TAG, "Unknown language ID: " + languageId);
        return "Language " + languageId;
    }

    private String getGenreName(String genreId) {
        if (genreId == null) {
            Log.w(TAG, "Genre ID is null");
            return "Unknown";
        }

        for (String genre : GENRES) {
            String[] parts = genre.split(":");
            if (parts[0].equals(genreId)) {
                return parts[1];
            }
        }
        Log.w(TAG, "Unknown genre ID: " + genreId);
        return "Category " + genreId;
    }

    public String getChannelOrder() { return channelOrder; }
    public void setChannelOrder(String channelOrder) { this.channelOrder = channelOrder; }
    public boolean isHD() { return isHD; }
    public void setHD(boolean HD) { isHD = HD; }
    public boolean isCatchupAvailable() { return isCatchupAvailable; }
    public void setCatchupAvailable(boolean catchupAvailable) { isCatchupAvailable = catchupAvailable; }
    public int getIsCam() { return isCam; }
    public void setIsCam(int isCam) { this.isCam = isCam; }
    public int getScreenType() { return screenType; }
    public void setScreenType(int screenType) { this.screenType = screenType; }
    public int getBroadcasterId() { return broadcasterId; }
    public void setBroadcasterId(int broadcasterId) { this.broadcasterId = broadcasterId; }
    public List<String> getPackageIds() { return packageIds; }
    public void setPackageIds(List<String> packageIds) { this.packageIds = packageIds; }
    public List<String> getPlaybackRightIds() { return playbackRightIds; }
    public void setPlaybackRightIds(List<String> playbackRightIds) { this.playbackRightIds = playbackRightIds; }

    @Override
    public String toString() {
        return "Channel{" +
                "channelId='" + channelId + '\'' +
                ", channelName='" + channelName + '\'' +
                ", channelLanguage='" + getChannelLanguage() + '\'' +
                ", channelCategory='" + getChannelCategory() + '\'' +
                ", channelUrl='" + (channelUrl != null ? "SET" : "NOT SET") + '\'' +
                '}';
    }
}