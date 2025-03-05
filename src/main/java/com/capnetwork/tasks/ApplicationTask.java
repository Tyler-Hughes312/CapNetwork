package com.capnetwork.tasks;

import java.util.Date;

public class ApplicationTask extends Task {
    private String company;
    private String position;
    private String location;
    private String applicationUrl;
    private String applicationStatus;
    private String notes;

    public ApplicationTask(String title, String description, Date dueDate, String company, String position, String location, String applicationUrl, TaskPriority priority) {
        super(title, description, dueDate, priority);
        this.company = company;
        this.position = position;
        this.location = location;
        this.applicationUrl = applicationUrl;
        this.applicationStatus = "Not Submitted";
        this.notes = "";
    }

    // Getters
    public String getCompany() {
        return company;
    }

    public String getPosition() {
        return position;
    }

    public String getLocation() {
        return location;
    }

    public String getApplicationUrl() {
        return applicationUrl;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public String getNotes() {
        return notes;
    }

    // Setters
    public void setCompany(String company) {
        this.company = company;
        updateTimestamp();
    }

    public void setPosition(String position) {
        this.position = position;
        updateTimestamp();
    }

    public void setLocation(String location) {
        this.location = location;
        updateTimestamp();
    }

    public void setApplicationUrl(String applicationUrl) {
        this.applicationUrl = applicationUrl;
        updateTimestamp();
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
        updateTimestamp();
    }

    public void setNotes(String notes) {
        this.notes = notes;
        updateTimestamp();
    }

    public void appendNote(String note) {
        this.notes = this.notes.isEmpty() ? note : this.notes + "\n" + note;
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Application Task";
    }

    @Override
    public String toString() {
        return String.format("Application Task: %s - %s at %s", getTitle(), position, company);
    }
} 