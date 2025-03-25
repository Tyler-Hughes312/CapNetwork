package com.capnetwork.tasks.banking;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;

public class BankingApplicationTask extends AbstractTask {
    private String company;
    private String position;
    private String division; // e.g., "Investment Banking", "Sales & Trading", "Research"
    private String applicationUrl;
    private String location;
    private String bankingFocus; // e.g., "M&A", "ECM", "DCM", "Industry Coverage"
    private boolean needsCoverLetter;

    public BankingApplicationTask(String title, String description, LocalDate dueDate,
                               String company, String position, String division,
                               String applicationUrl, String location,
                               String bankingFocus, boolean needsCoverLetter,
                               Task.Priority priority) {
        super(title, description, dueDate, priority);
        this.company = company;
        this.position = position;
        this.division = division;
        this.applicationUrl = applicationUrl;
        this.location = location;
        this.bankingFocus = bankingFocus;
        this.needsCoverLetter = needsCoverLetter;
    }

    // Getters
    public String getCompany() { return company; }
    public String getPosition() { return position; }
    public String getDivision() { return division; }
    public String getApplicationUrl() { return applicationUrl; }
    public String getLocation() { return location; }
    public String getBankingFocus() { return bankingFocus; }
    public boolean getNeedsCoverLetter() { return needsCoverLetter; }

    // Setters
    public void setCompany(String company) {
        this.company = company;
        updateTimestamp();
    }

    public void setPosition(String position) {
        this.position = position;
        updateTimestamp();
    }

    public void setDivision(String division) {
        this.division = division;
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

    public void setBankingFocus(String bankingFocus) {
        this.bankingFocus = bankingFocus;
        updateTimestamp();
    }

    public void setNeedsCoverLetter(boolean needsCoverLetter) {
        this.needsCoverLetter = needsCoverLetter;
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Banking Application Task";
    }
} 