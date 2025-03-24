package com.capnetwork.firms;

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

public class QATab extends Tab {
    private final OpenRouterService aiService;
    private final ResumeManager resumeManager;
    private final VBox chatBox;
    private final TextArea inputArea;
    private final ScrollPane scrollPane;
    private Label resumeStatusLabel;
    private StringBuilder contextBuilder;
    
    public QATab() {
        setText("Q&A Assistant");
        aiService = new OpenRouterService();
        resumeManager = new ResumeManager(aiService);
        contextBuilder = new StringBuilder();
        
        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(10));
        
        VBox resumeSection = createResumeSection();
        
        chatBox = new VBox(10);
        chatBox.setPadding(new Insets(10));
        
        scrollPane = new ScrollPane(chatBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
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
    }
    
    private VBox createResumeSection() {
        VBox resumeSection = new VBox(10);
        resumeSection.setPadding(new Insets(10));
        resumeSection.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 5;");
        
        Label titleLabel = new Label("Resume Analysis");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        resumeStatusLabel = new Label("No resume uploaded");
        resumeStatusLabel.setStyle("-fx-text-fill: #6c757d;");
        
        Button uploadButton = new Button("Upload Resume");
        uploadButton.setOnAction(e -> handleResumeUpload());
        
        resumeSection.getChildren().addAll(titleLabel, resumeStatusLabel, uploadButton);
        return resumeSection;
    }
    
    private void handleResumeUpload() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Resume");
        fileChooser.getExtensionFilters().add(
            new ExtensionFilter("PDF Files", "*.pdf")
        );
        
        File file = fileChooser.showOpenDialog(getTabPane().getScene().getWindow());
        if (file != null) {
            // Show loading message
            addSystemMessage("Analyzing your resume... Please wait.");
            resumeStatusLabel.setText("Analyzing resume...");
            resumeStatusLabel.setStyle("-fx-text-fill: #007bff;");
            
            // Process resume in background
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
            contextBuilder.setLength(0); // Clear context if no resume
            return;
        }
        
        try {
            JSONObject analysis = resumeManager.getResumeAnalysis();
            if (analysis != null) {
                resumeStatusLabel.setText("Resume loaded");
                resumeStatusLabel.setStyle("-fx-text-fill: #28a745;");
                
                // Build context for AI
                contextBuilder.setLength(0); // Clear previous context
                contextBuilder.append("Resume Information:\n");
                
                // Add name
                String name = analysis.optString("name", "Not found");
                contextBuilder.append("Name: ").append(name).append("\n\n");
                
                // Add skills
                contextBuilder.append("Skills: ");
                JSONArray skills = analysis.optJSONArray("skills");
                if (skills != null && skills.length() > 0) {
                    for (int i = 0; i < skills.length(); i++) {
                        if (i > 0) contextBuilder.append(", ");
                        contextBuilder.append(skills.optString(i, ""));
                    }
                }
                contextBuilder.append("\n\n");
                
                // Add experience
                contextBuilder.append("Experience:\n");
                JSONArray experience = analysis.optJSONArray("experience");
                if (experience != null && experience.length() > 0) {
                    for (int i = 0; i < experience.length(); i++) {
                        contextBuilder.append("• ").append(experience.optString(i, "")).append("\n");
                    }
                }
                contextBuilder.append("\n");
                
                // Add education
                contextBuilder.append("Education:\n");
                JSONArray education = analysis.optJSONArray("education");
                if (education != null && education.length() > 0) {
                    for (int i = 0; i < education.length(); i++) {
                        contextBuilder.append("• ").append(education.optString(i, "")).append("\n");
                    }
                }
                contextBuilder.append("\n");
                
                // Display the analysis in chat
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
            contextBuilder.setLength(0); // Clear context on error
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
        
        // Add user question to chat
        addUserMessage(question);
        inputArea.clear();
        
        // Show typing indicator
        Text typingIndicator = new Text("AI is typing...");
        chatBox.getChildren().add(new TextFlow(typingIndicator));
        
        // Get AI response in background
        Thread thread = new Thread(() -> {
            try {
                // Build the complete prompt with resume context
                StringBuilder promptBuilder = new StringBuilder();
                
                // Add resume context if available
                if (contextBuilder.length() > 0) {
                    promptBuilder.append("You are an AI assistant with access to the following resume information. ")
                               .append("Use this information to provide personalized advice and answer questions about the candidate's background:\n\n")
                               .append(contextBuilder.toString())
                               .append("\nNow, please answer this question while considering the above resume information when relevant: ");
                }
                
                promptBuilder.append(question);
                
                String response = aiService.askQuestion(promptBuilder.toString());
                Platform.runLater(() -> {
                    // Remove typing indicator
                    chatBox.getChildren().remove(chatBox.getChildren().size() - 1);
                    // Add AI response
                    addSystemMessage(response);
                    // Scroll to bottom
                    scrollPane.setVvalue(1.0);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    // Remove typing indicator
                    chatBox.getChildren().remove(chatBox.getChildren().size() - 1);
                    // Show error message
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
        messageFlow.getChildren().addAll(prefix, content);
        
        VBox messageBox = new VBox(messageFlow);
        messageBox.setStyle("-fx-background-color: #e3f2fd; -fx-padding: 10; -fx-background-radius: 5;");
        chatBox.getChildren().add(messageBox);
    }
    
    private void addSystemMessage(String message) {
        TextFlow messageFlow = new TextFlow();
        Text prefix = new Text("AI: ");
        prefix.setStyle("-fx-font-weight: bold;");
        Text content = new Text(message);
        messageFlow.getChildren().addAll(prefix, content);
        
        VBox messageBox = new VBox(messageFlow);
        messageBox.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 10; -fx-background-radius: 5;");
        chatBox.getChildren().add(messageBox);
        
        // Scroll to bottom
        scrollPane.setVvalue(1.0);
    }
    
    private void addErrorMessage(String message) {
        TextFlow messageFlow = new TextFlow();
        Text content = new Text(message);
        content.setStyle("-fx-fill: red;");
        messageFlow.getChildren().add(content);
        
        VBox messageBox = new VBox(messageFlow);
        messageBox.setStyle("-fx-background-color: #ffebee; -fx-padding: 10; -fx-background-radius: 5;");
        chatBox.getChildren().add(messageBox);
        
        // Scroll to bottom
        scrollPane.setVvalue(1.0);
    }
} 