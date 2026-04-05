package com.example.news_launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class NewsRepository {
    private static final String TAG = "NewsRepository";
    private static final String PREFS_NAME = "NewsPrefs";
    private static final String CACHE_KEY_PREFIX = "news_cache_";
    private static final String CACHE_TIME_KEY_PREFIX = "cache_time_";
    private static final String SAVED_ARTICLES_KEY = "saved_articles";
    private static final String REQUEST_COUNT_KEY = "request_count";
    private static final String LAST_REQUEST_DATE_KEY = "last_request_date";
    private static final int MAX_REQUESTS_PER_DAY = 100;

    private final SharedPreferences sharedPreferences;
    private final Gson gson;
    private final NewsApiService apiService;

    public NewsRepository(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://gnews.io/api/v4/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(NewsApiService.class);
    }

    public interface NewsCallback {
        void onSuccess(List<Article> articles);
        void onError(String message);
    }

    public void getNews(String country, String category, String apiKey, boolean forceRefresh, NewsCallback callback) {
        String cacheKey = country + "_" + category;
        
        if (!forceRefresh && isCacheValid(cacheKey)) {
            List<Article> cached = getCachedNews(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                callback.onSuccess(cached);
                return;
            }
        }

        int currentCount = sharedPreferences.getInt(REQUEST_COUNT_KEY, 0);
        if (!canMakeRequest()) {
            callback.onError("Daily limit reached (" + currentCount + "/" + MAX_REQUESTS_PER_DAY + ")");
            return;
        }

        apiService.getTopHeadlines(category, "en", country, 10, apiKey).enqueue(new Callback<NewsResponse>() {
            @Override
            public void onResponse(Call<NewsResponse> call, Response<NewsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Article> articles = response.body().getArticles();
                    saveToCache(cacheKey, articles);
                    incrementRequestCount();
                    callback.onSuccess(articles);
                } else {
                    String errorMsg = "API Error " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            Log.e(TAG, "Error Body: " + response.errorBody().string());
                        }
                    } catch (Exception e) {}
                    callback.onError(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<NewsResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    private boolean isCacheValid(String cacheKey) {
        long lastFetchTime = sharedPreferences.getLong(CACHE_TIME_KEY_PREFIX + cacheKey, 0);
        return (System.currentTimeMillis() - lastFetchTime) < 15 * 60 * 1000;
    }

    private List<Article> getCachedNews(String cacheKey) {
        String json = sharedPreferences.getString(CACHE_KEY_PREFIX + cacheKey, null);
        if (json == null) return null;
        Type type = new TypeToken<List<Article>>() {}.getType();
        return gson.fromJson(json, type);
    }

    private void saveToCache(String cacheKey, List<Article> articles) {
        sharedPreferences.edit()
                .putString(CACHE_KEY_PREFIX + cacheKey, gson.toJson(articles))
                .putLong(CACHE_TIME_KEY_PREFIX + cacheKey, System.currentTimeMillis())
                .apply();
    }

    private boolean canMakeRequest() {
        long lastDate = sharedPreferences.getLong(LAST_REQUEST_DATE_KEY, 0);
        long currentDate = System.currentTimeMillis() / (24 * 60 * 60 * 1000);

        if (currentDate > lastDate) {
            sharedPreferences.edit().putInt(REQUEST_COUNT_KEY, 0).putLong(LAST_REQUEST_DATE_KEY, currentDate).apply();
            return true;
        }

        return sharedPreferences.getInt(REQUEST_COUNT_KEY, 0) < MAX_REQUESTS_PER_DAY;
    }

    private void incrementRequestCount() {
        int count = sharedPreferences.getInt(REQUEST_COUNT_KEY, 0);
        sharedPreferences.edit().putInt(REQUEST_COUNT_KEY, count + 1).apply();
    }

    public List<Article> getSavedArticles() {
        String json = sharedPreferences.getString(SAVED_ARTICLES_KEY, "[]");
        return gson.fromJson(json, new TypeToken<ArrayList<Article>>() {}.getType());
    }

    public boolean saveArticle(Article article) {
        List<Article> saved = getSavedArticles();
        for (Article a : saved) if (a.getUrl().equals(article.getUrl())) return false;
        saved.add(article);
        sharedPreferences.edit().putString(SAVED_ARTICLES_KEY, gson.toJson(saved)).apply();
        return true;
    }

    public void removeArticle(String url) {
        List<Article> saved = getSavedArticles();
        saved.removeIf(a -> a.getUrl().equals(url));
        sharedPreferences.edit().putString(SAVED_ARTICLES_KEY, gson.toJson(saved)).apply();
    }
}
