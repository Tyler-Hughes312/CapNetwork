package com.capnetwork.dialogs;

import com.capnetwork.tasks.EmailTask;
import com.capnetwork.tasks.Task;
import com.capnetwork.firms.EmailSuggestionService;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.json.JSONObject;
import java.time.LocalDate;

public class EmailTaskDialog extends Dialog<EmailTask> {
    private final TextField titleField;
    private final TextArea descriptionArea;
    private final DatePicker dueDatePicker;
    private final ComboBox<Task.Priority> priorityComboBox;
    private final TextField recipientField;
    private final TextField subjectField;
    private final TextArea contentArea;
    private final ComboBox<EmailTask.EmailCategory> categoryComboBox;
    private final EmailSuggestionService emailSuggestionService;
    private final Button suggestButton;

    public EmailTaskDialog(EmailSuggestionService emailSuggestionService) {
        this.emailSuggestionService = emailSuggestionService;
        
        setTitle("Email Task");
        setHeaderText("Create a new email task");

        // Create the form grid
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Initialize fields
        titleField = new TextField();
        descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(2);
        dueDatePicker = new DatePicker(LocalDate.now());
        priorityComboBox = new ComboBox<>();
        priorityComboBox.getItems().addAll(Task.Priority.values());
        priorityComboBox.setValue(Task.Priority.MEDIUM);
        
        recipientField = new TextField();
        subjectField = new TextField();
        contentArea = new TextArea();
        contentArea.setPrefRowCount(5);
        
        categoryComboBox = new ComboBox<>();
        categoryComboBox.getItems().addAll(EmailTask.EmailCategory.values());
        categoryComboBox.setValue(EmailTask.EmailCategory.OTHER);
        
        suggestButton = new Button("Get AI Suggestion");
        suggestButton.setOnAction(e -> generateEmailSuggestion());

        // Add fields to grid
        int row = 0;
        grid.add(new Label("Title:"), 0, row);
        grid.add(titleField, 1, row);
        
        row++;
        grid.add(new Label("Description:"), 0, row);
        grid.add(descriptionArea, 1, row);
        
        row++;
        grid.add(new Label("Due Date:"), 0, row);
        grid.add(dueDatePicker, 1, row);
        
        row++;
        grid.add(new Label("Priority:"), 0, row);
        grid.add(priorityComboBox, 1, row);
        
        row++;
        grid.add(new Label("Category:"), 0, row);
        grid.add(categoryComboBox, 1, row);
        
        row++;
        grid.add(new Label("Recipient:"), 0, row);
        grid.add(recipientField, 1, row);
        
        row++;
        grid.add(new Label("Subject:"), 0, row);
        grid.add(subjectField, 1, row);
        
        row++;
        grid.add(new Label("Content:"), 0, row);
        VBox contentBox = new VBox(5);
        contentBox.getChildren().addAll(contentArea, suggestButton);
        grid.add(contentBox, 1, row);

        getDialogPane().setContent(grid);
        
        // Add buttons
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        // Enable/Disable save button depending on whether a title was entered
        Node saveButton = getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        // Add validation
        titleField.textProperty().addListener((observable, oldValue, newValue) -> {
            saveButton.setDisable(newValue.trim().isEmpty());
        });

        // Convert the result
        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new EmailTask(
                    recipientField.getText(),
                    subjectField.getText(),
                    contentArea.getText(),
                    dueDatePicker.getValue(),
                    priorityComboBox.getValue(),
                    categoryComboBox.getValue()
                );
            }
            return null;
        });
    }

    private void generateEmailSuggestion() {
        try {
            // Create a temporary email task with current values
            EmailTask tempTask = new EmailTask(
                recipientField.getText(),
                subjectField.getText(),
                contentArea.getText(),
                dueDatePicker.getValue(),
                priorityComboBox.getValue(),
                categoryComboBox.getValue()
            );

            // Show loading indicator
            suggestButton.setDisable(true);
            suggestButton.setText("Generating suggestion...");

            // Generate suggestion in background
            Thread thread = new Thread(() -> {
                try {
                    JSONObject suggestion = emailSuggestionService.generateEmailSuggestion(tempTask);
                    
                    // Update UI on FX thread
                    javafx.application.Platform.runLater(() -> {
                        subjectField.setText(suggestion.optString("subject", subjectField.getText()));
                        contentArea.setText(suggestion.optString("content", contentArea.getText()));
                        suggestButton.setDisable(false);
                        suggestButton.setText("Get AI Suggestion");
                    });
                } catch (Exception e) {
                    // Show error on FX thread
                    javafx.application.Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Error");
                        alert.setHeaderText("Failed to generate email suggestion");
                        alert.setContentText(e.getMessage());
                        alert.showAndWait();
                        
                        suggestButton.setDisable(false);
                        suggestButton.setText("Get AI Suggestion");
                    });
                }
            });
            thread.setDaemon(true);
            thread.start();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Failed to generate email suggestion");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            
            suggestButton.setDisable(false);
            suggestButton.setText("Get AI Suggestion");
        }
    }
} 