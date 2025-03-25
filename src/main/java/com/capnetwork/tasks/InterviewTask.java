package com.capnetwork.tasks;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InterviewTask extends AbstractTask {
    private String company;
    private String position;
    private String location;
    private String interviewType;
    private List<String> interviewers;
    private String notes;

    public InterviewTask(String company, String position, String location, String interviewType, List<String> interviewers, String notes, LocalDate dueDate, Priority priority) {
        super(company + " - " + position + " Interview", notes, dueDate, priority);
        this.company = company;
        this.position = position;
        this.location = location;
        this.interviewType = interviewType;
        this.interviewers = new ArrayList<>(interviewers);
        this.notes = notes;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
        setTitle(company + " - " + position + " Interview");
        updateTimestamp();
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
        setTitle(company + " - " + position + " Interview");
        updateTimestamp();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
        updateTimestamp();
    }

    public String getInterviewType() {
        return interviewType;
    }

    public void setInterviewType(String interviewType) {
        this.interviewType = interviewType;
        updateTimestamp();
    }

    public List<String> getInterviewers() {
        return new ArrayList<>(interviewers);
    }

    public void setInterviewers(List<String> interviewers) {
        this.interviewers = new ArrayList<>(interviewers);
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

    @Override
    public String getTaskType() {
        return "Interview Task";
    }
} 