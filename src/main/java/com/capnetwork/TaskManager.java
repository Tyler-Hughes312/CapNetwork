package com.capnetwork;

import com.capnetwork.tasks.*;
import com.capnetwork.tasks.banking.*;
import com.capnetwork.tasks.consulting.*;
import java.util.*;

public class TaskManager {
    private List<Task> tasks;

    public TaskManager() {
        this.tasks = new ArrayList<>();
    }

    public void addTask(Task task) {
        tasks.add(task);
    }

    public void addEmailTask(String title, String description, Date dueDate,
                           String recipient, String subject, String emailContent,
                           Task.TaskPriority priority) {
        tasks.add(new EmailTask(title, description, dueDate, recipient, subject, emailContent, priority));
    }

    public void addApplicationTask(String title, String description, Date dueDate,
                                 String company, String position, String location,
                                 String applicationUrl, Task.TaskPriority priority) {
        tasks.add(new ApplicationTask(title, description, dueDate, company, position, location, applicationUrl, priority));
    }

    public void addInterviewTask(String title, String description, Date dueDate,
                               String company, String position, String location,
                               String interviewType, String interviewer, String dressCode,
                               Task.TaskPriority priority) {
        tasks.add(new InterviewTask(title, description, dueDate, company, position, location, interviewType, interviewer, dressCode, priority));
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getTasksByType(String taskType) {
        return tasks.stream()
                   .filter(task -> task.getTaskType().equals(taskType))
                   .collect(java.util.stream.Collectors.toList());
    }

    public Optional<Task> getTaskById(UUID id) {
        return tasks.stream()
                   .filter(task -> task.getId().equals(id))
                   .findFirst();
    }

    public void removeTask(UUID id) {
        tasks.removeIf(task -> task.getId().equals(id));
    }
} 