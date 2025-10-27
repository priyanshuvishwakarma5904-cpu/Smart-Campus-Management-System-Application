package com.example.collegefaculty;

public class ResultModel {
    String id;
    String title;
    String description;
    String url;
    long timestamp;

    public ResultModel() {}

    public ResultModel(String id, String title, String description, String url, long timestamp) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.url = url;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
