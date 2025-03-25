package com.capnetwork.services;

import java.io.*;
import java.nio.file.*;
import org.json.JSONObject;
import org.json.JSONArray;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import com.capnetwork.ai.OpenRouterService;

public class ResumeManager {
    private static final String RESUME_DIR = System.getProperty("user.home") + "/.capnetwork/resume";
    private static final String RESUME_FILE = RESUME_DIR + "/resume.pdf";
    private static final String ANALYSIS_FILE = RESUME_DIR + "/analysis.json";
    private final OpenRouterService aiService;
    private JSONObject cachedAnalysis;
    
    public ResumeManager(OpenRouterService aiService) {
        this.aiService = aiService;
        initializeDirectory();
        loadCachedAnalysis();
    }
    
    private void initializeDirectory() {
        try {
            Files.createDirectories(Paths.get(RESUME_DIR));
        } catch (IOException e) {
            throw new RuntimeException("Failed to create resume directory", e);
        }
    }
    
    private void loadCachedAnalysis() {
        try {
            if (Files.exists(Paths.get(ANALYSIS_FILE))) {
                String analysis = new String(Files.readAllBytes(Paths.get(ANALYSIS_FILE)));
                cachedAnalysis = new JSONObject(analysis);
            }
        } catch (Exception e) {
            System.err.println("Failed to load cached analysis: " + e.getMessage());
        }
    }
    
    public boolean hasStoredResume() {
        return Files.exists(Paths.get(RESUME_FILE)) && cachedAnalysis != null;
    }
    
    public void saveResume(File file) throws IOException {
        // Copy the resume file to our storage location
        Files.copy(file.toPath(), Paths.get(RESUME_FILE), StandardCopyOption.REPLACE_EXISTING);
        
        // Read the resume content
        String resumeContent = readResumeContent();
        
        // Analyze the resume using AI
        String prompt = "Analyze this resume and respond with ONLY a JSON object in this exact format:\n" +
                       "{\n" +
                       "  \"name\": \"candidate's full name as string\",\n" +
                       "  \"skills\": [\"skill1\", \"skill2\"],\n" +
                       "  \"experience\": [\"experience1\", \"experience2\"],\n" +
                       "  \"education\": [\"education1\", \"education2\"]\n" +
                       "}\n\n" +
                       "Do not include any other text before or after the JSON. Here's the resume:\n\n" + resumeContent;
        
        try {
            String analysis = aiService.askQuestion(prompt);
            
            // Clean and parse the JSON
            JSONObject jsonAnalysis = parseAndValidateJson(analysis);
            
            // Cache the analysis
            cachedAnalysis = jsonAnalysis;
            
            // Save the analysis
            Files.write(Paths.get(ANALYSIS_FILE), jsonAnalysis.toString(2).getBytes());
        } catch (Exception e) {
            throw new IOException("Failed to analyze resume: " + e.getMessage(), e);
        }
    }
    
    private JSONObject parseAndValidateJson(String response) throws IOException {
        try {
            // Try to find JSON in the response
            String jsonStr = extractJsonFromString(response);
            
            // Parse JSON
            JSONObject json = new JSONObject(jsonStr);
            
            // Validate structure
            if (!json.has("name") || !json.has("skills") || 
                !json.has("experience") || !json.has("education")) {
                throw new IOException("Missing required fields in analysis");
            }
            
            // Ensure arrays contain only strings
            ensureStringArray(json.getJSONArray("skills"));
            ensureStringArray(json.getJSONArray("experience"));
            ensureStringArray(json.getJSONArray("education"));
            
            return json;
        } catch (Exception e) {
            throw new IOException("Invalid JSON format: " + e.getMessage());
        }
    }
    
    private String extractJsonFromString(String text) throws IOException {
        text = text.trim();
        int start = text.indexOf("{");
        int end = text.lastIndexOf("}") + 1;
        
        if (start >= 0 && end > start) {
            return text.substring(start, end);
        }
        throw new IOException("No valid JSON found in response");
    }
    
    private void ensureStringArray(JSONArray array) throws IOException {
        for (int i = 0; i < array.length(); i++) {
            Object item = array.get(i);
            if (!(item instanceof String)) {
                array.put(i, item.toString());
            }
        }
    }
    
    public JSONObject getResumeAnalysis() {
        return cachedAnalysis;
    }
    
    private String readResumeContent() throws IOException {
        try (PDDocument document = PDDocument.load(new File(RESUME_FILE))) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            throw new IOException("Failed to read PDF content: " + e.getMessage(), e);
        }
    }
} 