package com.capnetwork;

import com.capnetwork.tasks.Task;
import com.capnetwork.tasks.Task.TaskPriority;
import com.capnetwork.tasks.BasicTask;
import com.capnetwork.tasks.banking.*;
import com.capnetwork.tasks.consulting.*;
import com.capnetwork.tasks.EmailTask;
import com.capnetwork.tasks.ApplicationTask;
import com.capnetwork.tasks.InterviewTask;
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

public class CapNetworkGUI extends Application {
    private final TaskManager taskManager = new TaskManager();
    private VBox taskList;
    private CareerArea currentArea = CareerArea.INVESTMENT_BANKING; // Default to IB
    private ListView<String> firmsListView;
    private static final String DARK_THEME_STYLES = """
            .root {
                -fx-background-color: #1a1a1a;
                -fx-text-fill: white;
            }
            .label {
                -fx-text-fill: white;
            }
            .button {
                -fx-background-color: #3a3a3a;
                -fx-text-fill: white;
                -fx-border-color: #5a5a5a;
                -fx-border-radius: 3;
                -fx-background-radius: 3;
            }
            .button:hover {
                -fx-background-color: #4a4a4a;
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
                -fx-background-color: #2a2a2a;
                -fx-control-inner-background: #2a2a2a;
            }
            .list-cell {
                -fx-text-fill: white;
                -fx-background-color: #2a2a2a;
            }
            .list-cell:selected {
                -fx-background-color: #0099ff;
            }
            .scroll-pane {
                -fx-background: #1a1a1a;
                -fx-border-color: #3a3a3a;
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
            """;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("CapNetwork - Professional Networking Assistant");

        // Create the main layout
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(10));

        // Add background with stock market graph
        Image backgroundImage = new Image(getClass().getResourceAsStream("/images/market-graph.png"));
        BackgroundImage background = new BackgroundImage(
            backgroundImage,
            BackgroundRepeat.NO_REPEAT,
            BackgroundRepeat.NO_REPEAT,
            BackgroundPosition.CENTER,
            new BackgroundSize(100, 100, true, true, true, true)
        );
        mainLayout.setBackground(new Background(background));

        // Add semi-transparent overlay to improve readability
        Region overlay = new Region();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");
        mainLayout.getChildren().add(overlay);

        // Create the main content area
        BorderPane contentPane = new BorderPane();
        
        // Create the left sidebar with task and firm management
        VBox sidebar = createCombinedSidebar();
        sidebar.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");
        contentPane.setLeft(sidebar);

        // Create the main content area for tasks and firm details
        taskList = new VBox(10);
        taskList.setPadding(new Insets(10));
        taskList.setStyle("-fx-background-color: rgba(26, 26, 26, 0.9);");
        ScrollPane contentScrollPane = new ScrollPane(taskList);
        contentScrollPane.setFitToWidth(true);
        contentScrollPane.setStyle("-fx-background: transparent;");
        contentPane.setCenter(contentScrollPane);

        mainLayout.setCenter(contentPane);

        // Create the scene and show the stage
        Scene scene = new Scene(mainLayout, 1200, 800);
        scene.setFill(Color.rgb(26, 26, 26));
        scene.getStylesheets().add("data:text/css;base64," + java.util.Base64.getEncoder().encodeToString(DARK_THEME_STYLES.getBytes()));
        
        primaryStage.setScene(scene);
        primaryStage.show();

        // Initial refresh of task list
        refreshTaskList();
    }

    private VBox createCombinedSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(10));
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");

        // Career Area Toggle
        Label careerLabel = new Label("Career Area");
        careerLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: white;");
        
        ToggleGroup careerToggle = new ToggleGroup();
        RadioButton ibButton = new RadioButton("Investment Banking");
        RadioButton consultingButton = new RadioButton("Consulting");
        ibButton.setToggleGroup(careerToggle);
        consultingButton.setToggleGroup(careerToggle);
        ibButton.setSelected(currentArea == CareerArea.INVESTMENT_BANKING);
        consultingButton.setSelected(currentArea == CareerArea.CONSULTING);

        // Tasks Section
        Label tasksLabel = new Label("Tasks");
        tasksLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: white;");

        Button addTaskBtn = new Button("Add Basic Task");
        addTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addTaskBtn.setOnAction(e -> showAddTaskDialog());

        Button addBankingTaskBtn = new Button("Add Banking Task");
        addBankingTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addBankingTaskBtn.setOnAction(e -> showBankingTaskDialog());

        Button addConsultingTaskBtn = new Button("Add Consulting Task");
        addConsultingTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addConsultingTaskBtn.setOnAction(e -> showConsultingInterviewTaskDialog());

        Button addEmailTaskBtn = new Button("Add Email Task");
        addEmailTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addEmailTaskBtn.setOnAction(e -> showEmailTaskDialog());

        Button addApplicationTaskBtn = new Button("Add Application Task");
        addApplicationTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addApplicationTaskBtn.setOnAction(e -> showApplicationTaskDialog());

        Button addInterviewTaskBtn = new Button("Add Interview Task");
        addInterviewTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addInterviewTaskBtn.setOnAction(e -> showInterviewTaskDialog());

        // Update task button visibility based on career area
        ibButton.setOnAction(e -> {
            currentArea = CareerArea.INVESTMENT_BANKING;
            addBankingTaskBtn.setVisible(true);
            addConsultingTaskBtn.setVisible(false);
            refreshFirmsList();
        });
        consultingButton.setOnAction(e -> {
            currentArea = CareerArea.CONSULTING;
            addBankingTaskBtn.setVisible(false);
            addConsultingTaskBtn.setVisible(true);
            refreshFirmsList();
        });

        // Set initial visibility
        addBankingTaskBtn.setVisible(currentArea == CareerArea.INVESTMENT_BANKING);
        addConsultingTaskBtn.setVisible(currentArea == CareerArea.CONSULTING);

        // Firms Section
        Label firmsLabel = new Label("Firms");
        firmsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: white;");

        Button addFirmBtn = new Button("Add New Firm");
        addFirmBtn.setMaxWidth(Double.MAX_VALUE);
        addFirmBtn.setOnAction(e -> showAddFirmDialog());

        // Create a search field and button for firms
        TextField firmSearchField = new TextField();
        firmSearchField.setPromptText("Search for firms...");
        firmSearchField.setMaxWidth(Double.MAX_VALUE);

        Button searchFirmsBtn = new Button("Search Firms");
        searchFirmsBtn.setMaxWidth(Double.MAX_VALUE);
        searchFirmsBtn.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        searchFirmsBtn.setOnAction(e -> {
            String query = firmSearchField.getText().trim();
            if (!query.isEmpty()) {
                showFirmSearchResults(query);
            }
        });

        // Create a list view for saved firms
        firmsListView = new ListView<>();
        firmsListView.setPrefHeight(300);
        refreshFirmsList(firmsListView);

        // Add selection listener
        firmsListView.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    showFirmDetails(newValue);
                }
            }
        );

        // Create a search button for jobs
        Button searchJobsBtn = new Button("Search Selected Firm");
        searchJobsBtn.setMaxWidth(Double.MAX_VALUE);
        searchJobsBtn.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        searchJobsBtn.setOnAction(e -> {
            String selectedFirm = firmsListView.getSelectionModel().getSelectedItem();
            if (selectedFirm != null) {
                refreshJobListings(selectedFirm);
            } else {
                showAlert("No Firm Selected", "Please select a firm before searching for jobs.");
            }
        });

        sidebar.getChildren().addAll(
            careerLabel,
            ibButton,
            consultingButton,
            new Separator(),
            tasksLabel,
            addTaskBtn,
            addEmailTaskBtn,
            addApplicationTaskBtn,
            addInterviewTaskBtn,
            addBankingTaskBtn,
            addConsultingTaskBtn,
            new Separator(),
            firmsLabel,
            firmSearchField,
            searchFirmsBtn,
            addFirmBtn,
            firmsListView,
            searchJobsBtn
        );

        return sidebar;
    }

    private void refreshFirmsList() {
        if (firmsListView != null) {
            refreshFirmsList(firmsListView);
        }
    }

    private void refreshFirmsList(ListView<String> listView) {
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
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Create Banking Task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        TextArea descriptionArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker();
        TextField bankField = new TextField();
        TextField positionField = new TextField();
        ComboBox<String> divisionCombo = new ComboBox<>();
        divisionCombo.getItems().addAll("Investment Banking", "Sales & Trading", "Asset Management", "Research");
        TextField productGroupField = new TextField();
        TextField coverageGroupField = new TextField();
        TextField locationField = new TextField();
        ComboBox<TaskPriority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(TaskPriority.values());
        priorityCombo.setValue(TaskPriority.MEDIUM);

        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Description:"), descriptionArea);
        grid.addRow(2, new Label("Due Date:"), dueDatePicker);
        grid.addRow(3, new Label("Bank:"), bankField);
        grid.addRow(4, new Label("Position:"), positionField);
        grid.addRow(5, new Label("Division:"), divisionCombo);
        grid.addRow(6, new Label("Product Group:"), productGroupField);
        grid.addRow(7, new Label("Coverage Group:"), coverageGroupField);
        grid.addRow(8, new Label("Location:"), locationField);
        grid.addRow(9, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && dueDatePicker.getValue() != null) {
                LocalDate localDate = dueDatePicker.getValue();
                Date dueDate = java.sql.Date.valueOf(localDate);
                
                BankingTask task = new BankingTask(
                    titleField.getText(),
                    descriptionArea.getText(),
                    dueDate,
                    bankField.getText(),
                    positionField.getText(),
                    divisionCombo.getValue(),
                    productGroupField.getText(),
                    coverageGroupField.getText(),
                    locationField.getText(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList();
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
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-border-color: #3a3a3a; -fx-border-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 5, 0, 0, 0);");

        Label titleLabel = new Label(job.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: white;");
        
        Label companyLabel = new Label("Company: " + job.getCompany());
        Label locationLabel = new Label("Location: " + job.getLocation());
        Label divisionLabel = new Label("Division: " + job.getDivision());
        Label positionLabel = new Label("Position Type: " + job.getPositionType());
        Label sourceLabel = new Label("Source: " + job.getSource());
        
        // Add deadline if available
        if (job.getDeadline() != null) {
            Label deadlineLabel = new Label("Deadline: " + job.getDeadline());
            deadlineLabel.setStyle("-fx-text-fill: #ff9900;"); // Orange color for emphasis
            card.getChildren().add(deadlineLabel);
        }
        
        Hyperlink applicationLink = new Hyperlink("Apply Now");
        applicationLink.setStyle("-fx-text-fill: #0099ff;");
        applicationLink.setOnAction(e -> {
            getHostServices().showDocument(job.getApplicationUrl());
        });

        Button addToTasksBtn = new Button("Add to Tasks");
        addToTasksBtn.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        addToTasksBtn.setOnAction(e -> convertJobListingToTask(job));

        card.getChildren().addAll(
            titleLabel,
            companyLabel,
            locationLabel,
            divisionLabel,
            positionLabel,
            sourceLabel,
            applicationLink,
            addToTasksBtn
        );

        return card;
    }

    private void showConsultingInterviewTaskDialog() {
        Dialog<Void> dialog = new Dialog<>();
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
        ComboBox<TaskPriority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(TaskPriority.values());
        priorityCombo.setValue(TaskPriority.MEDIUM);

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
                LocalDate localDate = dueDatePicker.getValue();
                Date dueDate = java.sql.Date.valueOf(localDate);
                
                ConsultingInterviewTask task = new ConsultingInterviewTask(
                    titleField.getText(),
                    descriptionArea.getText(),
                    dueDate,
                    companyField.getText(),
                    positionField.getText(),
                    practiceAreaCombo.getValue(),
                    interviewTypeCombo.getValue(),
                    locationField.getText(),
                    dresscodeField.getText(),
                    caseFormatCombo.getValue(),
                    presentationCheck.isSelected(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList();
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

    private void refreshTaskList() {
        taskList.getChildren().clear();
        for (Task task : taskManager.getAllTasks()) {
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

        card.getChildren().addAll(
            titleLabel,
            descriptionLabel,
            dueDateLabel,
            priorityLabel
        );

        return card;
    }

    private void showAddTaskDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Add New Task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        TextArea descriptionArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker();
        ComboBox<TaskPriority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(TaskPriority.values());
        priorityCombo.setValue(TaskPriority.MEDIUM);

        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Description:"), descriptionArea);
        grid.addRow(2, new Label("Due Date:"), dueDatePicker);
        grid.addRow(3, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && dueDatePicker.getValue() != null) {
                LocalDate localDate = dueDatePicker.getValue();
                Date dueDate = java.sql.Date.valueOf(localDate);
                
                Task task = new BasicTask(
                    titleField.getText(),
                    descriptionArea.getText(),
                    dueDate,
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList();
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
            deadline.getDate(),
            TaskPriority.HIGH
        );
        taskManager.addTask(task);
        refreshTaskList();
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
        Date dueDate;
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
                dueDate = null;
                
                for (java.text.SimpleDateFormat format : formats) {
                    try {
                        dueDate = format.parse(deadlineStr);
                        break;
                    } catch (java.text.ParseException e) {
                        // Try next format
                    }
                }
                
                if (dueDate == null) {
                    // If no format worked, default to 1 week from now
                    dueDate = new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000);
                }
            } catch (Exception e) {
                // If parsing fails, set due date to 1 week from now
                dueDate = new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000);
            }
        } else {
            // No deadline specified, set due date to 1 week from now
            dueDate = new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000);
        }

        Task task = new BasicTask(
            "Apply to " + job.getTitle() + " at " + job.getCompany(),
            description.toString(),
            dueDate,
            TaskPriority.HIGH
        );
        
        taskManager.addTask(task);
        refreshTaskList();
        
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
                return searchService.searchInternships(firm);
            }
        };

        searchTask.setOnSucceeded(e -> {
            List<JobListing> newListings = searchTask.getValue();
            firm.updateJobListings(newListings);
            showFirmDetails(firmName);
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
            refreshFirmsList();
        });
    }

    private void showEmailTaskDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Create Email Task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        TextArea descriptionArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker();
        TextField recipientField = new TextField();
        TextField subjectField = new TextField();
        TextArea contentArea = new TextArea();
        ComboBox<TaskPriority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(TaskPriority.values());
        priorityCombo.setValue(TaskPriority.MEDIUM);

        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Description:"), descriptionArea);
        grid.addRow(2, new Label("Due Date:"), dueDatePicker);
        grid.addRow(3, new Label("Recipient:"), recipientField);
        grid.addRow(4, new Label("Subject:"), subjectField);
        grid.addRow(5, new Label("Email Content:"), contentArea);
        grid.addRow(6, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && dueDatePicker.getValue() != null) {
                LocalDate localDate = dueDatePicker.getValue();
                Date dueDate = java.sql.Date.valueOf(localDate);
                
                EmailTask task = new EmailTask(
                    titleField.getText(),
                    descriptionArea.getText(),
                    dueDate,
                    recipientField.getText(),
                    subjectField.getText(),
                    contentArea.getText(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList();
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showApplicationTaskDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Create Application Task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        TextArea descriptionArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker();
        TextField companyField = new TextField();
        TextField positionField = new TextField();
        TextField locationField = new TextField();
        TextField applicationUrlField = new TextField();
        ComboBox<TaskPriority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(TaskPriority.values());
        priorityCombo.setValue(TaskPriority.HIGH);

        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Description:"), descriptionArea);
        grid.addRow(2, new Label("Due Date:"), dueDatePicker);
        grid.addRow(3, new Label("Company:"), companyField);
        grid.addRow(4, new Label("Position:"), positionField);
        grid.addRow(5, new Label("Location:"), locationField);
        grid.addRow(6, new Label("Application URL:"), applicationUrlField);
        grid.addRow(7, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && dueDatePicker.getValue() != null) {
                LocalDate localDate = dueDatePicker.getValue();
                Date dueDate = java.sql.Date.valueOf(localDate);
                
                ApplicationTask task = new ApplicationTask(
                    titleField.getText(),
                    descriptionArea.getText(),
                    dueDate,
                    companyField.getText(),
                    positionField.getText(),
                    locationField.getText(),
                    applicationUrlField.getText(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList();
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showInterviewTaskDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Create Interview Task");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField titleField = new TextField();
        TextArea descriptionArea = new TextArea();
        DatePicker dueDatePicker = new DatePicker();
        TextField companyField = new TextField();
        TextField positionField = new TextField();
        TextField locationField = new TextField();
        ComboBox<String> interviewTypeCombo = new ComboBox<>();
        interviewTypeCombo.getItems().addAll(
            "Technical", "Behavioral", "Case", "Fit", "Final Round", "Superday"
        );
        TextField interviewerField = new TextField();
        TextField dresscodeField = new TextField();
        ComboBox<TaskPriority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(TaskPriority.values());
        priorityCombo.setValue(TaskPriority.HIGH);

        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Description:"), descriptionArea);
        grid.addRow(2, new Label("Due Date:"), dueDatePicker);
        grid.addRow(3, new Label("Company:"), companyField);
        grid.addRow(4, new Label("Position:"), positionField);
        grid.addRow(5, new Label("Location:"), locationField);
        grid.addRow(6, new Label("Interview Type:"), interviewTypeCombo);
        grid.addRow(7, new Label("Interviewer:"), interviewerField);
        grid.addRow(8, new Label("Dress Code:"), dresscodeField);
        grid.addRow(9, new Label("Priority:"), priorityCombo);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK && dueDatePicker.getValue() != null) {
                LocalDate localDate = dueDatePicker.getValue();
                Date dueDate = java.sql.Date.valueOf(localDate);
                
                InterviewTask task = new InterviewTask(
                    titleField.getText(),
                    descriptionArea.getText(),
                    dueDate,
                    companyField.getText(),
                    positionField.getText(),
                    locationField.getText(),
                    interviewTypeCombo.getValue(),
                    interviewerField.getText(),
                    dresscodeField.getText(),
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                refreshTaskList();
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

    public static void main(String[] args) {
        launch(args);
    }
} 