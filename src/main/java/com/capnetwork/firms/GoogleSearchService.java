package com.capnetwork.firms;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

public class GoogleSearchService {
    private static final String SEARCH_API_ENDPOINT = "https://www.googleapis.com/customsearch/v1";
    private String apiKey;
    private String searchEngineId;
    
    public GoogleSearchService() {
        loadApiKey();
    }
    
    private void loadApiKey() {
        try {
            String filePath = System.getProperty("user.dir") + "/GoogleSearchAPI.txt";
            BufferedReader reader = new BufferedReader(new FileReader(filePath));
            String apiKeyLine = reader.readLine();
            String searchEngineIdLine = reader.readLine();
            reader.close();

            if (apiKeyLine != null && apiKeyLine.contains("=")) {
                this.apiKey = apiKeyLine.split("=")[1].trim();
            }
            
            if (searchEngineIdLine != null && searchEngineIdLine.contains("=")) {
                this.searchEngineId = searchEngineIdLine.split("=")[1].trim();
            }

            if (this.apiKey == null || this.apiKey.isEmpty() || 
                this.searchEngineId == null || this.searchEngineId.isEmpty()) {
                throw new IOException("Invalid API key or search engine ID format");
            }
        } catch (IOException e) {
            System.err.println("Error loading Google Search API credentials: " + e.getMessage());
            throw new RuntimeException("Failed to load API credentials", e);
        }
    }
    
    public List<JobListing> searchInternships(Firm firm) throws IOException {
        String query = URLEncoder.encode(firm.getName() + " internship careers jobs", StandardCharsets.UTF_8);
        String searchUrl = SEARCH_API_ENDPOINT + 
                          "?key=" + apiKey + 
                          "&cx=" + searchEngineId + 
                          "&q=" + query;
        
        URL url = new URL(searchUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        
        List<JobListing> listings = new ArrayList<>();
        
        if (conn.getResponseCode() == 200) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                
                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray items = jsonResponse.optJSONArray("items");
                
                if (items != null) {
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.getJSONObject(i);
                        String title = item.getString("title");
                        String link = item.getString("link");
                        String snippet = item.getString("snippet");
                        
                        // Only add if it looks like a job listing
                        if (isJobListing(title, snippet)) {
                            JobListing listing = new JobListing(title, link, snippet);
                            
                            // Set additional information
                            listing.setCompany(firm.getName());
                            
                            // Try to extract location from title or snippet
                            String location = extractLocation(title + " " + snippet);
                            if (location != null) {
                                listing.setLocation(location);
                            } else {
                                listing.setLocation(firm.getHeadquarters()); // Default to HQ
                            }
                            
                            // Try to extract division from title or snippet
                            String division = extractDivision(title + " " + snippet, firm);
                            if (division != null) {
                                listing.setDivision(division);
                            }
                            
                            // Set position type based on title and snippet
                            String positionType = extractPositionType(title + " " + snippet);
                            listing.setPositionType(positionType);
                            
                            listings.add(listing);
                        }
                    }
                }
            }
        } else {
            throw new IOException("Search request failed with code: " + conn.getResponseCode());
        }
        
        return listings;
    }
    
    private String extractLocation(String text) {
        text = text.toLowerCase();
        // Common locations in job listings
        String[] commonLocations = {
            "new york", "london", "hong kong", "singapore", "tokyo",
            "san francisco", "chicago", "boston", "los angeles", "washington dc",
            "frankfurt", "paris", "sydney", "toronto", "dubai"
        };
        
        for (String location : commonLocations) {
            if (text.contains(location.toLowerCase())) {
                return location.substring(0, 1).toUpperCase() + location.substring(1);
            }
        }
        return null;
    }
    
    private String extractDivision(String text, Firm firm) {
        text = text.toLowerCase();
        List<String> divisions = new ArrayList<>();
        
        if (firm instanceof Bank) {
            divisions.addAll(((Bank) firm).getDivisions());
        } else if (firm instanceof ConsultingFirm) {
            divisions.addAll(((ConsultingFirm) firm).getPracticeAreas());
        }
        
        for (String division : divisions) {
            if (text.contains(division.toLowerCase())) {
                return division;
            }
        }
        return null;
    }
    
    private String extractPositionType(String text) {
        text = text.toLowerCase();
        if (text.contains("intern") || text.contains("internship")) {
            return "Internship";
        } else if (text.contains("associate")) {
            return "Associate";
        } else if (text.contains("analyst")) {
            return "Analyst";
        } else if (text.contains("summer")) {
            return "Summer Program";
        } else if (text.contains("graduate")) {
            return "Graduate Program";
        } else {
            return "Full-time";
        }
    }
    
    private boolean isJobListing(String title, String snippet) {
        String combined = (title + " " + snippet).toLowerCase();
        return combined.contains("job") || 
               combined.contains("career") || 
               combined.contains("position") || 
               combined.contains("internship") || 
               combined.contains("opportunity");
    }
    
    public void testConnection() throws IOException {
        try {
            String query = URLEncoder.encode("test", StandardCharsets.UTF_8);
            String searchUrl = SEARCH_API_ENDPOINT + 
                             "?key=" + apiKey + 
                             "&cx=" + searchEngineId + 
                             "&q=" + query;
            
            URL url = new URL(searchUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            
            int responseCode = conn.getResponseCode();
            if (responseCode == 200) {
                System.out.println("Google Search API connection successful!");
            } else {
                throw new IOException("Connection test failed with code: " + responseCode);
            }
        } catch (Exception e) {
            System.err.println("Google Search API connection failed!");
            System.err.println("Error: " + e.getMessage());
            throw e;
        }
    }
} 