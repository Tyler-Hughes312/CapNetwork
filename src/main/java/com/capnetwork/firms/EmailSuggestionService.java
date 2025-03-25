package com.capnetwork.firms;

import com.capnetwork.tasks.EmailTask;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.IOException;

public class EmailSuggestionService {
    private final OpenRouterService aiService;
    private final ResumeManager resumeManager;

    public EmailSuggestionService(OpenRouterService aiService, ResumeManager resumeManager) {
        this.aiService = aiService;
        this.resumeManager = resumeManager;
    }

    public JSONObject generateEmailSuggestion(EmailTask emailTask) throws IOException {
        StringBuilder promptBuilder = new StringBuilder();
        
        // Add resume context if available
        if (resumeManager.hasStoredResume()) {
            JSONObject resumeAnalysis = resumeManager.getResumeAnalysis();
            promptBuilder.append("Using the following resume information to personalize the email:\n\n");
            
            // Add name
            String name = resumeAnalysis.optString("name", "Not found");
            promptBuilder.append("Name: ").append(name).append("\n\n");
            
            // Add relevant experience
            promptBuilder.append("Relevant Experience:\n");
            JSONArray experience = resumeAnalysis.optJSONArray("experience");
            if (experience != null && experience.length() > 0) {
                for (int i = 0; i < experience.length(); i++) {
                    promptBuilder.append("• ").append(experience.optString(i, "")).append("\n");
                }
            }
            promptBuilder.append("\n");
            
            // Add education
            promptBuilder.append("Education:\n");
            JSONArray education = resumeAnalysis.optJSONArray("education");
            if (education != null && education.length() > 0) {
                for (int i = 0; i < education.length(); i++) {
                    promptBuilder.append("• ").append(education.optString(i, "")).append("\n");
                }
            }
            promptBuilder.append("\n");
            
            // Add skills if relevant
            if (emailTask.getCategory() == EmailTask.EmailCategory.NETWORKING ||
                emailTask.getCategory() == EmailTask.EmailCategory.INTERVIEW) {
                promptBuilder.append("Skills:\n");
                JSONArray skills = resumeAnalysis.optJSONArray("skills");
                if (skills != null && skills.length() > 0) {
                    for (int i = 0; i < skills.length(); i++) {
                        promptBuilder.append("• ").append(skills.optString(i, "")).append("\n");
                    }
                }
                promptBuilder.append("\n");
            }
        }
        
        // Add the email task specific prompt
        promptBuilder.append(emailTask.generateAIPrompt());
        
        // Get AI suggestion
        String response = aiService.askQuestion(promptBuilder.toString());
        
        try {
            // Parse the JSON response
            JSONObject suggestion = new JSONObject(response);
            return suggestion;
        } catch (Exception e) {
            // If the response is not valid JSON, create a JSON object with the raw response
            JSONObject suggestion = new JSONObject();
            suggestion.put("subject", "Generated Subject");
            suggestion.put("content", response);
            return suggestion;
        }
    }
} 