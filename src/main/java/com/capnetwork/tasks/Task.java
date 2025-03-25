package com.capnetwork.tasks;

import java.time.LocalDate;

public interface Task {
    enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }

    enum Status {
        NOT_STARTED,
        IN_PROGRESS,
        COMPLETED
    }

    String getId();
    String getTitle();
    String getDescription();
    LocalDate getDueDate();
    Status getStatus();
    Priority getPriority();
    String getTaskType();
    boolean isCompleted();
    void setCompleted(boolean completed);
} 