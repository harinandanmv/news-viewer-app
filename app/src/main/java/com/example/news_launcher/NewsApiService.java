package com.example.news_launcher;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface NewsApiService {
    @GET("top-headlines")
    Call<NewsResponse> getTopHeadlines(
            @Query("category") String category,
            @Query("lang") String lang,
            @Query("country") String country,
            @Query("max") int max,
            @Query("token") String token
    );
}
