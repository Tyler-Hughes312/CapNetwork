package com.capnetwork.tasks;

import java.util.Date;

public class BasicTask extends Task {
    public BasicTask(String title, String description, Date dueDate, TaskPriority priority) {
        super(title, description, dueDate, priority);
    }

    @Override
    public String getTaskType() {
        return "Basic Task";
    }
} 