package com.capnetwork.tasks.consulting;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultingApplicationTask extends AbstractTask {
    private String company;
    private String position;
    private String practiceArea; // e.g., "Strategy", "Operations", "Digital"
    private String applicationUrl;
    private String location;
    private List<String> casePreferences; // Preferred case interview types
    private boolean needsCoverLetter;
    private boolean needsWritingSample;

    public ConsultingApplicationTask(String title, String description, LocalDate dueDate,
                                   String company, String position, String practiceArea,
                                   String applicationUrl, String location,
                                   boolean needsCoverLetter, boolean needsWritingSample,
                                   Task.Priority priority) {
        super(title, description, dueDate, priority);
        this.company = company;
        this.position = position;
        this.practiceArea = practiceArea;
        this.applicationUrl = applicationUrl;
        this.location = location;
        this.needsCoverLetter = needsCoverLetter;
        this.needsWritingSample = needsWritingSample;
        this.casePreferences = new ArrayList<>();
    }

    // Getters
    public String getCompany() { return company; }
    public String getPosition() { return position; }
    public String getPracticeArea() { return practiceArea; }
    public String getApplicationUrl() { return applicationUrl; }
    public String getLocation() { return location; }
    public boolean getNeedsCoverLetter() { return needsCoverLetter; }
    public boolean getNeedsWritingSample() { return needsWritingSample; }
    public List<String> getCasePreferences() { return new ArrayList<>(casePreferences); }

    // Setters
    public void setCompany(String company) {
        this.company = company;
        updateTimestamp();
    }

    public void setPosition(String position) {
        this.position = position;
        updateTimestamp();
    }

    public void setPracticeArea(String practiceArea) {
        this.practiceArea = practiceArea;
        updateTimestamp();
    }

    public void setApplicationUrl(String applicationUrl) {
        this.applicationUrl = applicationUrl;
        updateTimestamp();
    }

    public void setLocation(String location) {
        this.location = location;
        updateTimestamp();
    }

    public void setNeedsCoverLetter(boolean needsCoverLetter) {
        this.needsCoverLetter = needsCoverLetter;
        updateTimestamp();
    }

    public void setNeedsWritingSample(boolean needsWritingSample) {
        this.needsWritingSample = needsWritingSample;
        updateTimestamp();
    }

    public void addCasePreference(String caseType) {
        this.casePreferences.add(caseType);
        updateTimestamp();
    }

    public void removeCasePreference(String caseType) {
        this.casePreferences.remove(caseType);
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Consulting Application Task";
    }
} 