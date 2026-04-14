package com.example.modernnewsapp.api;

import com.example.modernnewsapp.models.NewsResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query; // Make sure this import is here

public interface NewsApiService {

    // GNews uses the "top-headlines" endpoint
    @GET("top-headlines")
    Call<NewsResponse> getNews(
            @Query("token") String apiKey,
            @Query("country") String country,
            @Query("topic") String topic,
            @Query("lang") String lang, // <-- THIS IS THE FIX (removed the underscore)
            @Query("page") int page,
            @Query("max") int max
    );
}