package com.capnetwork.tasks;

import java.util.Date;
import java.util.UUID;

public abstract class Task {
    public enum TaskStatus {
        NOT_STARTED("Not Started"),
        IN_PROGRESS("In Progress"),
        COMPLETED("Completed");

        private final String displayName;

        TaskStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum TaskPriority {
        LOW("Low"),
        MEDIUM("Medium"),
        HIGH("High");

        private final String displayName;

        TaskPriority(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    protected final UUID id;
    protected String title;
    protected String description;
    protected Date dueDate;
    protected TaskStatus status;
    protected TaskPriority priority;
    protected final Date createdAt;
    protected Date updatedAt;

    public Task(String title, String description, Date dueDate, TaskPriority priority) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.status = TaskStatus.NOT_STARTED;
        this.priority = priority;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Date getDueDate() {
        return new Date(dueDate.getTime());
    }

    public TaskStatus getStatus() {
        return status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public Date getCreatedAt() {
        return new Date(createdAt.getTime());
    }

    public Date getUpdatedAt() {
        return new Date(updatedAt.getTime());
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
        updateTimestamp();
    }

    public void setDescription(String description) {
        this.description = description;
        updateTimestamp();
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = new Date(dueDate.getTime());
        updateTimestamp();
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
        updateTimestamp();
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
        updateTimestamp();
    }

    protected void updateTimestamp() {
        this.updatedAt = new Date();
    }

    public abstract String getTaskType();
} 