package com.capnetwork.firms;

import java.util.Date;

public class JobListing {
    private String title;
    private String company;
    private String location;
    private String description;
    private String applicationUrl;
    private String deadline;
    private String positionType;
    private String division;
    private String source; // LinkedIn, Company Website, etc.
    private Date postDate;
    private boolean isActive;

    public JobListing(String title, String company, String location, String description,
                     String applicationUrl, String deadline, String positionType,
                     String division, String source, Date postDate, boolean isActive) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.description = description;
        this.applicationUrl = applicationUrl;
        this.deadline = deadline;
        this.positionType = positionType;
        this.division = division;
        this.source = source;
        this.postDate = postDate;
        this.isActive = isActive;
    }
    
    // Constructor for search results
    public JobListing(String title, String applicationUrl, String description) {
        this.title = title;
        this.applicationUrl = applicationUrl;
        this.description = description;
        this.source = "Google Search";
        this.isActive = true;
        this.postDate = new Date(); // Current date
    }

    public JobListing(String title, String company, String location, String description, 
                     String applicationUrl, String deadline, String source) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.description = description;
        this.applicationUrl = applicationUrl;
        this.deadline = deadline;
        this.source = source;
        this.division = "Not specified";
        this.positionType = "Not specified";
    }

    // Getters
    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getApplicationUrl() { return applicationUrl; }
    public String getDeadline() { return deadline; }
    public String getPositionType() { return positionType; }
    public String getDivision() { return division; }
    public String getSource() { return source; }
    public Date getPostDate() { return postDate; }
    public boolean isActive() { return isActive; }

    // Setters
    public void setTitle(String title) { this.title = title; }
    public void setCompany(String company) { this.company = company; }
    public void setLocation(String location) { this.location = location; }
    public void setDescription(String description) { this.description = description; }
    public void setApplicationUrl(String applicationUrl) { this.applicationUrl = applicationUrl; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public void setPositionType(String positionType) { this.positionType = positionType; }
    public void setDivision(String division) { this.division = division; }
    public void setSource(String source) { this.source = source; }
    public void setPostDate(Date postDate) { this.postDate = postDate; }
    public void setActive(boolean active) { isActive = active; }
} 