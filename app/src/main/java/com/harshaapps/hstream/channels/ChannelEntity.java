package com.harshaapps.hstream.channels;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "channels")
public class ChannelEntity {
    @PrimaryKey
    @NonNull
    public String channelId;

    public String channelName;
    public String channelLanguageId;
    public String channelCategoryId;
    public String logoUrl;
    public String channelOrder;
    public boolean isHD;
    public boolean isCatchupAvailable;
    public int isCam;
    public int screenType;
    public int broadcasterId;
    public long createdAt;

    // For display purposes
    public String channelLanguage;
    public String channelCategory;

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

    public ChannelEntity() {
        this.channelId = "";
        this.createdAt = System.currentTimeMillis();
    }

    public ChannelEntity(@NonNull String channelId, String channelName, String channelLanguageId,
                         String channelCategoryId, String logoUrl) {
        this.channelId = channelId;
        this.channelName = channelName;
        this.channelLanguageId = channelLanguageId;
        this.channelCategoryId = channelCategoryId;
        this.logoUrl = logoUrl;
        this.createdAt = System.currentTimeMillis();

        // Set display names
        this.channelLanguage = getLanguageName(channelLanguageId);
        this.channelCategory = getGenreName(channelCategoryId);
    }

    @NonNull
    public String getChannelId() {
        return channelId;
    }

    public void setChannelId(@NonNull String channelId) {
        this.channelId = channelId;
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    public String getChannelLanguageId() {
        return channelLanguageId;
    }

    public void setChannelLanguageId(String channelLanguageId) {
        this.channelLanguageId = channelLanguageId;
        this.channelLanguage = getLanguageName(channelLanguageId);
    }

    public String getChannelCategoryId() {
        return channelCategoryId;
    }

    public void setChannelCategoryId(String channelCategoryId) {
        this.channelCategoryId = channelCategoryId;
        this.channelCategory = getGenreName(channelCategoryId);
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getChannelLanguage() {
        if (channelLanguage == null) {
            channelLanguage = getLanguageName(channelLanguageId);
        }
        return channelLanguage;
    }

    public void setChannelLanguage(String channelLanguage) {
        this.channelLanguage = channelLanguage;
    }

    public String getChannelCategory() {
        if (channelCategory == null) {
            channelCategory = getGenreName(channelCategoryId);
        }
        return channelCategory;
    }

    public void setChannelCategory(String channelCategory) {
        this.channelCategory = channelCategory;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    private String getLanguageName(String languageId) {
        if (languageId == null) return "Unknown";

        for (String language : LANGUAGES) {
            String[] parts = language.split(":");
            if (parts[0].equals(languageId)) {
                return parts[1];
            }
        }
        return "Language " + languageId;
    }

    private String getGenreName(String genreId) {
        if (genreId == null) return "Unknown";

        for (String genre : GENRES) {
            String[] parts = genre.split(":");
            if (parts[0].equals(genreId)) {
                return parts[1];
            }
        }
        return "Category " + genreId;
    }
}