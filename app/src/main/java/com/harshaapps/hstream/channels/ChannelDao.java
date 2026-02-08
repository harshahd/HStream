package com.harshaapps.hstream.channels;

import androidx.room.*;
import java.util.List;

@Dao
public interface ChannelDao {

    @Query("SELECT * FROM channels ORDER BY channelName")
    List<ChannelEntity> getAllChannels();

    @Query("SELECT * FROM channels WHERE channelId = :channelId")
    ChannelEntity getChannelById(String channelId);

    @Query("SELECT * FROM channels WHERE channelLanguage = :language ORDER BY channelName")
    List<ChannelEntity> getChannelsByLanguage(String language);

    @Query("SELECT * FROM channels WHERE channelCategory = :category ORDER BY channelName")
    List<ChannelEntity> getChannelsByCategory(String category);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ChannelEntity channel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ChannelEntity> channels);

    @Update
    void update(ChannelEntity channel);

    @Delete
    void delete(ChannelEntity channel);

    @Query("DELETE FROM channels")
    void deleteAll();

    @Query("DELETE FROM channels WHERE channelId = :channelId")
    void deleteById(String channelId);

    @Query("SELECT COUNT(*) FROM channels")
    int getCount();

    @Query("SELECT DISTINCT channelLanguage FROM channels ORDER BY channelLanguage")
    List<String> getLanguages();

    @Query("SELECT DISTINCT channelCategory FROM channels ORDER BY channelCategory")
    List<String> getCategories();

    @Query("SELECT * FROM channels WHERE channelName LIKE '%' || :query || '%' OR channelCategory LIKE '%' || :query || '%'")
    List<ChannelEntity> searchChannels(String query);
}