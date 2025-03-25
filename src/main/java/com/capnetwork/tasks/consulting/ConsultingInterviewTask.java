package com.capnetwork.tasks.consulting;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsultingInterviewTask extends AbstractTask {
    private String company;
    private String position;
    private String practiceArea;
    private String interviewType; // e.g., "Case", "Behavioral", "Written Case", "Group Case"
    private String location;
    private List<String> interviewers;
    private List<String> caseTopics; // e.g., "Market Entry", "Profitability", "M&A", "Growth Strategy"
    private String dresscode;
    private boolean presentationRequired;
    private String caseFormat; // e.g., "Candidate-led", "Interviewer-led", "Written"
    private String notes;

    public ConsultingInterviewTask(String company, String position, List<String> interviewers, List<String> caseTopics, String notes, LocalDate dueDate, Priority priority) {
        super(company + " - " + position + " Interview", notes, dueDate, priority);
        this.company = company;
        this.position = position;
        this.interviewers = new ArrayList<>(interviewers);
        this.caseTopics = new ArrayList<>(caseTopics);
        this.notes = notes;
        this.practiceArea = "";
        this.interviewType = "";
        this.location = "";
        this.dresscode = "";
        this.caseFormat = "";
        this.presentationRequired = false;
    }

    // Getters
    public String getCompany() {
        return company;
    }

    public String getPosition() {
        return position;
    }

    public String getPracticeArea() {
        return practiceArea;
    }

    public String getInterviewType() {
        return interviewType;
    }

    public String getLocation() {
        return location;
    }

    public String getDresscode() {
        return dresscode;
    }

    public String getCaseFormat() {
        return caseFormat;
    }

    public boolean isPresentationRequired() {
        return presentationRequired;
    }

    public List<String> getInterviewers() {
        return new ArrayList<>(interviewers);
    }

    public List<String> getCaseTopics() {
        return new ArrayList<>(caseTopics);
    }

    public String getNotes() {
        return notes;
    }

    // Setters
    public void setCompany(String company) {
        this.company = company;
        setTitle(company + " - " + position + " Interview");
        updateTimestamp();
    }

    public void setPosition(String position) {
        this.position = position;
        setTitle(company + " - " + position + " Interview");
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

    public void setPresentationRequired(boolean presentationRequired) {
        this.presentationRequired = presentationRequired;
        updateTimestamp();
    }

    public void setInterviewers(List<String> interviewers) {
        this.interviewers = new ArrayList<>(interviewers);
        updateTimestamp();
    }

    public void setCaseTopics(List<String> caseTopics) {
        this.caseTopics = new ArrayList<>(caseTopics);
        updateTimestamp();
    }

    public void setNotes(String notes) {
        this.notes = notes;
        setDescription(notes);
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Consulting Interview Task";
    }
} 