package com.capnetwork.tasks;

import java.time.LocalDate;

public class BankingTask extends AbstractTask {
    private String company;
    private String position;
    private String modelType;
    private String notes;

    public BankingTask(String company, String position, String modelType, String notes, LocalDate dueDate, Priority priority) {
        super(company + " - " + position, notes, dueDate, priority);
        this.company = company;
        this.position = position;
        this.modelType = modelType;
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

    public String getModelType() {
        return modelType;
    }

    public void setModelType(String modelType) {
        this.modelType = modelType;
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
        return "Banking Task";
    }
} 