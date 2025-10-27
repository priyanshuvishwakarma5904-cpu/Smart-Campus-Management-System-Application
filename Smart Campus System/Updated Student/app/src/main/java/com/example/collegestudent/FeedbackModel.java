package com.example.collegestudent;

public class FeedbackModel {
    private String id, title, description;
    private float rating;
    private long timestamp;

    public FeedbackModel() {}

    public FeedbackModel(String id, String title, String description, float rating, long timestamp) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.rating = rating;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}

