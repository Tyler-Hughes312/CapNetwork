package com.capnetwork.tasks;

import java.time.LocalDate;

public class ApplicationTask extends AbstractTask {
    private String company;
    private String position;
    private String location;
    private String applicationUrl;
    private String applicationStatus;
    private String notes;

    public ApplicationTask(String company, String position, String location, String applicationUrl, String notes, LocalDate dueDate, Priority priority) {
        super(company + " - " + position, notes, dueDate, priority);
        this.company = company;
        this.position = position;
        this.location = location;
        this.applicationUrl = applicationUrl;
        this.applicationStatus = "Not Started";
        this.notes = notes;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
        setTitle(company + " - " + position);
        updateTimestamp();
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
        setTitle(company + " - " + position);
        updateTimestamp();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
        updateTimestamp();
    }

    public String getApplicationUrl() {
        return applicationUrl;
    }

    public void setApplicationUrl(String applicationUrl) {
        this.applicationUrl = applicationUrl;
        updateTimestamp();
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
        updateTimestamp();
    }

    @Override
    public String getDescription() {
        return notes;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
        setDescription(notes);
        updateTimestamp();
    }

    public void appendNote(String note) {
        this.notes = this.notes.isEmpty() ? note : this.notes + "\n" + note;
        setDescription(this.notes);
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