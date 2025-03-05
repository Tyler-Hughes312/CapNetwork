package com.capnetwork.firms;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.io.InputStreamReader;
import org.json.JSONArray;
import org.json.JSONObject;

public class GoogleSearchService {
    private static final String API_URL = "https://www.googleapis.com/customsearch/v1";
    private String apiKey;
    private String searchEngineId;
    private static final String LINKEDIN_BASE_URL = "https://www.linkedin.com/jobs/search/?keywords=";
    
    public GoogleSearchService() {
        loadCredentials();
    }

    private void loadCredentials() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader("GoogleSearchAPI.txt"));
            String apiKeyLine = reader.readLine();
            String searchEngineIdLine = reader.readLine();
            reader.close();

            if (apiKeyLine != null && apiKeyLine.contains("=")) {
                this.apiKey = apiKeyLine.split("=")[1].trim();
            }
            if (searchEngineIdLine != null && searchEngineIdLine.contains("=")) {
                this.searchEngineId = searchEngineIdLine.split("=")[1].trim();
            }

            if (this.apiKey == null || this.apiKey.isEmpty() || this.searchEngineId == null || this.searchEngineId.isEmpty()) {
                throw new IOException("Invalid API credentials format");
            }
        } catch (IOException e) {
            System.err.println("Error loading Google Search API credentials: " + e.getMessage());
            throw new RuntimeException("Failed to load API credentials", e);
        }
    }

    public List<JobListing> searchInternships(Firm firm) {
        List<JobListing> jobListings = new ArrayList<>();
        
        // Create LinkedIn job search URL
        String linkedInUrl = LINKEDIN_BASE_URL + firm.getName().replace(" ", "%20");
        
        // Create a sample job listing for LinkedIn search
        jobListings.add(new JobListing(
            "Jobs at " + firm.getName(),
            firm.getName(),
            "Various Locations",
            "View all job opportunities at " + firm.getName(),
            linkedInUrl,
            "Ongoing",
            "Various Positions",
            "All Divisions",  // Default division name
            "LinkedIn",
            new Date(),
            true
        ));

        // If firm has a website, add a careers page listing
        if (firm.getWebsite() != null && !firm.getWebsite().isEmpty()) {
            String careersUrl = firm.getWebsite();
            if (!careersUrl.endsWith("/")) {
                careersUrl += "/";
            }
            careersUrl += "careers";

            jobListings.add(new JobListing(
                "Careers at " + firm.getName(),
                firm.getName(),
                "Various Locations",
                "View career opportunities directly on " + firm.getName() + "'s website",
                careersUrl,
                "Ongoing",
                "Various Positions",
                "All Divisions",  // Default division name
                "Company Website",
                new Date(),
                true
            ));
        }

        return jobListings;
    }

    private List<JobListing> performSearch(String query, Firm firm, boolean isLinkedIn) throws IOException {
        List<JobListing> listings = new ArrayList<>();
        
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        String urlString = String.format("%s?key=%s&cx=%s&q=%s&num=10", 
            API_URL, apiKey, searchEngineId, encodedQuery);

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");

        int responseCode = conn.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
            );
            StringBuilder response = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Parse JSON response
            JSONObject jsonResponse = new JSONObject(response.toString());
            if (jsonResponse.has("items")) {
                JSONArray items = jsonResponse.getJSONArray("items");
                
                for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    
                    String title = item.getString("title");
                    String link = item.getString("link");
                    String snippet = item.optString("snippet", "");
                    
                    // Only add if it's likely an internship posting
                    if (isInternshipPosting(title, snippet)) {
                        // Extract application deadline if available
                        String deadline = extractDeadline(snippet);
                        
                        // Clean up LinkedIn URL to ensure it's the direct job link
                        if (isLinkedIn && link.contains("linkedin.com")) {
                            link = cleanLinkedInUrl(link);
                        }
                        
                        JobListing job = new JobListing(
                            title,
                            firm.getName(),
                            extractLocation(snippet),
                            snippet,
                            link,
                            deadline, // Add deadline if found
                            extractPositionType(title, snippet),
                            extractDivision(title, snippet, firm),
                            isLinkedIn ? "LinkedIn" : 
                            query.contains("indeed.com") ? "Indeed" :
                            query.contains("glassdoor.com") ? "Glassdoor" : "Company Website",
                            new Date(),
                            true
                        );
                        listings.add(job);
                    }
                }
            } else {
                System.err.println("No search results found for query: " + query);
            }
        } else {
            BufferedReader errorReader = new BufferedReader(
                new InputStreamReader(conn.getErrorStream())
            );
            StringBuilder errorResponse = new StringBuilder();
            String line;
            while ((line = errorReader.readLine()) != null) {
                errorResponse.append(line);
            }
            errorReader.close();
            
            System.err.println("API Error Response: " + errorResponse.toString());
            throw new IOException("API request failed with response code: " + responseCode);
        }

        conn.disconnect();
        return listings;
    }

    private String cleanLinkedInUrl(String url) {
        // Ensure we have the direct job view URL
        if (url.contains("/jobs/view/")) {
            return url;
        }
        // Extract job ID if present in the URL
        if (url.contains("/jobs/search/")) {
            int jobIdIndex = url.indexOf("currentJobId=");
            if (jobIdIndex != -1) {
                String jobId = url.substring(jobIdIndex + 13);
                if (jobId.contains("&")) {
                    jobId = jobId.substring(0, jobId.indexOf("&"));
                }
                return "https://www.linkedin.com/jobs/view/" + jobId;
            }
        }
        return url;
    }

    private String extractDeadline(String description) {
        String lowercaseDesc = description.toLowerCase();
        String[] deadlineIndicators = {
            "deadline", "applications close", "closing date", "apply by",
            "applications due", "submit by", "deadline:"
        };
        
        for (String indicator : deadlineIndicators) {
            int index = lowercaseDesc.indexOf(indicator);
            if (index != -1) {
                // Try to extract the date that follows the indicator
                String afterIndicator = description.substring(index + indicator.length()).trim();
                // Look for date patterns (this is a simple example, could be enhanced)
                if (afterIndicator.matches(".*\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}.*")) {
                    return afterIndicator.substring(0, afterIndicator.indexOf(" ", 10));
                }
            }
        }
        return null;
    }

    private boolean isInternshipPosting(String title, String description) {
        String text = (title + " " + description).toLowerCase();
        return text.contains("intern") || 
               text.contains("internship") || 
               text.contains("summer analyst") || 
               text.contains("summer associate") ||
               text.contains("graduate program") ||
               text.contains("entry level") ||
               text.contains("new grad") ||
               text.contains("entry-level") ||
               text.contains("graduate position") ||
               text.contains("graduate role");
    }

    private String extractPositionType(String title, String description) {
        String text = (title + " " + description).toLowerCase();
        if (text.contains("summer analyst")) return "Summer Analyst";
        if (text.contains("summer associate")) return "Summer Associate";
        if (text.contains("intern") || text.contains("internship")) return "Intern";
        if (text.contains("graduate program")) return "Graduate Program";
        if (text.contains("new grad") || text.contains("entry level")) return "Entry Level";
        return "Intern"; // Default to Intern if no specific type is found
    }

    private String extractLocation(String description) {
        String[] commonLocations = {
            "New York", "London", "Hong Kong", "Singapore", "San Francisco",
            "Chicago", "Boston", "Los Angeles", "Tokyo", "Dubai",
            "Frankfurt", "Toronto", "Sydney", "Mumbai", "Shanghai",
            "Houston", "Dallas", "Miami", "Washington DC", "Seattle",
            "Austin", "Atlanta", "Charlotte", "Paris", "Amsterdam",
            "Remote", "Hybrid"
        };
        
        for (String location : commonLocations) {
            if (description.contains(location)) {
                if (description.toLowerCase().contains("hybrid") && !location.equals("Hybrid")) {
                    return location + " (Hybrid)";
                }
                if (description.toLowerCase().contains("remote") && !location.equals("Remote")) {
                    return location + " (Remote)";
                }
                return location;
            }
        }
        return "Location not specified";
    }

    private String extractDivision(String title, String description, Firm firm) {
        String text = (title + " " + description).toLowerCase();
        
        if (firm instanceof Bank) {
            // Banking divisions
            if (text.contains("investment banking") || text.contains("ibd")) return "Investment Banking";
            if (text.contains("sales and trading") || text.contains("s&t") || text.contains("markets")) return "Sales & Trading";
            if (text.contains("asset management") || text.contains("investment management")) return "Asset Management";
            if (text.contains("research") || text.contains("equity research")) return "Research";
            if (text.contains("capital markets")) return "Capital Markets";
            if (text.contains("private equity")) return "Private Equity";
            
            // Check firm-specific divisions
            for (String division : ((Bank) firm).getDivisions()) {
                if (text.contains(division.toLowerCase())) {
                    return division;
                }
            }
        } else if (firm instanceof ConsultingFirm) {
            // Consulting divisions
            if (text.contains("strategy")) return "Strategy";
            if (text.contains("operations")) return "Operations";
            if (text.contains("digital")) return "Digital";
            if (text.contains("technology")) return "Technology";
            if (text.contains("healthcare")) return "Healthcare";
            if (text.contains("financial services")) return "Financial Services";
            
            // Check firm-specific practice areas
            for (String area : ((ConsultingFirm) firm).getPracticeAreas()) {
                if (text.contains(area.toLowerCase())) {
                    return area;
                }
            }
        }
        
        return "General";
    }
} 