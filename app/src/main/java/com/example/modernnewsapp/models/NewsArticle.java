package com.example.modernnewsapp.models;

import com.google.gson.annotations.SerializedName;

public class NewsArticle {

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("url")
    private String url;

    @SerializedName("image")
    private String urlToImage;

    // GNews has a nested "source" object
    @SerializedName("source")
    private Source source;

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getUrl() { return url; }
    public String getUrlToImage() { return urlToImage; }

    // Helper method to get the source's name
    public String getSource() {
        if (source != null) {
            return source.getName();
        }
        return "Unknown Source";
    }

    // A private inner class to match GNews's JSON
    private static class Source {
        @SerializedName("name")
        private String name;

        public String getName() {
            return name;
        }
    }
}