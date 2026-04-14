package com.example.modernnewsapp.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

// This is the model for the YouTube API's response
public class VideoResponse {

    @SerializedName("items")
    private List<VideoArticle> videos; // This points to our new VideoArticle

    @SerializedName("nextPageToken")
    private String nextPageToken;

    public List<VideoArticle> getVideos() {
        return videos;
    }

    public String getNextPageToken() {
        return nextPageToken;
    }
}