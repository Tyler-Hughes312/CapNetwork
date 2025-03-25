package com.capnetwork.ui;

import com.capnetwork.tasks.Task;
import com.capnetwork.tasks.BasicTask;
import com.capnetwork.tasks.BankingTask;
import com.capnetwork.tasks.ConsultingTask;
import com.capnetwork.tasks.EmailTask;
import com.capnetwork.tasks.ApplicationTask;
import com.capnetwork.tasks.InterviewTask;
import com.capnetwork.tasks.EmailTask.EmailCategory;
import java.time.LocalDate;
import java.util.*;
import java.util.prefs.Preferences;
import java.util.stream.Collectors;

public class TaskManager {
    private static final String PREF_NODE = "com.capnetwork.tasks";
    private List<Task> tasks;
    private static TaskManager instance;
    private List<Runnable> taskChangeListeners = new ArrayList<>();
    private Map<String, String> userProfile;
    private Preferences prefs;

    public TaskManager() {
        this.tasks = new ArrayList<>();
        userProfile = new HashMap<>();
        taskChangeListeners = new ArrayList<>();
        prefs = Preferences.userRoot().node(PREF_NODE);
        loadTasks();
    }

    public static TaskManager getInstance() {
        if (instance == null) {
            instance = new TaskManager();
        }
        return instance;
    }

    public void addTaskChangeListener(Runnable listener) {
        taskChangeListeners.add(listener);
    }

    public void removeTaskChangeListener(Runnable listener) {
        taskChangeListeners.remove(listener);
    }

    private void notifyTaskChange() {
        for (Runnable listener : taskChangeListeners) {
            listener.run();
        }
    }

    public void addTask(Task task) {
        tasks.add(task);
        saveTasks();
        notifyTaskChange();
    }

    public void updateUserProfile(Map<String, String> profile) {
        this.userProfile = new HashMap<>(profile);
    }

    public Map<String, String> getUserProfile() {
        return new HashMap<>(userProfile);
    }

    public void addEmailTask(String recipient, String subject, String emailContent,
                           LocalDate dueDate, Task.Priority priority, EmailCategory category) {
        if (userProfile != null) {
            String signature = String.format("\n\nBest regards,\n%s\n%s\n%s",
                userProfile.get("name"),
                userProfile.get("educationLevel") + " in " + userProfile.get("major"),
                userProfile.get("email"));
            emailContent += signature;
        }
        tasks.add(new EmailTask(recipient, subject, emailContent, dueDate, priority, category));
        notifyTaskChange();
    }

    public void addApplicationTask(String company, String position, String location,
                                 String applicationUrl, String notes, LocalDate dueDate,
                                 Task.Priority priority) {
        tasks.add(new ApplicationTask(company, position, location, applicationUrl, notes, dueDate, priority));
    }

    public void addInterviewTask(String company, String position, String location,
                               String interviewType, List<String> interviewers, String notes,
                               LocalDate dueDate, Task.Priority priority) {
        tasks.add(new InterviewTask(company, position, location, interviewType, interviewers, notes, dueDate, priority));
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getTasksByType(Class<? extends Task> type) {
        return tasks.stream()
            .filter(type::isInstance)
            .collect(Collectors.toList());
    }

    public List<Task> getTasksByType(String filter) {
        switch (filter) {
            case "All Tasks":
                return getAllTasks();
            case "Pending Tasks":
                return tasks.stream()
                    .filter(task -> !task.isCompleted())
                    .collect(Collectors.toList());
            case "Completed Tasks":
                return tasks.stream()
                    .filter(Task::isCompleted)
                    .collect(Collectors.toList());
            case "Email Tasks":
                return getTasksByType(EmailTask.class);
            case "Application Tasks":
                return getTasksByType(ApplicationTask.class);
            case "Interview Tasks":
                return getTasksByType(InterviewTask.class);
            case "Banking Tasks":
                return getTasksByType(BankingTask.class);
            case "Consulting Tasks":
                return getTasksByType(ConsultingTask.class);
            default:
                return getAllTasks();
        }
    }

    public Optional<Task> getTaskById(String id) {
        return tasks.stream()
                   .filter(task -> task.getId().equals(id))
                   .findFirst();
    }

    public void removeTask(Task task) {
        tasks.remove(task);
        saveTasks();
        notifyTaskChange();
    }

    public void removeTask(String taskId) {
        tasks.removeIf(task -> task.getId().equals(taskId));
        saveTasks();
        notifyTaskChange();
    }

    public List<Task> getTasksForDate(LocalDate date) {
        return tasks.stream()
            .filter(task -> task.getDueDate().equals(date))
            .collect(Collectors.toList());
    }

    private void saveTasks() {
        // Save task data to preferences
        // This is a simplified version - in a real app, you'd want to serialize the tasks
        prefs.putInt("taskCount", tasks.size());
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            String prefix = "task." + i + ".";
            prefs.put(prefix + "type", task.getClass().getSimpleName());
            prefs.put(prefix + "title", task.getTitle());
            prefs.put(prefix + "description", task.getDescription());
            prefs.put(prefix + "dueDate", task.getDueDate().toString());
            prefs.put(prefix + "priority", task.getPriority().name());
            prefs.putBoolean(prefix + "completed", task.isCompleted());
            
            // Save additional fields for EmailTask
            if (task instanceof EmailTask) {
                EmailTask emailTask = (EmailTask) task;
                prefs.put(prefix + "recipient", emailTask.getRecipient());
                prefs.put(prefix + "subject", emailTask.getSubject());
                prefs.put(prefix + "content", emailTask.getContent());
                prefs.put(prefix + "category", emailTask.getCategory().name());
            }
            // Save additional fields for BankingTask
            else if (task instanceof BankingTask) {
                BankingTask bankingTask = (BankingTask) task;
                prefs.put(prefix + "company", bankingTask.getCompany());
                prefs.put(prefix + "position", bankingTask.getPosition());
                prefs.put(prefix + "modelType", bankingTask.getModelType());
                prefs.put(prefix + "notes", bankingTask.getNotes());
            }
            // Save additional fields for ConsultingTask
            else if (task instanceof ConsultingTask) {
                ConsultingTask consultingTask = (ConsultingTask) task;
                prefs.put(prefix + "company", consultingTask.getCompany());
                prefs.put(prefix + "position", consultingTask.getPosition());
                prefs.put(prefix + "caseType", consultingTask.getCaseType());
                prefs.put(prefix + "notes", consultingTask.getNotes());
            }
            // Save additional fields for ApplicationTask
            else if (task instanceof ApplicationTask) {
                ApplicationTask applicationTask = (ApplicationTask) task;
                prefs.put(prefix + "company", applicationTask.getCompany());
                prefs.put(prefix + "position", applicationTask.getPosition());
                prefs.put(prefix + "location", applicationTask.getLocation());
                prefs.put(prefix + "applicationUrl", applicationTask.getApplicationUrl());
                prefs.put(prefix + "notes", applicationTask.getNotes());
                prefs.put(prefix + "applicationStatus", applicationTask.getApplicationStatus());
            }
            // Save additional fields for InterviewTask
            else if (task instanceof InterviewTask) {
                InterviewTask interviewTask = (InterviewTask) task;
                prefs.put(prefix + "company", interviewTask.getCompany());
                prefs.put(prefix + "position", interviewTask.getPosition());
                prefs.put(prefix + "location", interviewTask.getLocation());
                prefs.put(prefix + "interviewType", interviewTask.getInterviewType());
                prefs.put(prefix + "notes", interviewTask.getNotes());
                // Save interviewers as a comma-separated list
                prefs.put(prefix + "interviewers", String.join(",", interviewTask.getInterviewers()));
            }
        }
    }

    private void loadTasks() {
        // Load task data from preferences
        // This is a simplified version - in a real app, you'd want to deserialize the tasks
        int taskCount = prefs.getInt("taskCount", 0);
        for (int i = 0; i < taskCount; i++) {
            String prefix = "task." + i + ".";
            String type = prefs.get(prefix + "type", "");
            String title = prefs.get(prefix + "title", "");
            String description = prefs.get(prefix + "description", "");
            LocalDate dueDate = LocalDate.parse(prefs.get(prefix + "dueDate", LocalDate.now().toString()));
            Task.Priority priority = Task.Priority.valueOf(prefs.get(prefix + "priority", Task.Priority.MEDIUM.name()));
            boolean completed = prefs.getBoolean(prefix + "completed", false);
            
            Task task = createTask(type, title, description, dueDate, priority, prefix);
            if (task != null) {
                task.setCompleted(completed);
                tasks.add(task);
            }
        }
    }

    private Task createTask(String type, String title, String description, LocalDate dueDate, Task.Priority priority, String prefix) {
        switch (type) {
            case "BankingTask":
                String company = prefs.get(prefix + "company", "");
                String position = prefs.get(prefix + "position", "");
                String modelType = prefs.get(prefix + "modelType", "");
                String notes = prefs.get(prefix + "notes", description);
                return new BankingTask(company, position, modelType, notes, dueDate, priority);
            case "ConsultingTask":
                company = prefs.get(prefix + "company", "");
                position = prefs.get(prefix + "position", "");
                String caseType = prefs.get(prefix + "caseType", "");
                notes = prefs.get(prefix + "notes", description);
                return new ConsultingTask(company, position, caseType, notes, dueDate, priority);
            case "EmailTask":
                String recipient = prefs.get(prefix + "recipient", "");
                String subject = prefs.get(prefix + "subject", title);
                String content = prefs.get(prefix + "content", description);
                EmailTask.EmailCategory category = EmailTask.EmailCategory.valueOf(prefs.get(prefix + "category", EmailTask.EmailCategory.OTHER.name()));
                return new EmailTask(recipient, subject, content, dueDate, priority, category);
            case "ApplicationTask":
                company = prefs.get(prefix + "company", "");
                position = prefs.get(prefix + "position", "");
                String location = prefs.get(prefix + "location", "");
                String applicationUrl = prefs.get(prefix + "applicationUrl", "");
                notes = prefs.get(prefix + "notes", description);
                return new ApplicationTask(company, position, location, applicationUrl, notes, dueDate, priority);
            case "InterviewTask":
                company = prefs.get(prefix + "company", "");
                position = prefs.get(prefix + "position", "");
                location = prefs.get(prefix + "location", "");
                String interviewType = prefs.get(prefix + "interviewType", "");
                notes = prefs.get(prefix + "notes", description);
                List<String> interviewers = Arrays.asList(prefs.get(prefix + "interviewers", "").split(","));
                return new InterviewTask(company, position, location, interviewType, interviewers, notes, dueDate, priority);
            default:
                return new BasicTask(title, description, dueDate, priority);
        }
    }
} 