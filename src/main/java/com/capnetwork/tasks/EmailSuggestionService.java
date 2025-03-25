package com.capnetwork.tasks;

import com.capnetwork.firms.OpenRouterService;
import com.capnetwork.firms.ResumeManager;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.IOException;

public class EmailSuggestionService {
    private final OpenRouterService openRouterService;
    private final ResumeManager resumeManager;

    public EmailSuggestionService() {
        this.openRouterService = new OpenRouterService();
        this.resumeManager = new ResumeManager(openRouterService);
    }

    public String generateEmailSuggestion(EmailTask task) {
        try {
            StringBuilder promptBuilder = new StringBuilder();
            promptBuilder.append("Generate a professional email with the following requirements:\n");
            promptBuilder.append("1. Format the email properly without any markdown or special characters\n");
            promptBuilder.append("2. Use proper line spacing (single line between paragraphs)\n");
            promptBuilder.append("3. Include an appropriate subject line\n");
            promptBuilder.append("4. Use proper email signature\n\n");
            
            // Add resume context if available
            if (resumeManager.hasStoredResume()) {
                JSONObject resumeAnalysis = resumeManager.getResumeAnalysis();
                if (resumeAnalysis != null) {
                    promptBuilder.append("Use the following information about me in the email:\n");
                    
                    // Add name
                    String name = resumeAnalysis.optString("name", "");
                    if (!name.isEmpty()) {
                        promptBuilder.append("My name: ").append(name).append("\n");
                    }
                    
                    // Add relevant experience based on email category
                    if (resumeAnalysis.has("experience")) {
                        JSONArray experience = resumeAnalysis.getJSONArray("experience");
                        if (experience.length() > 0) {
                            promptBuilder.append("\nRelevant experience:\n");
                            for (int i = 0; i < Math.min(3, experience.length()); i++) {
                                Object exp = experience.opt(i);
                                if (exp != null) {
                                    promptBuilder.append("- ").append(exp.toString()).append("\n");
                                }
                            }
                        }
                    }
                    
                    // Add education
                    if (resumeAnalysis.has("education")) {
                        JSONArray education = resumeAnalysis.getJSONArray("education");
                        if (education.length() > 0) {
                            promptBuilder.append("\nEducation:\n");
                            for (int i = 0; i < education.length(); i++) {
                                Object edu = education.opt(i);
                                if (edu != null) {
                                    promptBuilder.append("- ").append(edu.toString()).append("\n");
                                }
                            }
                        }
                    }
                    
                    // Add skills if relevant
                    if ((task.getCategory() == EmailTask.EmailCategory.NETWORKING ||
                         task.getCategory() == EmailTask.EmailCategory.INTERVIEW) &&
                        resumeAnalysis.has("skills")) {
                        JSONArray skills = resumeAnalysis.getJSONArray("skills");
                        if (skills.length() > 0) {
                            promptBuilder.append("\nRelevant skills:\n");
                            for (int i = 0; i < Math.min(5, skills.length()); i++) {
                                Object skill = skills.opt(i);
                                if (skill != null) {
                                    promptBuilder.append("- ").append(skill.toString()).append("\n");
                                }
                            }
                        }
                    }
                }
            }
            
            // Add email task specific details
            promptBuilder.append("\nEmail details:\n");
            promptBuilder.append("Recipient: ").append(task.getRecipient()).append("\n");
            promptBuilder.append("Category: ").append(task.getCategory()).append("\n");
            if (task.getDescription() != null && !task.getDescription().isEmpty()) {
                promptBuilder.append("Context: ").append(task.getDescription()).append("\n");
            }
            
            promptBuilder.append("\nRespond with a JSON object containing 'subject' and 'content' fields. The content should be properly formatted without any special characters or markdown.");
            
            String response = openRouterService.askQuestion(promptBuilder.toString());
            
            try {
                // Parse the JSON response
                JSONObject jsonResponse = new JSONObject(response);
                String subject = jsonResponse.optString("subject", "");
                String content = jsonResponse.optString("content", "")
                    .replace("\\n", "\n")  // Replace escaped newlines
                    .replaceAll("(?m)^\\s+$", "")  // Remove empty lines with whitespace
                    .replaceAll("\n{3,}", "\n\n");  // Replace multiple newlines with double newlines
                
                // Format the email with proper structure
                StringBuilder formattedEmail = new StringBuilder();
                formattedEmail.append("Subject: ").append(subject).append("\n\n");
                formattedEmail.append(content);
                
                return formattedEmail.toString();
            } catch (Exception e) {
                // If JSON parsing fails, return the raw response after cleaning
                return response.replace("\\n", "\n")
                             .replaceAll("(?m)^\\s+$", "")
                             .replaceAll("\n{3,}", "\n\n");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate email suggestion: " + e.getMessage(), e);
        }
    }
} 