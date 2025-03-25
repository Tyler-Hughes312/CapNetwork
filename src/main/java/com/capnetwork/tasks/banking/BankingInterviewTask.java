package com.capnetwork.tasks.banking;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BankingInterviewTask extends AbstractTask {
    private String company;
    private String position;
    private String division;
    private String interviewType; // e.g., "Technical", "Behavioral", "Superday"
    private String location;
    private List<String> interviewers;
    private List<String> technicalTopics; // e.g., "DCF", "LBO", "Accounting", "Market Knowledge"
    private String dresscode;

    public BankingInterviewTask(String title, String description, LocalDate dueDate,
                              String company, String position, String division,
                              String interviewType, String location,
                              String dresscode, Task.Priority priority) {
        super(title, description, dueDate, priority);
        this.company = company;
        this.position = position;
        this.division = division;
        this.interviewType = interviewType;
        this.location = location;
        this.dresscode = dresscode;
        this.interviewers = new ArrayList<>();
        this.technicalTopics = new ArrayList<>();
    }

    // Getters
    public String getCompany() { return company; }
    public String getPosition() { return position; }
    public String getDivision() { return division; }
    public String getInterviewType() { return interviewType; }
    public String getLocation() { return location; }
    public String getDresscode() { return dresscode; }
    public List<String> getInterviewers() { return new ArrayList<>(interviewers); }
    public List<String> getTechnicalTopics() { return new ArrayList<>(technicalTopics); }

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

    public void setInterviewType(String interviewType) {
        this.interviewType = interviewType;
        updateTimestamp();
    }

    public void setLocation(String location) {
        this.location = location;
        updateTimestamp();
    }

    public void setDresscode(String dresscode) {
        this.dresscode = dresscode;
        updateTimestamp();
    }

    public void addInterviewer(String interviewer) {
        this.interviewers.add(interviewer);
        updateTimestamp();
    }

    public void removeInterviewer(String interviewer) {
        this.interviewers.remove(interviewer);
        updateTimestamp();
    }

    public void addTechnicalTopic(String topic) {
        this.technicalTopics.add(topic);
        updateTimestamp();
    }

    public void removeTechnicalTopic(String topic) {
        this.technicalTopics.remove(topic);
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Banking Interview Task";
    }
} 