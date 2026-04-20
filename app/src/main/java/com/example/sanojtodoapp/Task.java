package com.example.sanojtodoapp;

public class Task {
    private int id;
    private String title;
    private String description;
    private String priority;   // "High", "Medium", "Low"
    private String category;   // "Work", "Personal", "Shopping", "Other"
    private boolean isCompleted;
    private String dateCreated;

    public Task() {}

    public Task(String title, String description, String priority,
                String category, boolean isCompleted, String dateCreated) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.isCompleted = isCompleted;
        this.dateCreated = dateCreated;
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getCategory() { return category; }
    public boolean isCompleted() { return isCompleted; }
    public String getDateCreated() { return dateCreated; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setCategory(String category) { this.category = category; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
    public void setDateCreated(String dateCreated) { this.dateCreated = dateCreated; }
}