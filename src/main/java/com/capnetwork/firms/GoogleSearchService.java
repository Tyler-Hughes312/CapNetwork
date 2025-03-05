package com.capnetwork.firms;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.InputStreamReader;
import org.json.JSONArray;
import org.json.JSONObject;

public class GoogleSearchService {
    private static final String API_URL = "https://www.googleapis.com/customsearch/v1";
    private String apiKey;
    private String searchEngineId;
    private Map<String, CachedSearchResult> searchCache;
    private long lastRequestTime = 0;
    private static final long MIN_REQUEST_INTERVAL = 1000; // Minimum 1 second between requests
    private static final long CACHE_DURATION = 3600000; // Cache results for 1 hour
    
    public GoogleSearchService() {
        loadCredentials();
        searchCache = new HashMap<>();
        testCredentials();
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

    private void testCredentials() {
        try {
            System.out.println("\nTesting Google Search API credentials...");
            System.out.println("API Key: " + apiKey);
            System.out.println("Search Engine ID: " + searchEngineId);
            
            String testQuery = "test";
            String urlString = String.format("%s?key=%s&cx=%s&q=%s&num=1", 
                API_URL, apiKey, searchEngineId, URLEncoder.encode(testQuery, StandardCharsets.UTF_8));
            
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            
            int responseCode = conn.getResponseCode();
            System.out.println("Test query response code: " + responseCode);
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                System.out.println("API credentials are valid and working!");
                
                // Read and print a sample of the response
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                
                JSONObject jsonResponse = new JSONObject(response.toString());
                System.out.println("Search API Response: " + jsonResponse.toString(2));
            } else {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = errorReader.readLine()) != null) {
                    errorResponse.append(line);
                }
                errorReader.close();
                
                System.out.println("Error testing credentials:");
                System.out.println(errorResponse.toString());
            }
            
            conn.disconnect();
        } catch (Exception e) {
            System.err.println("Error testing credentials: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<JobListing> searchInternships(Firm firm) {
        Set<JobListing> jobListings = new HashSet<>(); // Using HashSet to avoid duplicates
        
        try {
            // Combine all search terms into one query with OR operators
            String combinedQuery = String.format("(%s internship opportunities) OR " +
                                               "(%s \"summer analyst\" OR \"summer associate\") OR " +
                                               "(%s \"entry level\" OR \"new grad\" OR \"graduate program\")",
                                               firm.getName(), firm.getName(), firm.getName());
            
            jobListings.addAll(performSearch(combinedQuery, firm));
            
            // Add careers page listing if website exists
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
                    "All Divisions",
                    "Company Website",
                    new Date(),
                    true
                ));
            }
        } catch (IOException e) {
            System.err.println("Error searching for internships: " + e.getMessage());
        }
        
        return new ArrayList<>(jobListings);
    }

    private List<JobListing> performSearch(String query, Firm firm) throws IOException {
        // Check cache first
        String cacheKey = firm.getName() + "|" + query;
        CachedSearchResult cachedResult = searchCache.get(cacheKey);
        if (cachedResult != null && !cachedResult.isExpired()) {
            System.out.println("Debug - Using cached results for: " + query);
            return cachedResult.getResults();
        }

        // Rate limiting
        rateLimit();
        
        List<JobListing> listings = new ArrayList<>();
        
        // Modify query to focus on company website and exclude LinkedIn
        String siteQuery = "";
        if (firm.getWebsite() != null && !firm.getWebsite().isEmpty()) {
            String domain = firm.getWebsite().replaceAll("https?://", "").replaceAll("www\\.", "").split("/")[0];
            siteQuery = " site:" + domain + " -site:linkedin.com";
        }
        
        String encodedQuery = URLEncoder.encode(query + siteQuery, StandardCharsets.UTF_8);
        String urlString = String.format("%s?key=%s&cx=%s&q=%s&num=10&fields=items(title,link,snippet)", 
            API_URL, apiKey, searchEngineId, encodedQuery);

        System.out.println("Debug - Using API Key: " + apiKey);
        System.out.println("Debug - Using Search Engine ID: " + searchEngineId);
        System.out.println("Debug - Query: " + query + siteQuery);

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Referer", "http://localhost");

        int responseCode = conn.getResponseCode();
        System.out.println("Debug - Response Code: " + responseCode);
        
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
                    
                    // Skip if it's a LinkedIn result
                    if (link.toLowerCase().contains("linkedin.com")) {
                        continue;
                    }
                    
                    // Only add if it's likely an internship posting
                    if (isInternshipPosting(title, snippet)) {
                        JobListing job = new JobListing(
                            title,
                            firm.getName(),
                            extractLocation(snippet),
                            snippet,
                            link,
                            extractDeadline(snippet),
                            extractPositionType(title, snippet),
                            extractDivision(title, snippet, firm),
                            determineSource(link),
                            new Date(),
                            true
                        );
                        listings.add(job);
                    }
                }
            }
            
            // Cache the results
            searchCache.put(cacheKey, new CachedSearchResult(listings));
            
        } else {
            handleErrorResponse(conn, responseCode);
        }

        conn.disconnect();
        return listings;
    }

    private void handleErrorResponse(HttpURLConnection conn, int responseCode) throws IOException {
        BufferedReader errorReader = new BufferedReader(
            new InputStreamReader(conn.getErrorStream())
        );
        StringBuilder errorResponse = new StringBuilder();
        String line;
        while ((line = errorReader.readLine()) != null) {
            errorResponse.append(line);
        }
        errorReader.close();
        
        String errorMessage = errorResponse.toString();
        System.err.println("API Error Response: " + errorMessage);
        
        if (errorMessage.contains("API key not valid")) {
            throw new IOException("Invalid API key. Please check your GoogleSearchAPI.txt file and ensure the API key is correct and enabled in the Google Cloud Console.");
        }
        
        throw new IOException("API request failed with response code: " + responseCode);
    }

    private void rateLimit() {
        long currentTime = System.currentTimeMillis();
        long timeSinceLastRequest = currentTime - lastRequestTime;
        
        if (timeSinceLastRequest < MIN_REQUEST_INTERVAL) {
            try {
                Thread.sleep(MIN_REQUEST_INTERVAL - timeSinceLastRequest);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        lastRequestTime = System.currentTimeMillis();
    }

    private static class CachedSearchResult {
        private final List<JobListing> results;
        private final long timestamp;
        
        public CachedSearchResult(List<JobListing> results) {
            this.results = new ArrayList<>(results);
            this.timestamp = System.currentTimeMillis();
        }
        
        public List<JobListing> getResults() {
            return new ArrayList<>(results);
        }
        
        public boolean isExpired() {
            return System.currentTimeMillis() - timestamp > CACHE_DURATION;
        }
    }

    private String determineSource(String url) {
        url = url.toLowerCase();
        if (url.contains("linkedin.com")) return "LinkedIn";
        if (url.contains("indeed.com")) return "Indeed";
        if (url.contains("glassdoor.com")) return "Glassdoor";
        if (url.contains("handshake.com")) return "Handshake";
        return "Company Website";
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
        return "Ongoing";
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
            "Chicago", "Boston", "Los Angeles", "Houston", "Dallas",
            "Seattle", "Miami", "Atlanta", "Philadelphia", "Washington DC"
        };
        
        for (String location : commonLocations) {
            if (description.contains(location)) {
                return location;
            }
        }
        return "Various Locations";
    }

    private String extractDivision(String title, String description, Firm firm) {
        String text = (title + " " + description).toLowerCase();
        if (text.contains("investment banking")) return "Investment Banking";
        if (text.contains("sales and trading")) return "Sales & Trading";
        if (text.contains("research")) return "Research";
        if (text.contains("asset management")) return "Asset Management";
        if (text.contains("private equity")) return "Private Equity";
        if (text.contains("wealth management")) return "Wealth Management";
        if (text.contains("technology")) return "Technology";
        if (text.contains("operations")) return "Operations";
        if (text.contains("risk")) return "Risk Management";
        if (text.contains("compliance")) return "Compliance";
        return "All Divisions"; // Default division if none specified
    }
} 