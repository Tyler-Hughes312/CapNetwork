package com.capnetwork;

import com.capnetwork.tasks.Task;
import com.capnetwork.tasks.Task.Priority;
import com.capnetwork.tasks.BasicTask;
import com.capnetwork.tasks.BankingTask;
import com.capnetwork.tasks.ConsultingTask;
import com.capnetwork.tasks.consulting.ConsultingInterviewTask;
import com.capnetwork.tasks.EmailTask;
import com.capnetwork.tasks.EmailTask.EmailCategory;
import com.capnetwork.tasks.EmailSuggestionService;
import com.capnetwork.tasks.ApplicationTask;
import com.capnetwork.tasks.InterviewTask;
import com.capnetwork.ui.TaskManager;
import com.capnetwork.firms.*;
import com.capnetwork.firms.Bank;
import com.capnetwork.firms.ConsultingFirm;
import com.capnetwork.firms.Deadline;
import com.capnetwork.firms.Firm;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import com.capnetwork.ui.QATab;
import com.capnetwork.ui.CalendarTab;
import com.capnetwork.ui.ProfileTab;
import com.capnetwork.ui.CareerArea;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tab;
import javafx.scene.control.SplitPane;
import javafx.scene.shape.Rectangle;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.prefs.Preferences;
import javafx.collections.FXCollections;

public class CapNetworkGUI extends Application {
    private final TaskManager taskManager = TaskManager.getInstance();
    private VBox taskList;
    private CareerArea currentArea = CareerArea.INVESTMENT_BANKING; // Default to IB
    private ListView<String> firmsListView;
    private ComboBox<String> taskFilterCombo;
    
    // Add new fields for calendar and profile
    private Preferences userPrefs;
    private GridPane calendarGrid;
    private YearMonth currentYearMonth;
    private Label monthYearLabel;
    
    // Profile fields
    private TextField nameField;
    private DatePicker birthDatePicker;
    private TextField phoneField;
    private TextField emailField;
    private TextArea bioArea;
    private TextField linkedinField;
    private TextField githubField;
    private ComboBox<String> educationLevelCombo;
    private TextField universityField;
    private TextField majorField;
    private TextField gpaField;
    private TextArea skillsArea;
    private TextArea experienceArea;
    private static final String DARK_THEME_STYLES = """
            .root {
                -fx-background-color: transparent;
            }
            .background-pane {
                -fx-background-color: #1a1a1a;
                -fx-background-radius: 10;
            }
            .card {
                -fx-background-color: rgba(42, 42, 42, 0.95);
                -fx-background-radius: 8;
                -fx-padding: 15;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 0);
                -fx-border-color: #3a3a3a;
                -fx-border-radius: 8;
            }
            .label {
                -fx-text-fill: white;
            }
            .button {
                -fx-background-color: #3a3a3a;
                -fx-text-fill: white;
                -fx-border-color: #5a5a5a;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
                -fx-padding: 8 15;
                -fx-cursor: hand;
            }
            .button:hover {
                -fx-background-color: #4a4a4a;
                -fx-effect: dropshadow(gaussian, rgba(0,153,255,0.3), 10, 0, 0, 0);
            }
            .button.primary {
                -fx-background-color: #0099ff;
                -fx-border-color: transparent;
            }
            .button.primary:hover {
                -fx-background-color: #33bbff;
            }
            .radio-button {
                -fx-text-fill: white;
            }
            .radio-button .radio {
                -fx-background-color: #3a3a3a;
                -fx-border-color: #5a5a5a;
            }
            .radio-button:selected .radio .dot {
                -fx-background-color: #0099ff;
            }
            .list-view {
                -fx-background-color: transparent;
                -fx-background-radius: 5;
                -fx-border-radius: 5;
                -fx-border-color: #3a3a3a;
            }
            .list-view .list-cell {
                -fx-background-color: transparent;
                -fx-text-fill: white;
                -fx-padding: 8 15;
            }
            .list-view .list-cell:filled:selected {
                -fx-background-color: rgba(0, 153, 255, 0.7);
            }
            .list-view .list-cell:filled:hover {
                -fx-background-color: rgba(58, 58, 58, 0.7);
            }
            .scroll-pane {
                -fx-background: transparent;
                -fx-background-color: transparent;
                -fx-border-color: transparent;
            }
            .scroll-pane > .viewport {
                -fx-background-color: transparent;
            }
            .scroll-pane > .corner {
                -fx-background-color: transparent;
            }
            .scroll-bar:vertical,
            .scroll-bar:horizontal {
                -fx-background-color: transparent;
            }
            .scroll-bar:vertical .track,
            .scroll-bar:horizontal .track {
                -fx-background-color: transparent;
            }
            .scroll-bar:vertical .thumb,
            .scroll-bar:horizontal .thumb {
                -fx-background-color: rgba(58, 58, 58, 0.7);
                -fx-background-radius: 5;
            }
            .separator .line {
                -fx-border-color: #3a3a3a;
            }
            .progress-indicator {
                -fx-progress-color: #0099ff;
            }
            .hyperlink {
                -fx-text-fill: #0099ff;
            }
            .hyperlink:hover {
                -fx-text-fill: #33bbff;
            }
            .tab-pane {
                -fx-background-color: transparent;
            }
            .tab-pane .tab-header-area {
                -fx-background-color: #2a2a2a;
            }
            .tab-pane .tab {
                -fx-background-color: #2a2a2a;
                -fx-background-radius: 5 5 0 0;
            }
            .tab-pane .tab:selected {
                -fx-background-color: #0099ff;
            }
            .tab-pane .tab-label {
                -fx-text-fill: white;
            }
            .split-pane {
                -fx-background-color: transparent;
            }
            .split-pane-divider {
                -fx-background-color: #3a3a3a;
                -fx-padding: 0 1;
            }
            .text-field, .text-area {
                -fx-background-color: #2a2a2a;
                -fx-text-fill: white;
                -fx-border-color: #3a3a3a;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
            }
            .text-field:focused, .text-area:focused {
                -fx-border-color: #0099ff;
            }
            .combo-box {
                -fx-background-color: #2a2a2a;
                -fx-border-color: #3a3a3a;
                -fx-border-radius: 5;
                -fx-background-radius: 5;
            }
            .combo-box .list-cell {
                -fx-text-fill: white;
            }
            .combo-box-popup .list-view {
                -fx-background-color: #2a2a2a;
                -fx-border-color: #3a3a3a;
            }
            """;

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("CapNetwork");

        // Create background container
        StackPane backgroundContainer = new StackPane();
        backgroundContainer.getStyleClass().add("background-container");

        // Create background image
        Region backgroundImage = new Region();
        backgroundImage.getStyleClass().add("background-image");

        // Create tab pane
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.SELECTED_TAB);

        // Create and add tabs
        Tab tasksTab = createTasksTab();
        Tab jobListingsTab = createJobListingsTab();
        Tab calendarTab = new CalendarTab(TaskManager.getInstance());
        Tab qaTab = QATab.getInstance();
        Tab profileTab = ProfileTab.getInstance();

        tabPane.getTabs().addAll(tasksTab, jobListingsTab, calendarTab, qaTab, profileTab);

        // Add components to background container
        backgroundContainer.getChildren().addAll(backgroundImage, tabPane);

        // Set up the scene
        Scene scene = new Scene(backgroundContainer);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        
        // Configure the stage
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    private VBox createJobSearchSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(10));
        sidebar.setStyle("-fx-background-color: rgba(42, 42, 42, 0.4);");
        sidebar.getStyleClass().add("card");

        // Career Area Selection
        Label careerLabel = new Label("Career Area");
        careerLabel.setStyle("-fx-text-fill: white;");

        ToggleGroup careerGroup = new ToggleGroup();
        RadioButton ibButton = new RadioButton("Investment Banking");
        RadioButton consultingButton = new RadioButton("Consulting");
        ibButton.setToggleGroup(careerGroup);
        consultingButton.setToggleGroup(careerGroup);
        ibButton.setSelected(true);

        // Set up career area change listeners
        ibButton.setOnAction(e -> {
            currentArea = CareerArea.INVESTMENT_BANKING;
            updateFirmsList();
        });
        consultingButton.setOnAction(e -> {
            currentArea = CareerArea.CONSULTING;
            updateFirmsList();
        });

        // Firms List
        Label firmsLabel = new Label("Firms");
        firmsLabel.setStyle("-fx-text-fill: white;");

        firmsListView = new ListView<>();
        firmsListView.setPrefHeight(400);
        updateFirmsList();

        // Add components to sidebar
        sidebar.getChildren().addAll(
            careerLabel,
            ibButton,
            consultingButton,
            new Separator(),
            firmsLabel,
            firmsListView
        );

        return sidebar;
    }

    private VBox createTasksSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(10));
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");

        // Tasks Section
        Label tasksLabel = new Label("Tasks");
        tasksLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: white;");

        Button addTaskBtn = new Button("Add Basic Task");
        addTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addTaskBtn.setOnAction(e -> showAddTaskDialog());

        Button addEmailTaskBtn = new Button("Add Email Task");
        addEmailTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addEmailTaskBtn.setOnAction(e -> showEmailTaskDialog());

        Button addApplicationTaskBtn = new Button("Add Application Task");
        addApplicationTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addApplicationTaskBtn.setOnAction(e -> showApplicationTaskDialog());

        Button addInterviewTaskBtn = new Button("Add Interview Task");
        addInterviewTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addInterviewTaskBtn.setOnAction(e -> showInterviewTaskDialog());

        Button addBankingTaskBtn = new Button("Add Banking Task");
        addBankingTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addBankingTaskBtn.setOnAction(e -> showBankingTaskDialog());

        Button addConsultingTaskBtn = new Button("Add Consulting Task");
        addConsultingTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addConsultingTaskBtn.setOnAction(e -> showConsultingTaskDialog());

        // Task Filter Section
        Label filterLabel = new Label("Filter Tasks");
        filterLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: white;");

        taskFilterCombo = new ComboBox<>();
        taskFilterCombo.getItems().addAll(
            "All Tasks",
            "Basic Tasks",
            "Email Tasks",
            "Application Tasks",
            "Interview Tasks",
            "Banking Tasks",
            "Consulting Tasks",
            "Completed Tasks",
            "Pending Tasks"
        );
        taskFilterCombo.setValue("All Tasks");
        taskFilterCombo.setMaxWidth(Double.MAX_VALUE);
        taskFilterCombo.setOnAction(e -> refreshTaskList(taskFilterCombo.getValue()));

        sidebar.getChildren().addAll(
            tasksLabel,
            addTaskBtn,
            addEmailTaskBtn,
            addApplicationTaskBtn,
            addInterviewTaskBtn,
            addBankingTaskBtn,
            addConsultingTaskBtn,
            new Separator(),
            filterLabel,
            taskFilterCombo
        );

        return sidebar;
    }

    private void refreshTaskList(String filter) {
        taskList.getChildren().clear();
        List<Task> tasks = filter.equals("All Tasks") ? 
            taskManager.getAllTasks() : 
            taskManager.getTasksByType(filter);

        for (Task task : tasks) {
            VBox taskCard = createTaskCard(task);
            taskList.getChildren().add(taskCard);
        }
    }

    private VBox createTaskCard(Task task) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-border-color: #3a3a3a; -fx-border-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 0);");

        Label titleLabel = new Label(task.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: white;");
        
        Label descriptionLabel = new Label("Description: " + task.getDescription());
        Label dueDateLabel = new Label("Due Date: " + task.getDueDate().toString());
        Label priorityLabel = new Label("Priority: " + task.getPriority());
        Label statusLabel = new Label("Status: " + (task.isCompleted() ? "Completed" : "Pending"));
        statusLabel.setStyle("-fx-text-fill: " + (task.isCompleted() ? "#28a745" : "#ffc107"));

        // Task actions
        HBox actionBox = new HBox(10);
        
        Button completeBtn = new Button(task.isCompleted() ? "Mark Incomplete" : "Mark Complete");
        completeBtn.setStyle("-fx-background-color: " + (task.isCompleted() ? "#dc3545" : "#28a745") + "; -fx-text-fill: white;");
        completeBtn.setOnAction(e -> {
            task.setCompleted(!task.isCompleted());
            refreshTaskList(taskFilterCombo.getValue());
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> handleDeleteTask(task));

        actionBox.getChildren().addAll(completeBtn, deleteBtn);

        card.getChildren().addAll(
            titleLabel,
            descriptionLabel,
            dueDateLabel,
            priorityLabel,
            statusLabel,
            actionBox
        );

        return card;
    }

    private void handleDeleteTask(Task task) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Task");
        alert.setHeaderText("Delete Task");
        alert.setContentText("Are you sure you want to delete this task?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                taskManager.removeTask(task.getId());
                refreshTaskList(taskFilterCombo.getValue());
            }
        });
    }

    private void updateFirmsList() {
        if (firmsListView != null) {
            updateFirmsList(firmsListView);
        }
    }

    private void updateFirmsList(ListView<String> listView) {
        listView.getItems().clear();
        if (currentArea == CareerArea.INVESTMENT_BANKING) {
            FirmRegistry.getInstance().getBanks().forEach(bank -> 
                listView.getItems().add(bank.getName())
            );
        } else {
            FirmRegistry.getInstance().getConsultingFirms().forEach(firm -> 
                listView.getItems().add(firm.getName())
            );
        }
    }

    private void showBankingTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Create Banking Task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField companyField = new TextField();
        TextField positionField = new TextField();
        TextField modelTypeField = new TextField();
        TextArea notesArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker();
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.MEDIUM);

        grid.addRow(0, new Label("Company:"), companyField);
        grid.addRow(1, new Label("Position:"), positionField);
        grid.addRow(2, new Label("Model Type:"), modelTypeField);
        grid.addRow(3, new Label("Notes:"), notesArea);
        grid.addRow(4, new Label("Due Date:"), dueDatePicker);
        grid.addRow(5, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && dueDatePicker.getValue() != null) {
                Task task = new BankingTask(
                    companyField.getText(),
                    positionField.getText(),
                    modelTypeField.getText(),
                    notesArea.getText(),
                    dueDatePicker.getValue(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList(taskFilterCombo.getValue());
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showConsultingTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Create Consulting Task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField companyField = new TextField();
        TextField positionField = new TextField();
        TextField caseTypeField = new TextField();
        TextArea notesArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker();
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.MEDIUM);

        grid.addRow(0, new Label("Company:"), companyField);
        grid.addRow(1, new Label("Position:"), positionField);
        grid.addRow(2, new Label("Case Type:"), caseTypeField);
        grid.addRow(3, new Label("Notes:"), notesArea);
        grid.addRow(4, new Label("Due Date:"), dueDatePicker);
        grid.addRow(5, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && dueDatePicker.getValue() != null) {
                Task task = new ConsultingTask(
                    companyField.getText(),
                    positionField.getText(),
                    caseTypeField.getText(),
                    notesArea.getText(),
                    dueDatePicker.getValue(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList(taskFilterCombo.getValue());
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showFirmDetails(String firmName) {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        Firm firm = FirmRegistry.getInstance().getFirmByName(firmName);
        if (firm == null) return;

        // Firm Header
        Label firmLabel = new Label(firm.getName());
        firmLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18;");
        
        Label typeLabel = new Label("Type: " + firm.getFirmType());
        Label hqLabel = new Label("Headquarters: " + firm.getHeadquarters());
        
        VBox firmInfo = new VBox(5);
        firmInfo.getChildren().addAll(firmLabel, typeLabel, hqLabel);

        // Firm Details
        VBox detailsBox = new VBox(5);
        if (firm instanceof Bank) {
            Bank bank = (Bank) firm;
            detailsBox.getChildren().addAll(
                new Label("Divisions: " + String.join(", ", bank.getDivisions())),
                new Label("Product Groups: " + String.join(", ", bank.getProductGroups())),
                new Label("Coverage Groups: " + String.join(", ", bank.getCoverageGroups()))
            );
        } else if (firm instanceof ConsultingFirm) {
            ConsultingFirm consultingFirm = (ConsultingFirm) firm;
            detailsBox.getChildren().addAll(
                new Label("Practice Areas: " + String.join(", ", consultingFirm.getPracticeAreas())),
                new Label("Industries: " + String.join(", ", consultingFirm.getIndustries())),
                new Label("Interview Format: " + consultingFirm.getInterviewFormat())
            );
        }

        // Job Listings Section
        Label jobsLabel = new Label("Job Listings");
        jobsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
        
        VBox jobsList = new VBox(10);
        List<JobListing> jobs = firm.getJobListings();
        if (jobs.isEmpty()) {
            jobsList.getChildren().add(new Label("No job listings available"));
        } else {
            for (JobListing job : jobs) {
                jobsList.getChildren().add(createJobListingCard(job));
            }
        }

        // Deadlines Section
        Label deadlinesLabel = new Label("Upcoming Deadlines");
        deadlinesLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");
        
        VBox deadlinesList = new VBox(10);
        List<Deadline> deadlines = firm.getDeadlines();
        if (deadlines.isEmpty()) {
            deadlinesList.getChildren().add(new Label("No deadlines available"));
        } else {
            for (Deadline deadline : deadlines) {
                deadlinesList.getChildren().add(createDeadlineCard(deadline));
            }
        }

        content.getChildren().addAll(
            firmInfo,
            new Separator(),
            detailsBox,
            new Separator(),
            jobsLabel,
            jobsList,
            new Separator(),
            deadlinesLabel,
            deadlinesList
        );

        taskList.getChildren().clear();
        taskList.getChildren().add(content);
    }

    private VBox createJobListingCard(JobListing job) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: rgba(42, 42, 42, 0.4); -fx-border-color: #3a3a3a; -fx-border-radius: 5;");

        // Title section
        Label titleLabel = new Label(job.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: white;");
        titleLabel.setWrapText(true);

        // Company and location section
        HBox companyLocationBox = new HBox(20);
        companyLocationBox.setAlignment(Pos.CENTER_LEFT);
        
        Label companyLabel = new Label("Company: " + job.getCompany());
        companyLabel.setStyle("-fx-text-fill: #cccccc;");
        
        Label locationLabel = new Label("Location: " + job.getLocation());
        locationLabel.setStyle("-fx-text-fill: #cccccc;");
        
        companyLocationBox.getChildren().addAll(companyLabel, locationLabel);

        // Division and position type section
        HBox divisionPositionBox = new HBox(20);
        divisionPositionBox.setAlignment(Pos.CENTER_LEFT);
        
        Label divisionLabel = new Label("Division: " + job.getDivision());
        divisionLabel.setStyle("-fx-text-fill: #cccccc;");
        
        Label positionLabel = new Label("Position Type: " + job.getPositionType());
        positionLabel.setStyle("-fx-text-fill: #cccccc;");
        
        divisionPositionBox.getChildren().addAll(divisionLabel, positionLabel);

        // Description section
        Label descriptionLabel = new Label(job.getDescription());
        descriptionLabel.setWrapText(true);
        descriptionLabel.setStyle("-fx-text-fill: #cccccc;");
        descriptionLabel.setMaxWidth(Double.MAX_VALUE);

        // Deadline section (if available)
        if (job.getDeadline() != null) {
            Label deadlineLabel = new Label("Application Deadline: " + job.getDeadline());
            deadlineLabel.setStyle("-fx-text-fill: #ff9900; -fx-font-weight: bold;");
            card.getChildren().add(deadlineLabel);
        }

        // Source section
        Label sourceLabel = new Label("Source: " + job.getSource());
        sourceLabel.setStyle("-fx-text-fill: #999999;");

        // Action buttons
        HBox actionBox = new HBox(10);
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        Hyperlink applicationLink = new Hyperlink("Apply Now");
        applicationLink.setStyle("-fx-text-fill: #0099ff;");
        applicationLink.setOnAction(e -> {
            if (job.getApplicationUrl() != null && !job.getApplicationUrl().isEmpty()) {
                getHostServices().showDocument(job.getApplicationUrl());
            } else {
                showAlert("No URL Available", "The application URL is not available for this job listing.");
            }
        });

        Button addToTasksBtn = new Button("Add to Tasks");
        addToTasksBtn.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        addToTasksBtn.setOnAction(e -> convertJobListingToTask(job));

        actionBox.getChildren().addAll(applicationLink, addToTasksBtn);

        // Add all components to the card
        card.getChildren().addAll(
            titleLabel,
            companyLocationBox,
            divisionPositionBox,
            new Separator(),
            descriptionLabel,
            sourceLabel,
            actionBox
        );

        return card;
    }

    private void showConsultingInterviewTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Create Consulting Interview Task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        TextArea descriptionArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker();
        TextField companyField = new TextField();
        TextField positionField = new TextField();
        ComboBox<String> practiceAreaCombo = new ComboBox<>();
        practiceAreaCombo.getItems().addAll("Strategy", "Operations", "Digital", "Other");
        ComboBox<String> interviewTypeCombo = new ComboBox<>();
        interviewTypeCombo.getItems().addAll("Case", "Behavioral", "Written Case", "Group Case", "Other");
        TextField locationField = new TextField();
        TextField dresscodeField = new TextField();
        ComboBox<String> caseFormatCombo = new ComboBox<>();
        caseFormatCombo.getItems().addAll("Candidate-led", "Interviewer-led", "Written", "Other");
        CheckBox presentationCheck = new CheckBox("Presentation Required");
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.MEDIUM);

        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Description:"), descriptionArea);
        grid.addRow(2, new Label("Due Date:"), dueDatePicker);
        grid.addRow(3, new Label("Company:"), companyField);
        grid.addRow(4, new Label("Position:"), positionField);
        grid.addRow(5, new Label("Practice Area:"), practiceAreaCombo);
        grid.addRow(6, new Label("Interview Type:"), interviewTypeCombo);
        grid.addRow(7, new Label("Location:"), locationField);
        grid.addRow(8, new Label("Dress Code:"), dresscodeField);
        grid.addRow(9, new Label("Case Format:"), caseFormatCombo);
        grid.addRow(10, new Label(""), presentationCheck);
        grid.addRow(11, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && dueDatePicker.getValue() != null) {
                Task task = new ConsultingInterviewTask(
                    companyField.getText(),
                    positionField.getText(),
                    new ArrayList<>(), // Empty list for interviewers initially
                    new ArrayList<>(), // Empty list for case topics initially
                    descriptionArea.getText(),
                    dueDatePicker.getValue(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList(taskFilterCombo.getValue());
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showAddTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Add New Task");
        dialog.setHeaderText("Create a new task");

        // Create the content
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        TextArea descArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker(LocalDate.now());
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>(
            FXCollections.observableArrayList(Task.Priority.values())
        );
        priorityCombo.setValue(Task.Priority.MEDIUM);

        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Description:"), descArea);
        grid.addRow(2, new Label("Due Date:"), dueDatePicker);
        grid.addRow(3, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                Task task = new BasicTask(
                    titleField.getText(),
                    descArea.getText(),
                    dueDatePicker.getValue(),
                    priorityCombo.getValue()
                );
                TaskManager.getInstance().addTask(task);
                return task;
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showAddDeadlineDialog(String firmName) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add Deadline for " + firmName);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        DatePicker datePicker = new DatePicker();
        TextField programField = new TextField();
        TextField positionField = new TextField();
        TextField locationField = new TextField();
        ComboBox<Deadline.DeadlineType> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(Deadline.DeadlineType.values());
        TextArea additionalInfoArea = new TextArea();

        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Date:"), datePicker);
        grid.addRow(2, new Label("Program:"), programField);
        grid.addRow(3, new Label("Position:"), positionField);
        grid.addRow(4, new Label("Location:"), locationField);
        grid.addRow(5, new Label("Type:"), typeCombo);
        grid.addRow(6, new Label("Additional Info:"), additionalInfoArea);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && datePicker.getValue() != null) {
                LocalDate localDate = datePicker.getValue();
                Date date = java.sql.Date.valueOf(localDate);
                
                Deadline deadline = new Deadline(
                    titleField.getText(),
                    date,
                    programField.getText(),
                    positionField.getText(),
                    locationField.getText(),
                    typeCombo.getValue(),
                    additionalInfoArea.getText()
                );
                
                FirmRegistry.getInstance().addDeadlineToFirm(firmName, deadline);
                showFirmDetails(firmName);
            }
            return null;
        });

        dialog.showAndWait();
    }

    private VBox createDeadlineCard(Deadline deadline) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-border-color: #3a3a3a; -fx-border-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 0);");

        Label titleLabel = new Label(deadline.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: white;");
        
        Label dateLabel = new Label("Date: " + deadline.getDate().toString());
        Label programLabel = new Label("Program: " + deadline.getProgram());
        Label positionLabel = new Label("Position: " + deadline.getPosition());
        Label locationLabel = new Label("Location: " + deadline.getLocation());
        Label typeLabel = new Label("Type: " + deadline.getType());

        Button convertToTaskBtn = new Button("Convert to Task");
        convertToTaskBtn.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        convertToTaskBtn.setOnAction(e -> convertDeadlineToTask(deadline));

        card.getChildren().addAll(
            titleLabel,
            dateLabel,
            programLabel,
            positionLabel,
            locationLabel,
            typeLabel,
            convertToTaskBtn
        );

        return card;
    }

    private void convertDeadlineToTask(Deadline deadline) {
        Task task = new BasicTask(
            deadline.getTitle(),
            "Deadline for " + deadline.getProgram() + " at " + deadline.getPosition(),
            LocalDate.from(deadline.getDate().toInstant()),
            Task.Priority.HIGH
        );
        taskManager.addTask(task);
        refreshTaskList(taskFilterCombo.getValue());
    }

    private void convertJobListingToTask(JobListing job) {
        // Create a description that includes all relevant information
        StringBuilder description = new StringBuilder();
        description.append("Job Application: ").append(job.getTitle())
                  .append("\nCompany: ").append(job.getCompany())
                  .append("\nLocation: ").append(job.getLocation())
                  .append("\nDivision: ").append(job.getDivision())
                  .append("\nPosition Type: ").append(job.getPositionType())
                  .append("\nSource: ").append(job.getSource())
                  .append("\nApplication Link: ").append(job.getApplicationUrl());

        if (job.getDeadline() != null) {
            description.append("\nApplication Deadline: ").append(job.getDeadline());
        }

        // Create the task with a due date based on the job's deadline or default to 1 week from now
        LocalDate dueDate;
        if (job.getDeadline() != null) {
            try {
                // Try to parse the deadline string in common formats
                java.text.SimpleDateFormat[] formats = {
                    new java.text.SimpleDateFormat("MM/dd/yyyy"),
                    new java.text.SimpleDateFormat("yyyy-MM-dd"),
                    new java.text.SimpleDateFormat("dd-MM-yyyy"),
                    new java.text.SimpleDateFormat("MMM dd, yyyy")
                };
                
                String deadlineStr = job.getDeadline();
                Date parsedDate = null;
                
                for (java.text.SimpleDateFormat format : formats) {
                    try {
                        parsedDate = format.parse(deadlineStr);
                        break;
                    } catch (java.text.ParseException e) {
                        // Try next format
                    }
                }
                
                if (parsedDate != null) {
                    dueDate = LocalDate.from(parsedDate.toInstant());
                } else {
                    // If no format worked, default to 1 week from now
                    dueDate = LocalDate.now().plusDays(7);
                }
            } catch (Exception e) {
                // If parsing fails, set due date to 1 week from now
                dueDate = LocalDate.now().plusDays(7);
            }
        } else {
            // No deadline specified, set due date to 1 week from now
            dueDate = LocalDate.now().plusDays(7);
        }

        Task task = new BasicTask(
            "Apply to " + job.getTitle() + " at " + job.getCompany(),
            description.toString(),
            dueDate,
            Task.Priority.HIGH
        );
        
        taskManager.addTask(task);
        refreshTaskList(taskFilterCombo.getValue());
        
        // Show confirmation
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Task Added");
        alert.setHeaderText(null);
        alert.setContentText("Job application task has been added to your task list.");
        alert.showAndWait();
    }

    private void refreshJobListings(String firmName) {
        Firm firm = FirmRegistry.getInstance().getFirmByName(firmName);
        if (firm == null) return;

        // Show loading indicator
        ProgressIndicator progress = new ProgressIndicator();
        VBox loadingBox = new VBox(10, new Label("Fetching job listings..."), progress);
        loadingBox.setAlignment(Pos.CENTER);

        taskList.getChildren().clear();
        taskList.getChildren().add(loadingBox);

        // Run job search in background
        javafx.concurrent.Task<List<JobListing>> searchTask = new javafx.concurrent.Task<>() {
            @Override
            protected List<JobListing> call() throws Exception {
                GoogleSearchService searchService = new GoogleSearchService();
                return searchService.searchJobs(currentArea, firmName + " careers jobs", "", "");
            }
        };

        searchTask.setOnSucceeded(e -> {
            List<JobListing> newListings = searchTask.getValue();
            firm.updateJobListings(newListings);
            showFirmDetails(firmName);
            
            // Save the updated firm data
            if (currentArea == CareerArea.INVESTMENT_BANKING) {
                FirmRegistry.getInstance().saveBank((Bank) firm);
            } else {
                FirmRegistry.getInstance().saveConsultingFirm((ConsultingFirm) firm);
            }
        });

        searchTask.setOnFailed(e -> {
            showAlert("Error", "Failed to fetch job listings: " + searchTask.getException().getMessage());
            showFirmDetails(firmName);
        });

        new Thread(searchTask).start();
    }

    private void showAddFirmDialog() {
        AddFirmDialog dialog = new AddFirmDialog();
        dialog.getDialogPane().getStylesheets().add("data:text/css;base64," + 
            java.util.Base64.getEncoder().encodeToString("""
                .dialog-pane {
                    -fx-background-color: #2a2a2a;
                }
                .dialog-pane .label {
                    -fx-text-fill: white;
                }
                .dialog-pane .button {
                    -fx-background-color: #3a3a3a;
                    -fx-text-fill: white;
                    -fx-border-color: #5a5a5a;
                }
                .dialog-pane .button:hover {
                    -fx-background-color: #4a4a4a;
                }
                .dialog-pane .text-field, .dialog-pane .text-area {
                    -fx-background-color: #3a3a3a;
                    -fx-text-fill: white;
                    -fx-border-color: #5a5a5a;
                }
                .dialog-pane .combo-box {
                    -fx-background-color: #3a3a3a;
                    -fx-border-color: #5a5a5a;
                }
                .dialog-pane .combo-box .list-cell {
                    -fx-text-fill: white;
                    -fx-background-color: #3a3a3a;
                }
                .dialog-pane .combo-box-popup .list-view {
                    -fx-background-color: #2a2a2a;
                }
                .dialog-pane .combo-box-popup .list-cell:hover {
                    -fx-background-color: #4a4a4a;
                }
                .dialog-pane .combo-box-popup .list-cell:selected {
                    -fx-background-color: #0099ff;
                }
            """.getBytes())
        );

        dialog.showAndWait().ifPresent(firm -> {
            if (firm instanceof Bank) {
                FirmRegistry.getInstance().addBank((Bank) firm);
            } else if (firm instanceof ConsultingFirm) {
                FirmRegistry.getInstance().addConsultingFirm((ConsultingFirm) firm);
            }
            updateFirmsList();
        });
    }

    private void showEmailTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Add Email Task");
        dialog.setHeaderText("Create a new email task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField recipientField = new TextField();
        recipientField.setPromptText("Recipient");
        TextField subjectField = new TextField();
        subjectField.setPromptText("Subject");
        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Email Content");
        DatePicker dueDatePicker = new DatePicker();
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.MEDIUM);
        ComboBox<EmailTask.EmailCategory> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll(EmailTask.EmailCategory.values());
        categoryCombo.setValue(EmailTask.EmailCategory.OTHER);

        Button generateAIBtn = new Button("Generate AI Suggestion");
        generateAIBtn.setMaxWidth(Double.MAX_VALUE);
        generateAIBtn.setOnAction(e -> {
            generateAIBtn.setDisable(true);
            contentArea.setDisable(true);

            javafx.concurrent.Task<String> aiTask = new javafx.concurrent.Task<String>() {
                @Override
                protected String call() throws Exception {
                    EmailSuggestionService suggestionService = new EmailSuggestionService();
                    EmailTask tempTask = new EmailTask(
                        recipientField.getText(),
                        subjectField.getText(),
                        "",  // Empty content since we're generating it
                        LocalDate.now(),  // Due date doesn't matter for suggestion
                        Task.Priority.MEDIUM,
                        categoryCombo.getValue()
                    );
                    return suggestionService.generateEmailSuggestion(tempTask);
                }
            };

            aiTask.setOnSucceeded(event -> {
                String suggestion = aiTask.getValue();
                String[] parts = suggestion.split("\n\n", 2);
                if (parts[0].startsWith("Subject: ")) {
                    subjectField.setText(parts[0].substring(9));
                    contentArea.setText(parts.length > 1 ? parts[1] : suggestion);
                } else {
                    contentArea.setText(suggestion);
                }
                contentArea.setDisable(false);
                generateAIBtn.setDisable(false);
            });

            aiTask.setOnFailed(event -> {
                showAlert("Error", "Failed to generate AI suggestion: " + aiTask.getException().getMessage());
                contentArea.setDisable(false);
                generateAIBtn.setDisable(false);
            });

            new Thread(aiTask).start();
        });

        grid.add(new Label("Recipient:"), 0, 0);
        grid.add(recipientField, 1, 0);
        grid.add(new Label("Subject:"), 0, 1);
        grid.add(subjectField, 1, 1);
        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryCombo, 1, 2);
        grid.add(generateAIBtn, 1, 3);
        grid.add(new Label("Content:"), 0, 4);
        grid.add(contentArea, 1, 4);
        grid.add(new Label("Due Date:"), 0, 5);
        grid.add(dueDatePicker, 1, 5);
        grid.add(new Label("Priority:"), 0, 6);
        grid.add(priorityCombo, 1, 6);

        dialog.getDialogPane().setContent(grid);

        ButtonType addButton = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButton) {
                if (recipientField.getText().isEmpty() || subjectField.getText().isEmpty() ||
                    contentArea.getText().isEmpty() || dueDatePicker.getValue() == null) {
                    showAlert("Invalid Input", "Please fill in all required fields.");
                    return null;
                }
                Task task = new EmailTask(
                    recipientField.getText(),
                    subjectField.getText(),
                    contentArea.getText(),
                    dueDatePicker.getValue(),
                    priorityCombo.getValue(),
                    categoryCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList(taskFilterCombo.getValue());
                return task;
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showApplicationTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Add Application Task");
        dialog.setHeaderText("Create a new application task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField companyField = new TextField();
        companyField.setPromptText("Company");
        TextField positionField = new TextField();
        positionField.setPromptText("Position");
        TextField locationField = new TextField();
        locationField.setPromptText("Location");
        TextField urlField = new TextField();
        urlField.setPromptText("Application URL");
        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Notes");
        DatePicker dueDatePicker = new DatePicker();
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.HIGH);

        grid.add(new Label("Company:"), 0, 0);
        grid.add(companyField, 1, 0);
        grid.add(new Label("Position:"), 0, 1);
        grid.add(positionField, 1, 1);
        grid.add(new Label("Location:"), 0, 2);
        grid.add(locationField, 1, 2);
        grid.add(new Label("Application URL:"), 0, 3);
        grid.add(urlField, 1, 3);
        grid.add(new Label("Notes:"), 0, 4);
        grid.add(notesArea, 1, 4);
        grid.add(new Label("Due Date:"), 0, 5);
        grid.add(dueDatePicker, 1, 5);
        grid.add(new Label("Priority:"), 0, 6);
        grid.add(priorityCombo, 1, 6);

        dialog.getDialogPane().setContent(grid);

        ButtonType addButton = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButton) {
                if (companyField.getText().isEmpty() || positionField.getText().isEmpty() ||
                    dueDatePicker.getValue() == null) {
                    showAlert("Invalid Input", "Please fill in all required fields.");
                    return null;
                }
                Task task = new ApplicationTask(
                    companyField.getText(),
                    positionField.getText(),
                    locationField.getText(),
                    urlField.getText(),
                    notesArea.getText(),
                    dueDatePicker.getValue(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList(taskFilterCombo.getValue());
                return task;
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showInterviewTaskDialog() {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Add Interview Task");
        dialog.setHeaderText("Create a new interview task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField companyField = new TextField();
        companyField.setPromptText("Company");
        TextField positionField = new TextField();
        positionField.setPromptText("Position");
        TextField locationField = new TextField();
        locationField.setPromptText("Location");
        TextField interviewerField = new TextField();
        interviewerField.setPromptText("Interviewer");
        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Notes");
        DatePicker dueDatePicker = new DatePicker();
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.HIGH);

        grid.add(new Label("Company:"), 0, 0);
        grid.add(companyField, 1, 0);
        grid.add(new Label("Position:"), 0, 1);
        grid.add(positionField, 1, 1);
        grid.add(new Label("Location:"), 0, 2);
        grid.add(locationField, 1, 2);
        grid.add(new Label("Interviewer:"), 0, 3);
        grid.add(interviewerField, 1, 3);
        grid.add(new Label("Notes:"), 0, 4);
        grid.add(notesArea, 1, 4);
        grid.add(new Label("Due Date:"), 0, 5);
        grid.add(dueDatePicker, 1, 5);
        grid.add(new Label("Priority:"), 0, 6);
        grid.add(priorityCombo, 1, 6);

        dialog.getDialogPane().setContent(grid);

        ButtonType addButton = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButton) {
                if (companyField.getText().isEmpty() || positionField.getText().isEmpty() ||
                    interviewerField.getText().isEmpty() || dueDatePicker.getValue() == null) {
                    showAlert("Invalid Input", "Please fill in all required fields.");
                    return null;
                }
                Task task = new InterviewTask(
                    companyField.getText(),
                    positionField.getText(),
                    locationField.getText(),
                    "General", // Default interview type
                    Arrays.asList(interviewerField.getText()), // Convert single interviewer to list
                    notesArea.getText(),
                    dueDatePicker.getValue(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList(taskFilterCombo.getValue());
                return task;
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showFirmSearchResults(String query) {
        Dialog<Firm> dialog = new Dialog<>();
        dialog.setTitle("Search Results");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        ListView<String> resultsListView = new ListView<>();
        resultsListView.setPrefHeight(400);

        // Add firms that match the query
        List<String> matches = new ArrayList<>();
        if (currentArea == CareerArea.INVESTMENT_BANKING) {
            for (Bank bank : FirmRegistry.getInstance().getBanks()) {
                if (bank.getName().toLowerCase().contains(query.toLowerCase())) {
                    matches.add(bank.getName());
                }
            }
        } else {
            for (ConsultingFirm firm : FirmRegistry.getInstance().getConsultingFirms()) {
                if (firm.getName().toLowerCase().contains(query.toLowerCase())) {
                    matches.add(firm.getName());
                }
            }
        }
        resultsListView.getItems().addAll(matches);

        Button addSelectedBtn = new Button("Add Selected Firm");
        addSelectedBtn.setMaxWidth(Double.MAX_VALUE);
        addSelectedBtn.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        addSelectedBtn.setOnAction(e -> {
            String selectedFirm = resultsListView.getSelectionModel().getSelectedItem();
            if (selectedFirm != null) {
                Firm firm = FirmRegistry.getInstance().getFirmByName(selectedFirm);
                if (firm != null) {
                    if (!firmsListView.getItems().contains(selectedFirm)) {
                        firmsListView.getItems().add(selectedFirm);
                    }
                    dialog.close();
                }
            }
        });

        content.getChildren().addAll(
            new Label("Search results for: " + query),
            resultsListView,
            addSelectedBtn
        );

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
        dialog.setResultConverter(buttonType -> null);

        dialog.showAndWait();
    }

    private Tab createTasksTab() {
        Tab tasksTab = new Tab("Tasks");
        tasksTab.setClosable(false);

        // Create split pane for tasks
        SplitPane tasksSplitPane = new SplitPane();
        tasksSplitPane.setStyle("-fx-background-color: transparent;");

        // Create tasks list
        taskList = new VBox(10);
        taskList.setPadding(new Insets(10));
        taskList.setStyle("-fx-background-color: transparent;");

        // Create filters and controls
        VBox controls = new VBox(10);
        controls.setPadding(new Insets(10));
        controls.setStyle("-fx-background-color: rgba(42, 42, 42, 0.4);");
        controls.getStyleClass().add("card");

        Label taskTypeLabel = new Label("Task Types");
        taskTypeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        Button addBasicTaskBtn = new Button("Add Basic Task");
        Button addEmailTaskBtn = new Button("Add Email Task");
        Button addApplicationTaskBtn = new Button("Add Application Task");
        Button addInterviewTaskBtn = new Button("Add Interview Task");
        Button addBankingTaskBtn = new Button("Add Banking Task");
        Button addConsultingTaskBtn = new Button("Add Consulting Task");

        // Set max width for all buttons
        addBasicTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addEmailTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addApplicationTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addInterviewTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addBankingTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addConsultingTaskBtn.setMaxWidth(Double.MAX_VALUE);

        // Add action handlers
        addBasicTaskBtn.setOnAction(e -> showAddTaskDialog());
        addEmailTaskBtn.setOnAction(e -> showEmailTaskDialog());
        addApplicationTaskBtn.setOnAction(e -> showApplicationTaskDialog());
        addInterviewTaskBtn.setOnAction(e -> showInterviewTaskDialog());
        addBankingTaskBtn.setOnAction(e -> showBankingTaskDialog());
        addConsultingTaskBtn.setOnAction(e -> showConsultingTaskDialog());

        // Add filter controls
        Label filterLabel = new Label("Filter Tasks");
        filterLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");

        ComboBox<String> filterCombo = new ComboBox<>(FXCollections.observableArrayList(
            "All Tasks", "Pending Tasks", "Completed Tasks", "Email Tasks", 
            "Application Tasks", "Interview Tasks", "Banking Tasks", "Consulting Tasks"
        ));
        filterCombo.setValue("All Tasks");
        filterCombo.setMaxWidth(Double.MAX_VALUE);

        // Add components to controls
        controls.getChildren().addAll(
            taskTypeLabel,
            addBasicTaskBtn,
            addEmailTaskBtn,
            addApplicationTaskBtn,
            addInterviewTaskBtn,
            addBankingTaskBtn,
            addConsultingTaskBtn,
            new Separator(),
            filterLabel,
            filterCombo
        );

        // Create scrollable task list
        ScrollPane taskScroll = new ScrollPane(taskList);
        taskScroll.setFitToWidth(true);
        taskScroll.setStyle("-fx-background-color: transparent;");

        // Add components to split pane
        tasksSplitPane.getItems().addAll(controls, taskScroll);
        tasksSplitPane.setDividerPositions(0.2);

        // Update task list when filter changes
        filterCombo.setOnAction(e -> updateTaskList(taskList, filterCombo.getValue()));

        // Initial task list population
        updateTaskList(taskList, "All Tasks");

        tasksTab.setContent(tasksSplitPane);
        return tasksTab;
    }

    private void updateTaskList(VBox taskList, String filter) {
        taskList.getChildren().clear();
        List<Task> tasks = taskManager.getTasksByType(filter);
        
        if (tasks.isEmpty()) {
            Label emptyLabel = new Label("No tasks to display");
            emptyLabel.setStyle("-fx-text-fill: white; -fx-font-style: italic;");
            taskList.getChildren().add(emptyLabel);
        } else {
            for (Task task : tasks) {
                taskList.getChildren().add(createTaskCard(task));
            }
        }
    }

    private Tab createJobListingsTab() {
        Tab jobListingsTab = new Tab("Job Listings");
        jobListingsTab.setClosable(false);

        // Create split pane for sidebar and main content
        SplitPane splitPane = new SplitPane();
        splitPane.setStyle("-fx-background-color: transparent;");

        // Create sidebar with career area selection and firms list
        VBox sidebar = createJobSearchSidebar();

        // Create main content area
        VBox mainContent = new VBox(10);
        mainContent.setPadding(new Insets(10));
        mainContent.setStyle("-fx-background-color: transparent;");

        // Create search section
        VBox searchSection = new VBox(10);
        searchSection.setPadding(new Insets(10));
        searchSection.setStyle("-fx-background-color: rgba(42, 42, 42, 0.4);");
        searchSection.getStyleClass().add("card");

        // Add Firms section
        HBox addFirmsBox = new HBox(10);
        addFirmsBox.setAlignment(Pos.CENTER_LEFT);
        
        TextField searchField = new TextField();
        searchField.setPromptText("Search firms...");
        searchField.setMaxWidth(Double.MAX_VALUE);
        
        Button searchButton = new Button("Search Firms");
        searchButton.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        searchButton.setOnAction(e -> {
            String query = searchField.getText().trim();
            if (!query.isEmpty()) {
                showFirmSearchResults(query);
            }
        });

        Button addFirmButton = new Button("Add New Firm");
        addFirmButton.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        addFirmButton.setOnAction(e -> showAddFirmDialog());

        addFirmsBox.getChildren().addAll(searchField, searchButton, addFirmButton);

        // Create results section
        VBox resultsSection = new VBox(10);
        resultsSection.setPadding(new Insets(10));
        resultsSection.setStyle("-fx-background-color: transparent;");

        // Add search button for selected firm
        Button searchSelectedButton = new Button("Search Jobs for Selected Firm");
        searchSelectedButton.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        searchSelectedButton.setMaxWidth(Double.MAX_VALUE);

        searchSelectedButton.setOnAction(e -> {
            String selectedFirm = firmsListView.getSelectionModel().getSelectedItem();
            if (selectedFirm == null) {
                showAlert("No Firm Selected", "Please select a firm before searching for jobs.");
                return;
            }

            // Clear previous results
            resultsSection.getChildren().clear();

            // Show loading indicator
            ProgressIndicator progress = new ProgressIndicator();
            VBox loadingBox = new VBox(10, new Label("Searching for jobs..."), progress);
            loadingBox.setAlignment(Pos.CENTER);
            resultsSection.getChildren().add(loadingBox);

            // Run job search in background
            String searchFirmName = selectedFirm; // Capture for lambda
            javafx.concurrent.Task<List<JobListing>> searchTask = new javafx.concurrent.Task<>() {
                @Override
                protected List<JobListing> call() throws Exception {
                    GoogleSearchService searchService = new GoogleSearchService();
                    return searchService.searchJobs(currentArea, searchFirmName, "", "");
                }
            };

            searchTask.setOnSucceeded(event -> {
                List<JobListing> jobs = searchTask.getValue();
                resultsSection.getChildren().clear();

                if (jobs.isEmpty()) {
                    Label noResultsLabel = new Label("No jobs found for the selected firm");
                    noResultsLabel.setStyle("-fx-text-fill: white; -fx-font-style: italic;");
                    resultsSection.getChildren().add(noResultsLabel);
                } else {
                    for (JobListing job : jobs) {
                        VBox jobCard = createJobListingCard(job);
                        jobCard.setStyle("-fx-background-color: rgba(42, 42, 42, 0.4); -fx-padding: 10; -fx-border-color: #3a3a3a; -fx-border-radius: 5;");
                        resultsSection.getChildren().add(jobCard);
                    }
                }
            });

            searchTask.setOnFailed(event -> {
                showAlert("Error", "Failed to search jobs: " + searchTask.getException().getMessage());
                resultsSection.getChildren().clear();
            });

            new Thread(searchTask).start();
        });

        // Add components to main content
        mainContent.getChildren().addAll(
            searchSection,
            addFirmsBox,
            searchSelectedButton,
            new Separator(),
            resultsSection
        );

        // Add components to split pane
        splitPane.getItems().addAll(sidebar, mainContent);
        splitPane.setDividerPositions(0.2);

        jobListingsTab.setContent(splitPane);
        return jobListingsTab;
    }

    public static void main(String[] args) {
        launch(args);
    }
} 