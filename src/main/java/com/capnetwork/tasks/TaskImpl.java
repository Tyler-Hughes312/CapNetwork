package com.capnetwork.tasks;

import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

public abstract class TaskImpl implements Task {
    protected final UUID id;
    protected String title;
    protected String description;
    protected LocalDate dueDate;
    protected Status status;
    protected Priority priority;
    protected final Date createdAt;
    protected Date updatedAt;

    protected TaskImpl(String title, String description, LocalDate dueDate, Priority priority) {
        this.id = UUID.randomUUID();
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.status = Status.NOT_STARTED;
        this.priority = priority;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    @Override
    public String getId() {
        return id.toString();
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public LocalDate getDueDate() {
        return dueDate;
    }

    @Override
    public Status getStatus() {
        return status;
    }

    @Override
    public Priority getPriority() {
        return priority;
    }

    public Date getCreatedAt() {
        return new Date(createdAt.getTime());
    }

    public Date getUpdatedAt() {
        return new Date(updatedAt.getTime());
    }

    public void setTitle(String title) {
        this.title = title;
        updateTimestamp();
    }

    public void setDescription(String description) {
        this.description = description;
        updateTimestamp();
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
        updateTimestamp();
    }

    public void setStatus(Status status) {
        this.status = status;
        updateTimestamp();
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
        updateTimestamp();
    }

    protected void updateTimestamp() {
        this.updatedAt = new Date();
    }

    @Override
    public abstract String getTaskType();

    @Override
    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    @Override
    public void setCompleted(boolean completed) {
        this.status = completed ? Status.COMPLETED : Status.NOT_STARTED;
        updateTimestamp();
    }
} 