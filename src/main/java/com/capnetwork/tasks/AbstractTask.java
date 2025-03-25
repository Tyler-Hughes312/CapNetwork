package com.capnetwork.tasks;

import java.time.LocalDate;
import java.util.UUID;

public abstract class AbstractTask extends TaskImpl {
    private final String id;
    private final String title;
    private final String description;
    private final LocalDate dueDate;
    private final Priority priority;
    private Status status;

    protected AbstractTask(String title, String description, LocalDate dueDate, Priority priority) {
        super(title, description, dueDate, priority);
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = Status.NOT_STARTED;
    }

    @Override
    public String getId() {
        return id;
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
    public Priority getPriority() {
        return priority;
    }

    @Override
    public Status getStatus() {
        return status;
    }

    @Override
    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    @Override
    public void setCompleted(boolean completed) {
        this.status = completed ? Status.COMPLETED : Status.NOT_STARTED;
    }

    @Override
    public abstract String getTaskType();
} 