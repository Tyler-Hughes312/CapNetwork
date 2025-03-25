package com.capnetwork.tasks;

import java.time.LocalDate;

public class ConsultingTask extends AbstractTask {
    private String company;
    private String position;
    private String caseType;
    private String notes;

    public ConsultingTask(String company, String position, String caseType, String notes, LocalDate dueDate, Priority priority) {
        super(company + " - " + position, notes, dueDate, priority);
        this.company = company;
        this.position = position;
        this.caseType = caseType;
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

    public String getCaseType() {
        return caseType;
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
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
        return "Consulting Task";
    }
} 