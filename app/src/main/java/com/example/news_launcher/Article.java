package com.example.news_launcher;

import java.io.Serializable;

public class Article implements Serializable {
    private String title;
    private String description;
    private String content;
    private String image;
    private String url;
    private Source source;

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getContent() {
        return content;
    }

    public String getImage() {
        return image;
    }

    public String getUrl() {
        return url;
    }

    public Source getSource() {
        return source;
    }
}
