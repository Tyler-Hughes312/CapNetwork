package com.capnetwork.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.application.Platform;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.File;
import java.util.Map;
import com.capnetwork.ai.OpenRouterService;
import com.capnetwork.services.ResumeManager;
import com.capnetwork.tasks.EmailTask;
import com.capnetwork.tasks.EmailTask.EmailCategory;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.prefs.Preferences;

public class QATab extends Tab {
    private static QATab instance;
    private final OpenRouterService aiService;
    private final ResumeManager resumeManager;
    private final VBox chatBox;
    private final TextArea inputArea;
    private final ScrollPane scrollPane;
    private Label resumeStatusLabel;
    private StringBuilder contextBuilder;
    private TextFlow currentResponseFlow;
    private Text currentResponseContent;
    private VBox currentMessageBox;
    private Map<String, String> userProfile;
    private static final String PREF_NODE = "com.capnetwork.qa";
    private Preferences prefs;

    public QATab() {
        instance = this;
        setText("Q&A Assistant");
        setClosable(false);
        aiService = new OpenRouterService();
        aiService.setResponseCallback(new OpenRouterService.ResponseCallback() {
            @Override
            public void onPartialResponse(String text) {
                Platform.runLater(() -> {
                    if (currentResponseContent != null) {
                        currentResponseContent.setText(currentResponseContent.getText() + text);
                        scrollPane.setVvalue(1.0);
                    }
                });
            }

            @Override
            public void onComplete() {
                Platform.runLater(() -> {
                    currentResponseFlow = null;
                    currentResponseContent = null;
                    currentMessageBox = null;
                });
            }

            @Override
            public void onError(String error) {
                Platform.runLater(() -> {
                    if (currentMessageBox != null) {
                        chatBox.getChildren().remove(currentMessageBox);
                    }
                    addErrorMessage(error);
                });
            }
        });
        resumeManager = new ResumeManager(aiService);
        contextBuilder = new StringBuilder();
        
        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(10));
        mainLayout.setStyle("-fx-background-color: transparent;");
        
        VBox resumeSection = createResumeSection();
        
        chatBox = new VBox(10);
        chatBox.setPadding(new Insets(10));
        chatBox.setMaxWidth(Double.MAX_VALUE);
        
        scrollPane = new ScrollPane(chatBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPrefViewportHeight(400);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        inputArea = new TextArea();
        inputArea.setPromptText("Ask a question about finance, careers, or job search...");
        inputArea.setPrefRowCount(3);
        inputArea.setWrapText(true);
        
        Button sendButton = new Button("Ask");
        sendButton.setDefaultButton(true);
        sendButton.setOnAction(e -> handleQuestion());
        
        HBox inputContainer = new HBox(10);
        inputContainer.getChildren().addAll(inputArea, sendButton);
        HBox.setHgrow(inputArea, Priority.ALWAYS);
        
        mainLayout.getChildren().addAll(resumeSection, scrollPane, inputContainer);
        
        addSystemMessage("Welcome! I'm your AI assistant. I can help you with:\n" +
                        "• Questions about finance and banking careers\n" +
                        "• Job search strategies and interview preparation\n" +
                        "• Understanding different roles and positions\n" +
                        "• Industry insights and trends\n\n" +
                        "What would you like to know?");
        
        setContent(mainLayout);
        testConnection();
        loadResumeAnalysis();
        
        prefs = Preferences.userRoot().node(PREF_NODE);
    }

    public static QATab getInstance() {
        if (instance == null) {
            instance = new QATab();
        }
        return instance;
    }

    private VBox createResumeSection() {
        VBox resumeSection = new VBox(10);
        resumeSection.setPadding(new Insets(10));
        resumeSection.setStyle("-fx-background-color: #2a2a2a; -fx-background-radius: 5;");
        
        Label titleLabel = new Label("Resume Analysis");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        
        resumeStatusLabel = new Label("No resume uploaded");
        resumeStatusLabel.setStyle("-fx-text-fill: #6c757d;");
        
        Button uploadButton = new Button("Upload Resume");
        uploadButton.setOnAction(e -> handleResumeUpload());
        
        resumeSection.getChildren().addAll(titleLabel, resumeStatusLabel, uploadButton);
        return resumeSection;
    }

    public void updateUserProfile(Map<String, String> profile) {
        this.userProfile = profile;
        System.out.println("QA Tab received profile update: " + profile);
        
        // Update context with profile information
        if (profile != null) {
            contextBuilder.append("\nUser Profile:\n");
            contextBuilder.append("Name: ").append(profile.get("name")).append("\n");
            contextBuilder.append("Education: ").append(profile.get("educationLevel"))
                        .append(" in ").append(profile.get("major"))
                        .append(" from ").append(profile.get("university")).append("\n");
            contextBuilder.append("Contact: ").append(profile.get("email"))
                        .append(", ").append(profile.get("phone")).append("\n");
        }
    }

    private void handleResumeUpload() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Resume");
        fileChooser.getExtensionFilters().add(
            new ExtensionFilter("PDF Files", "*.pdf")
        );
        
        File file = fileChooser.showOpenDialog(getTabPane().getScene().getWindow());
        if (file != null) {
            addSystemMessage("Analyzing your resume... Please wait.");
            resumeStatusLabel.setText("Analyzing resume...");
            resumeStatusLabel.setStyle("-fx-text-fill: #007bff;");
            
            Thread thread = new Thread(() -> {
                try {
                    resumeManager.saveResume(file);
                    Platform.runLater(() -> {
                        loadResumeAnalysis();
                        addSystemMessage("Resume analysis complete! I can now provide personalized advice based on your experience.");
                        resumeStatusLabel.setText("Resume analyzed successfully");
                        resumeStatusLabel.setStyle("-fx-text-fill: #28a745;");
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        addErrorMessage("Failed to process resume: " + e.getMessage());
                        resumeStatusLabel.setText("Failed to analyze resume");
                        resumeStatusLabel.setStyle("-fx-text-fill: #dc3545;");
                    });
                }
            });
            thread.setDaemon(true);
            thread.start();
        }
    }

    private void loadResumeAnalysis() {
        if (!resumeManager.hasStoredResume()) {
            resumeStatusLabel.setText("No resume uploaded");
            resumeStatusLabel.setStyle("-fx-text-fill: #6c757d;");
            contextBuilder.setLength(0);
            return;
        }
        
        try {
            JSONObject analysis = resumeManager.getResumeAnalysis();
            if (analysis != null) {
                resumeStatusLabel.setText("Resume loaded");
                resumeStatusLabel.setStyle("-fx-text-fill: #28a745;");
                
                contextBuilder.setLength(0);
                contextBuilder.append("Resume Information:\n");
                
                String name = analysis.optString("name", "Not found");
                contextBuilder.append("Name: ").append(name).append("\n\n");
                
                contextBuilder.append("Skills: ");
                JSONArray skills = analysis.optJSONArray("skills");
                if (skills != null && skills.length() > 0) {
                    for (int i = 0; i < skills.length(); i++) {
                        if (i > 0) contextBuilder.append(", ");
                        contextBuilder.append(skills.optString(i, ""));
                    }
                }
                contextBuilder.append("\n\n");
                
                contextBuilder.append("Experience:\n");
                JSONArray experience = analysis.optJSONArray("experience");
                if (experience != null && experience.length() > 0) {
                    for (int i = 0; i < experience.length(); i++) {
                        contextBuilder.append("• ").append(experience.optString(i, "")).append("\n");
                    }
                }
                contextBuilder.append("\n");
                
                contextBuilder.append("Education:\n");
                JSONArray education = analysis.optJSONArray("education");
                if (education != null && education.length() > 0) {
                    for (int i = 0; i < education.length(); i++) {
                        contextBuilder.append("• ").append(education.optString(i, "")).append("\n");
                    }
                }
                
                StringBuilder message = new StringBuilder("I've analyzed your resume. Here's what I found:\n\n");
                message.append("Name: ").append(name).append("\n\n");
                
                message.append("Skills:\n");
                if (skills != null && skills.length() > 0) {
                    for (int i = 0; i < skills.length(); i++) {
                        message.append("• ").append(skills.optString(i, "")).append("\n");
                    }
                } else {
                    message.append("• No skills listed\n");
                }
                message.append("\n");
                
                message.append("Experience:\n");
                if (experience != null && experience.length() > 0) {
                    for (int i = 0; i < experience.length(); i++) {
                        message.append("• ").append(experience.optString(i, "")).append("\n");
                    }
                } else {
                    message.append("• No experience listed\n");
                }
                message.append("\n");
                
                message.append("Education:\n");
                if (education != null && education.length() > 0) {
                    for (int i = 0; i < education.length(); i++) {
                        message.append("• ").append(education.optString(i, "")).append("\n");
                    }
                } else {
                    message.append("• No education listed\n");
                }
                
                addSystemMessage(message.toString());
            }
        } catch (Exception e) {
            resumeStatusLabel.setText("Error loading resume");
            resumeStatusLabel.setStyle("-fx-text-fill: #dc3545;");
            addErrorMessage("Failed to load resume analysis: " + e.getMessage());
            contextBuilder.setLength(0);
        }
    }

    private void testConnection() {
        Thread thread = new Thread(() -> {
            try {
                aiService.testConnection();
            } catch (Exception e) {
                Platform.runLater(() -> {
                    addErrorMessage("Failed to connect to AI service: " + e.getMessage() + 
                                  "\nPlease check your OpenRouter API key and internet connection.");
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void handleQuestion() {
        String question = inputArea.getText().trim();
        if (question.isEmpty()) {
            return;
        }
        
        addUserMessage(question);
        inputArea.clear();
        
        currentResponseFlow = new TextFlow();
        Text prefix = new Text("AI: ");
        prefix.setStyle("-fx-font-weight: bold;");
        currentResponseContent = new Text("");
        currentResponseContent.setStyle("-fx-wrap-text: true;");
        currentResponseFlow.getChildren().addAll(prefix, currentResponseContent);
        currentResponseFlow.setMaxWidth(Double.MAX_VALUE);
        
        currentMessageBox = new VBox(currentResponseFlow);
        currentMessageBox.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-background-radius: 5;");
        currentMessageBox.setMaxWidth(Double.MAX_VALUE);
        chatBox.getChildren().add(currentMessageBox);
        
        Thread thread = new Thread(() -> {
            try {
                StringBuilder promptBuilder = new StringBuilder();
                
                if (contextBuilder.length() > 0) {
                    promptBuilder.append("You are an AI assistant with access to the following information. ")
                               .append("Use this information to provide personalized advice:\n\n")
                               .append(contextBuilder.toString())
                               .append("\nNow, please answer this question while considering the above information when relevant: ");
                }
                
                promptBuilder.append(question);
                
                aiService.askQuestion(promptBuilder.toString());
            } catch (Exception e) {
                Platform.runLater(() -> {
                    if (currentMessageBox != null) {
                        chatBox.getChildren().remove(currentMessageBox);
                    }
                    String errorMessage = e.getMessage();
                    if (errorMessage.contains("402")) {
                        errorMessage = "Insufficient credits. Please add credits to your OpenRouter account.";
                    } else if (errorMessage.contains("429")) {
                        errorMessage = "Rate limit exceeded. Please wait a moment before trying again.";
                    }
                    addErrorMessage("Sorry, I encountered an error: " + errorMessage);
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void addUserMessage(String message) {
        TextFlow messageFlow = new TextFlow();
        Text prefix = new Text("You: ");
        prefix.setStyle("-fx-font-weight: bold;");
        Text content = new Text(message);
        content.setStyle("-fx-wrap-text: true;");
        messageFlow.getChildren().addAll(prefix, content);
        messageFlow.setMaxWidth(Double.MAX_VALUE);
        
        VBox messageBox = new VBox(messageFlow);
        messageBox.setStyle("-fx-background-color: #3a3a3a; -fx-padding: 10; -fx-background-radius: 5;");
        messageBox.setMaxWidth(Double.MAX_VALUE);
        chatBox.getChildren().add(messageBox);
    }

    private void addSystemMessage(String message) {
        TextFlow messageFlow = new TextFlow();
        Text prefix = new Text("AI: ");
        prefix.setStyle("-fx-font-weight: bold;");
        Text content = new Text(message);
        content.setStyle("-fx-wrap-text: true;");
        messageFlow.getChildren().addAll(prefix, content);
        messageFlow.setMaxWidth(Double.MAX_VALUE);
        
        VBox messageBox = new VBox(messageFlow);
        messageBox.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-background-radius: 5;");
        messageBox.setMaxWidth(Double.MAX_VALUE);
        chatBox.getChildren().add(messageBox);
        
        scrollPane.setVvalue(1.0);
    }

    private void addErrorMessage(String message) {
        TextFlow messageFlow = new TextFlow();
        Text content = new Text(message);
        content.setStyle("-fx-fill: #dc3545; -fx-wrap-text: true;");
        messageFlow.getChildren().add(content);
        messageFlow.setMaxWidth(Double.MAX_VALUE);
        
        VBox messageBox = new VBox(messageFlow);
        messageBox.setStyle("-fx-background-color: #2a2a2a; -fx-padding: 10; -fx-background-radius: 5; -fx-border-color: #dc3545; -fx-border-radius: 5;");
        messageBox.setMaxWidth(Double.MAX_VALUE);
        chatBox.getChildren().add(messageBox);
        
        scrollPane.setVvalue(1.0);
    }
} 