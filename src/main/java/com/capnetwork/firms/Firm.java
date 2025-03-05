package com.capnetwork.firms;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public abstract class Firm {
    private String name;
    private String headquarters;
    private String website;
    private List<Deadline> deadlines;
    private List<String> locations;
    private List<JobListing> jobListings;

    public Firm(String name, String headquarters, String website) {
        this.name = name;
        this.headquarters = headquarters;
        this.website = website;
        this.deadlines = new ArrayList<>();
        this.locations = new ArrayList<>();
        this.jobListings = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getHeadquarters() {
        return headquarters;
    }

    public String getWebsite() {
        return website;
    }

    public List<Deadline> getDeadlines() {
        return new ArrayList<>(deadlines);
    }

    public void addDeadline(Deadline deadline) {
        deadlines.add(deadline);
    }

    public void removeDeadline(Deadline deadline) {
        deadlines.remove(deadline);
    }

    public List<String> getLocations() {
        return new ArrayList<>(locations);
    }

    public void addLocation(String location) {
        locations.add(location);
    }

    public List<JobListing> getJobListings() {
        return new ArrayList<>(jobListings);
    }

    public void updateJobListings(List<JobListing> newListings) {
        jobListings.clear();
        jobListings.addAll(newListings);
    }

    public abstract String getFirmType();
} 