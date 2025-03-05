package com.capnetwork.tasks;

import java.util.Date;

public class InterviewTask extends Task {
    private String company;
    private String position;
    private String location;
    private String interviewType;
    private String interviewer;
    private String dressCode;

    public InterviewTask(String title, String description, Date dueDate, String company, String position, String location, String interviewType, String interviewer, String dressCode, TaskPriority priority) {
        super(title, description, dueDate, priority);
        this.company = company;
        this.position = position;
        this.location = location;
        this.interviewType = interviewType;
        this.interviewer = interviewer;
        this.dressCode = dressCode;
    }

    public String getCompany() {
        return company;
    }

    public String getPosition() {
        return position;
    }

    public String getLocation() {
        return location;
    }

    public String getInterviewType() {
        return interviewType;
    }

    public String getInterviewer() {
        return interviewer;
    }

    public String getDressCode() {
        return dressCode;
    }

    @Override
    public String getTaskType() {
        return "Interview Task";
    }

    @Override
    public String toString() {
        return String.format("Interview Task: %s - %s at %s (%s)", getTitle(), position, company, interviewType);
    }
} 