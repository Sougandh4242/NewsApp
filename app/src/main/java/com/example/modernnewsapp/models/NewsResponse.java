package com.example.modernnewsapp.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class NewsResponse {

    // GNews calls its list "articles"
    @SerializedName("articles")
    private List<NewsArticle> articles;

    public List<NewsArticle> getArticles() {
        return articles;
    }
}