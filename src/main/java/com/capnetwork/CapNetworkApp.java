package com.capnetwork;

import com.capnetwork.tasks.Task;
import com.capnetwork.tasks.Task.TaskPriority;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class CapNetworkApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private static final TaskManager taskManager = new TaskManager();

    public static void main(String[] args) {
        System.out.println("Welcome to CapNetwork - Your Professional Networking Assistant!");
        
        while (true) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    handleTaskMenu();
                    break;
                case 2:
                    System.out.println("More features coming soon!");
                    break;
                case 0:
                    System.out.println("Thank you for using CapNetwork!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Task Management");
        System.out.println("2. More Features (Coming Soon)");
        System.out.println("0. Exit");
    }

    private static void handleTaskMenu() {
        while (true) {
            displayTaskMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    createNewTask();
                    break;
                case 2:
                    viewAllTasks();
                    break;
                case 3:
                    viewTasksByType();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void displayTaskMenu() {
        System.out.println("\n=== Task Management ===");
        System.out.println("1. Create New Task");
        System.out.println("2. View All Tasks");
        System.out.println("3. View Tasks by Type");
        System.out.println("0. Back to Main Menu");
    }

    private static void createNewTask() {
        System.out.println("\n=== Create New Task ===");
        System.out.println("1. Email Task");
        System.out.println("2. Application Task");
        System.out.println("3. Interview Task");
        System.out.println("0. Cancel");

        int choice = getIntInput("Enter your choice: ");

        switch (choice) {
            case 1:
                createEmailTask();
                break;
            case 2:
                createApplicationTask();
                break;
            case 3:
                createInterviewTask();
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    private static void createEmailTask() {
        System.out.println("\n=== Create Email Task ===");
        String title = getStringInput("Enter task title: ");
        String description = getStringInput("Enter task description: ");
        Date dueDate = getDateInput("Enter due date (yyyy-MM-dd): ");
        String recipient = getStringInput("Enter recipient email: ");
        String subject = getStringInput("Enter email subject: ");
        String content = getStringInput("Enter email content: ");
        TaskPriority priority = getPriorityInput();

        taskManager.addEmailTask(title, description, dueDate, recipient, subject, content, priority);
        System.out.println("Email task created successfully!");
    }

    private static void createApplicationTask() {
        System.out.println("\n=== Create Application Task ===");
        String title = getStringInput("Enter task title: ");
        String description = getStringInput("Enter task description: ");
        Date dueDate = getDateInput("Enter due date (yyyy-MM-dd): ");
        String company = getStringInput("Enter company name: ");
        String position = getStringInput("Enter position: ");
        String location = getStringInput("Enter location: ");
        String url = getStringInput("Enter application URL: ");
        TaskPriority priority = getPriorityInput();

        taskManager.addApplicationTask(title, description, dueDate, company, position, location, url, priority);
        System.out.println("Application task created successfully!");
    }

    private static void createInterviewTask() {
        System.out.println("\n=== Create Interview Task ===");
        String title = getStringInput("Enter task title: ");
        String description = getStringInput("Enter task description: ");
        Date dueDate = getDateInput("Enter due date (yyyy-MM-dd): ");
        String company = getStringInput("Enter company name: ");
        String position = getStringInput("Enter position: ");
        String location = getStringInput("Enter interview location or meeting link: ");
        String type = getStringInput("Enter interview type (Phone/Technical/Onsite): ");
        String interviewer = getStringInput("Enter interviewer name: ");
        String dressCode = getStringInput("Enter dress code: ");
        TaskPriority priority = getPriorityInput();

        taskManager.addInterviewTask(title, description, dueDate, company, position, location, type, interviewer, dressCode, priority);
        System.out.println("Interview task created successfully!");
    }

    private static void viewAllTasks() {
        List<Task> tasks = taskManager.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        System.out.println("\n=== All Tasks ===");
        displayTasks(tasks);
    }

    private static void viewTasksByType() {
        System.out.println("\n=== View Tasks by Type ===");
        System.out.println("1. Email Tasks");
        System.out.println("2. Application Tasks");
        System.out.println("3. Interview Tasks");
        
        int choice = getIntInput("Enter your choice: ");
        String taskType = switch (choice) {
            case 1 -> "Email Task";
            case 2 -> "Application Task";
            case 3 -> "Interview Task";
            default -> null;
        };

        if (taskType != null) {
            List<Task> tasks = taskManager.getTasksByType(taskType);
            if (tasks.isEmpty()) {
                System.out.println("No " + taskType + "s found.");
                return;
            }
            System.out.println("\n=== " + taskType + "s ===");
            displayTasks(tasks);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void displayTasks(List<Task> tasks) {
        for (Task task : tasks) {
            System.out.println("\nID: " + task.getId());
            System.out.println("Type: " + task.getTaskType());
            System.out.println("Title: " + task.getTitle());
            System.out.println("Description: " + task.getDescription());
            System.out.println("Due Date: " + dateFormat.format(task.getDueDate()));
            System.out.println("Status: " + task.getStatus());
            System.out.println("Priority: " + task.getPriority());
            System.out.println("Created: " + dateFormat.format(task.getCreatedAt()));
            System.out.println("Last Updated: " + dateFormat.format(task.getUpdatedAt()));
            System.out.println("----------------------------------------");
        }
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static Date getDateInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return dateFormat.parse(scanner.nextLine().trim());
            } catch (ParseException e) {
                System.out.println("Please enter a valid date in the format yyyy-MM-dd.");
            }
        }
    }

    private static TaskPriority getPriorityInput() {
        System.out.println("Select priority:");
        System.out.println("1. Low");
        System.out.println("2. Medium");
        System.out.println("3. High");
        
        while (true) {
            int choice = getIntInput("Enter your choice (1-3): ");
            return switch (choice) {
                case 1 -> TaskPriority.LOW;
                case 2 -> TaskPriority.MEDIUM;
                case 3 -> TaskPriority.HIGH;
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    yield getPriorityInput();
                }
            };
        }
    }
} 