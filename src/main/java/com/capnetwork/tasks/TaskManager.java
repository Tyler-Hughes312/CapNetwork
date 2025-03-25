package com.capnetwork.tasks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskManager {
    private final Map<String, Task> tasks;

    public TaskManager() {
        this.tasks = new HashMap<>();
    }

    public void addTask(Task task) {
        tasks.put(task.getId(), task);
    }

    public void removeTask(String taskId) {
        tasks.remove(taskId);
    }

    public Task getTask(String taskId) {
        return tasks.get(taskId);
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    public List<Task> getTasksByType(String filter) {
        List<Task> filteredTasks = new ArrayList<>();
        for (Task task : tasks.values()) {
            switch (filter) {
                case "Basic Tasks":
                    if (task instanceof BasicTask) filteredTasks.add(task);
                    break;
                case "Email Tasks":
                    if (task instanceof EmailTask) filteredTasks.add(task);
                    break;
                case "Application Tasks":
                    if (task instanceof ApplicationTask) filteredTasks.add(task);
                    break;
                case "Interview Tasks":
                    if (task instanceof InterviewTask) filteredTasks.add(task);
                    break;
                case "Banking Tasks":
                    if (task instanceof BankingTask) filteredTasks.add(task);
                    break;
                case "Consulting Tasks":
                    if (task instanceof ConsultingTask) filteredTasks.add(task);
                    break;
                case "Completed Tasks":
                    if (task.isCompleted()) filteredTasks.add(task);
                    break;
                case "Pending Tasks":
                    if (!task.isCompleted()) filteredTasks.add(task);
                    break;
                default:
                    filteredTasks.add(task);
            }
        }
        return filteredTasks;
    }
} 