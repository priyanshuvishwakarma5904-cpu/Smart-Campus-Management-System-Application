package com.example.collegefaculty;

public class BookModel {
    private String id;
    private String name;
    private String info;
    private String imageUrl;
    private String category;
    private boolean available;
    private long timestamp;

    public BookModel() {
    }

    public BookModel(String id, String name, String info, String imageUrl, String category, boolean available, long timestamp) {
        this.id = id;
        this.name = name;
        this.info = info;
        this.imageUrl = imageUrl;
        this.category = category;
        this.available = available;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
