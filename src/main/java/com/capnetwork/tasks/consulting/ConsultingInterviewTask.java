package com.capnetwork.tasks.consulting;

import com.capnetwork.tasks.Task;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ConsultingInterviewTask extends Task {
    private String company;
    private String position;
    private String practiceArea;
    private String interviewType; // e.g., "Case", "Behavioral", "Written Case", "Group Case"
    private String location;
    private List<String> interviewers;
    private List<String> caseTopics; // e.g., "Market Entry", "Profitability", "M&A", "Growth Strategy"
    private String dresscode;
    private boolean isPresentationRequired;
    private String caseFormat; // e.g., "Candidate-led", "Interviewer-led", "Written"

    public ConsultingInterviewTask(String title, String description, Date dueDate,
                                 String company, String position, String practiceArea,
                                 String interviewType, String location,
                                 String dresscode, String caseFormat,
                                 boolean isPresentationRequired,
                                 TaskPriority priority) {
        super(title, description, dueDate, priority);
        this.company = company;
        this.position = position;
        this.practiceArea = practiceArea;
        this.interviewType = interviewType;
        this.location = location;
        this.dresscode = dresscode;
        this.caseFormat = caseFormat;
        this.isPresentationRequired = isPresentationRequired;
        this.interviewers = new ArrayList<>();
        this.caseTopics = new ArrayList<>();
    }

    // Getters
    public String getCompany() { return company; }
    public String getPosition() { return position; }
    public String getPracticeArea() { return practiceArea; }
    public String getInterviewType() { return interviewType; }
    public String getLocation() { return location; }
    public String getDresscode() { return dresscode; }
    public String getCaseFormat() { return caseFormat; }
    public boolean getIsPresentationRequired() { return isPresentationRequired; }
    public List<String> getInterviewers() { return new ArrayList<>(interviewers); }
    public List<String> getCaseTopics() { return new ArrayList<>(caseTopics); }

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

    public void setCaseFormat(String caseFormat) {
        this.caseFormat = caseFormat;
        updateTimestamp();
    }

    public void setIsPresentationRequired(boolean isPresentationRequired) {
        this.isPresentationRequired = isPresentationRequired;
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

    public void addCaseTopic(String topic) {
        this.caseTopics.add(topic);
        updateTimestamp();
    }

    public void removeCaseTopic(String topic) {
        this.caseTopics.remove(topic);
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Consulting Interview Task";
    }
} 