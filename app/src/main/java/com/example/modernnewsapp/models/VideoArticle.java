package com.example.modernnewsapp.models;

import com.google.gson.annotations.SerializedName;

// This class is for a "playlistItem"
public class VideoArticle {

    @SerializedName("snippet")
    private VideoSnippet snippet;

    // --- We are adding back 'contentDetails' to get the videoId ---
    @SerializedName("contentDetails")
    private VideoContentDetails contentDetails;

    // --- Helper methods ---

    public String getTitle() {
        if (snippet != null) {
            return snippet.title;
        }
        return "No Title";
    }

    public String getChannelTitle() {
        if (snippet != null) {
            return snippet.channelTitle;
        }
        return "Unknown Channel";
    }

    public String getUrlToImage() {
        if (snippet != null && snippet.thumbnails != null && snippet.thumbnails.maxRes != null) {
            return snippet.thumbnails.maxRes.url;
        }
        if (snippet != null && snippet.thumbnails != null && snippet.thumbnails.high != null) {
            return snippet.thumbnails.high.url;
        }
        return null;
    }

    // --- The videoId now comes from 'contentDetails' ---
    public String getVideoId() {
        if (contentDetails != null) {
            return contentDetails.videoId;
        }
        return null;
    }

    // --- Nested classes to match the 'playlistItems' structure ---

    private static class VideoSnippet {
        @SerializedName("title")
        public String title;

        @SerializedName("channelTitle")
        public String channelTitle;

        @SerializedName("thumbnails")
        public VideoThumbnails thumbnails;
    }

    private static class VideoThumbnails {
        @SerializedName("high")
        public VideoThumbnail high;

        @SerializedName("maxres")
        public VideoThumbnail maxRes;
    }

    private static class VideoThumbnail {
        @SerializedName("url")
        public String url;
    }

    // --- This class is required by 'playlistItems' ---
    private static class VideoContentDetails {
        @SerializedName("videoId")
        public String videoId;
    }
}