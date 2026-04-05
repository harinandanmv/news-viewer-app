package com.example.news_launcher;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.ArrayList;
import java.util.List;

public class NewsViewModel extends AndroidViewModel {

    private final NewsRepository repository;
    private final MutableLiveData<List<Article>> articles = new MutableLiveData<>();
    private final MutableLiveData<List<Article>> savedArticles = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    
    private String currentCountry = "in"; 
    private String currentCategory = "general";

    public NewsViewModel(@NonNull Application application) {
        super(application);
        repository = new NewsRepository(application);
        loadSavedArticles();
    }

    public LiveData<List<Article>> getArticles() { return articles; }
    public LiveData<List<Article>> getSavedArticles() { return savedArticles; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }

    public void setCountry(String country) { this.currentCountry = country; }
    public String getCurrentCountry() { return currentCountry; }
    public void setCategory(String category) { this.currentCategory = category; }
    public String getCurrentCategory() { return currentCategory; }

    public void fetchNews(String apiKey, boolean forceRefresh) {
        isLoading.setValue(true);
        if (forceRefresh) {
            articles.setValue(new ArrayList<>()); // Clear list to show activity
        }
        
        repository.getNews(currentCountry, currentCategory, apiKey, forceRefresh, new NewsRepository.NewsCallback() {
            @Override
            public void onSuccess(List<Article> fetchedArticles) {
                isLoading.postValue(false);
                articles.postValue(fetchedArticles);
            }

            @Override
            public void onError(String message) {
                isLoading.postValue(false);
                errorMessage.postValue(message);
            }
        });
    }

    public void clearError() {
        errorMessage.setValue(null);
    }

    public void loadSavedArticles() {
        savedArticles.setValue(repository.getSavedArticles());
    }

    public boolean saveArticle(Article article) {
        boolean success = repository.saveArticle(article);
        if (success) loadSavedArticles();
        return success;
    }

    public void removeArticle(String url) {
        repository.removeArticle(url);
        loadSavedArticles();
    }
}
