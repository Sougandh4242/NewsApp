package com.example.modernnewsapp.api;

import com.example.modernnewsapp.models.VideoResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface YouTubeApiService {

    // --- We are back to the cheap, efficient 'playlistItems' endpoint ---
    @GET("playlistItems")
    Call<VideoResponse> getChannelVideos(
            @Query("part") String part,
            @Query("playlistId") String playlistId,
            @Query("key") String apiKey,
            @Query("maxResults") int maxResults,
            @Query("pageToken") String pageToken // This is the key for infinite scroll
    );
}