package com.capnetwork.ui;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import com.capnetwork.tasks.Task;
import com.capnetwork.tasks.BasicTask;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.application.Platform;
import com.capnetwork.ui.TaskManager;

public class CalendarTab extends Tab {
    private GridPane calendarGrid;
    private YearMonth currentYearMonth;
    private Label monthYearLabel;
    private TaskManager taskManager;
    private VBox taskDetailsPane;
    private LocalDate selectedDate;

    public CalendarTab(TaskManager taskManager) {
        this.taskManager = taskManager;
        setText("Calendar");
        setClosable(false);
        
        // Initialize current date
        currentYearMonth = YearMonth.now();
        
        // Create main layout
        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(20));
        mainLayout.setStyle("-fx-background-color: transparent;");
        
        // Create calendar controls
        HBox controls = createControls();
        
        // Create calendar grid
        calendarGrid = new GridPane();
        calendarGrid.setHgap(5);
        calendarGrid.setVgap(5);
        calendarGrid.getStyleClass().add("calendar-grid");
        
        // Create task details pane
        taskDetailsPane = new VBox(10);
        taskDetailsPane.setPadding(new Insets(10));
        taskDetailsPane.getStyleClass().add("card");
        taskDetailsPane.setMinWidth(300);
        taskDetailsPane.setStyle("-fx-background-color: #2a2a2a;");
        
        // Add initial message to task details pane
        Label initialMsg = new Label("Select a date to view or add tasks");
        initialMsg.setStyle("-fx-text-fill: white; -fx-font-style: italic;");
        taskDetailsPane.getChildren().add(initialMsg);
        
        // Create split pane for calendar and task details
        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(new VBox(10, controls, calendarGrid), taskDetailsPane);
        splitPane.setDividerPositions(0.7);
        
        mainLayout.getChildren().add(splitPane);
        setContent(mainLayout);
        
        // Add listener for task changes
        taskManager.addTaskChangeListener(() -> {
            Platform.runLater(() -> {
                populateCalendar();
                if (selectedDate != null) {
                    showTaskDetails(selectedDate, taskManager.getTasksForDate(selectedDate));
                }
            });
        });
        
        // Initial calendar population
        populateCalendar();
    }

    private HBox createControls() {
        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER);
        
        Button prevMonth = new Button("←");
        prevMonth.setOnAction(e -> {
            currentYearMonth = currentYearMonth.minusMonths(1);
            populateCalendar();
        });
        
        monthYearLabel = new Label();
        monthYearLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Button nextMonth = new Button("→");
        nextMonth.setOnAction(e -> {
            currentYearMonth = currentYearMonth.plusMonths(1);
            populateCalendar();
        });
        
        Button today = new Button("Today");
        today.setOnAction(e -> {
            currentYearMonth = YearMonth.now();
            populateCalendar();
        });
        
        controls.getChildren().addAll(prevMonth, monthYearLabel, nextMonth, today);
        return controls;
    }

    private void populateCalendar() {
        calendarGrid.getChildren().clear();
        
        // Update month/year label
        monthYearLabel.setText(currentYearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        
        // Add day of week labels
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (int i = 0; i < 7; i++) {
            Label dayLabel = new Label(dayNames[i]);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");
            dayLabel.setAlignment(Pos.CENTER);
            calendarGrid.add(dayLabel, i, 0);
        }

        // Get date information
        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue() % 7;
        int daysInMonth = currentYearMonth.lengthOfMonth();
        
        // Populate calendar
        int row = 1;
        int col = dayOfWeek;
        
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentYearMonth.atDay(day);
            VBox dayCell = createDayCell(date);
            
            calendarGrid.add(dayCell, col, row);
            
            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createDayCell(LocalDate date) {
        VBox cell = new VBox(2);
        cell.setPadding(new Insets(5));
        cell.setMinHeight(80);
        cell.setMinWidth(100);
        cell.getStyleClass().add("calendar-cell");
        cell.setStyle("-fx-border-color: #3a3a3a; -fx-border-radius: 5;");
        
        // Highlight current day
        if (date.equals(LocalDate.now())) {
            cell.setStyle(cell.getStyle() + "; -fx-background-color: rgba(0, 153, 255, 0.2); -fx-background-radius: 5;");
        }
        
        Label dayLabel = new Label(String.valueOf(date.getDayOfMonth()));
        dayLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");
        
        // Get tasks for this day
        List<Task> dayTasks = taskManager.getTasksForDate(date);
        
        VBox taskList = new VBox(2);
        for (Task task : dayTasks) {
            Label taskLabel = new Label("• " + task.getTitle());
            taskLabel.setStyle("-fx-text-fill: " + (task.isCompleted() ? "#28a745" : "#ffc107") + ";");
            taskLabel.setWrapText(true);
            taskList.getChildren().add(taskLabel);
        }
        
        ScrollPane scrollPane = new ScrollPane(taskList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        scrollPane.setPrefViewportHeight(60);
        
        cell.getChildren().addAll(dayLabel, scrollPane);
        
        // Add click handler to show task details
        cell.setOnMouseClicked(e -> showTaskDetails(date, dayTasks));
        
        return cell;
    }

    private void showTaskDetails(LocalDate date, List<Task> tasks) {
        selectedDate = date; // Store the selected date
        taskDetailsPane.getChildren().clear();
        
        Label dateLabel = new Label(date.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        dateLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: white;");
        
        taskDetailsPane.getChildren().add(dateLabel);
        
        if (tasks.isEmpty()) {
            Label noTasksLabel = new Label("No tasks for this day");
            noTasksLabel.setStyle("-fx-text-fill: white; -fx-font-style: italic;");
            taskDetailsPane.getChildren().add(noTasksLabel);
        } else {
            for (Task task : tasks) {
                VBox taskCard = createTaskDetailCard(task);
                taskDetailsPane.getChildren().add(taskCard);
            }
        }
        
        Button addTaskBtn = new Button("Add Task");
        addTaskBtn.setMaxWidth(Double.MAX_VALUE);
        addTaskBtn.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        addTaskBtn.setOnAction(e -> showAddTaskDialog(date));
        
        taskDetailsPane.getChildren().add(addTaskBtn);
    }

    private VBox createTaskDetailCard(Task task) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-background-color: #333333; -fx-border-color: #3a3a3a; -fx-border-radius: 5;");
        
        Label titleLabel = new Label(task.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");
        
        Label descLabel = new Label(task.getDescription());
        descLabel.setStyle("-fx-text-fill: white;");
        descLabel.setWrapText(true);
        
        Label priorityLabel = new Label("Priority: " + task.getPriority());
        priorityLabel.setStyle("-fx-text-fill: white;");
        
        Label statusLabel = new Label("Status: " + (task.isCompleted() ? "Completed" : "Pending"));
        statusLabel.setStyle("-fx-text-fill: " + (task.isCompleted() ? "#28a745" : "#ffc107"));
        
        Button toggleBtn = new Button(task.isCompleted() ? "Mark Incomplete" : "Mark Complete");
        toggleBtn.setStyle("-fx-background-color: " + (task.isCompleted() ? "#dc3545" : "#28a745") + "; -fx-text-fill: white;");
        toggleBtn.setOnAction(e -> {
            task.setCompleted(!task.isCompleted());
            // The calendar and details will update automatically through the task change listener
        });
        
        card.getChildren().addAll(titleLabel, descLabel, priorityLabel, statusLabel, toggleBtn);
        return card;
    }

    private void showAddTaskDialog(LocalDate date) {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle("Add Task");
        dialog.setHeaderText("Create a new task for " + date.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        TextField titleField = new TextField();
        TextArea descriptionArea = new TextArea();
        ComboBox<Task.Priority> priorityCombo = new ComboBox<>();
        priorityCombo.getItems().addAll(Task.Priority.values());
        priorityCombo.setValue(Task.Priority.MEDIUM);
        
        grid.addRow(0, new Label("Title:"), titleField);
        grid.addRow(1, new Label("Description:"), descriptionArea);
        grid.addRow(2, new Label("Priority:"), priorityCombo);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                Task task = new BasicTask(
                    titleField.getText(),
                    descriptionArea.getText(),
                    date,
                    priorityCombo.getValue()
                );
                taskManager.addTask(task);
                populateCalendar();
                showTaskDetails(date, taskManager.getTasksForDate(date));
                return task;
            }
            return null;
        });
        
        dialog.showAndWait();
    }
} 