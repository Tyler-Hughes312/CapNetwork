package com.capnetwork.tasks;

import java.time.LocalDate;

public class BasicTask extends AbstractTask {
    private String notes;

    public BasicTask(String title, String notes, LocalDate dueDate, Priority priority) {
        super(title, notes, dueDate, priority);
        this.notes = notes;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String getTaskType() {
        return "Basic Task";
    }
} 