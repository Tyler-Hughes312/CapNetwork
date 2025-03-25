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

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.capnetwork.ui.CareerArea;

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
    
    public List<JobListing> searchJobs(CareerArea careerArea, String keywords, String location, String experienceLevel) {
        List<JobListing> jobs = new ArrayList<>();
        try {
            // Build search query
            StringBuilder query = new StringBuilder();
            
            // Add firm name if provided in keywords
            if (keywords != null && !keywords.isEmpty()) {
                // Get the firm from the registry
                Firm firm = FirmRegistry.getInstance().getFirmByName(keywords);
                if (firm != null && firm.getWebsite() != null && !firm.getWebsite().isEmpty()) {
                    // Use the firm's actual website
                    String website = firm.getWebsite();
                    // Remove http:// or https:// if present
                    website = website.replaceAll("^https?://", "");
                    // Remove www. if present
                    website = website.replaceAll("^www\\.", "");
                    query.append("site:").append(website).append(" ");
                } else {
                    // Fallback to general search if no firm found or no website
                    query.append(keywords).append(" ");
                }
            }
            
            // Add career area specific terms
            if (careerArea == CareerArea.INVESTMENT_BANKING) {
                query.append("careers jobs opportunities investment banking ");
            } else if (careerArea == CareerArea.CONSULTING) {
                query.append("careers jobs opportunities management consulting ");
            }
            
            // Add location if provided
            if (location != null && !location.isEmpty()) {
                query.append(location).append(" ");
            }
            
            // Add experience level if provided
            if (experienceLevel != null && !experienceLevel.isEmpty()) {
                query.append(experienceLevel).append(" ");
            }
            
            // Add job-specific terms
            query.append("open positions opportunities careers");
            
            // Use Google Custom Search API if credentials are available
            if (apiKey != null && !apiKey.isEmpty() && searchEngineId != null && !searchEngineId.isEmpty()) {
                String searchUrl = SEARCH_API_ENDPOINT + 
                                 "?key=" + apiKey + 
                                 "&cx=" + searchEngineId + 
                                 "&q=" + URLEncoder.encode(query.toString(), StandardCharsets.UTF_8);
                
                URL apiUrl = new URL(searchUrl);
                HttpURLConnection conn = (HttpURLConnection) apiUrl.openConnection();
                conn.setRequestMethod("GET");
                
                if (conn.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
                    );
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    // Parse JSON response
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    JSONArray items = jsonResponse.getJSONArray("items");
                    
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.getJSONObject(i);
                        String title = item.getString("title");
                        String description = item.getString("snippet");
                        String url = item.getString("link");
                        
                        JobListing job = new JobListing(
                            title,
                            keywords, // Use the firm name as company
                            extractLocationFromTitle(title),
                            description,
                            url,
                            null,
                            "Google Search API"
                        );
                        
                        jobs.add(job);
                    }
                }
            } else {
                // Fallback to direct Google search
                String searchUrl = "https://www.google.com/search?q=" + 
                                 URLEncoder.encode(query.toString(), StandardCharsets.UTF_8);
                
                Document doc = Jsoup.connect(searchUrl)
                                   .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                                   .timeout(10000)
                                   .get();
                
                Elements results = doc.select("div.g");
                for (Element result : results) {
                    try {
                        String title = result.select("h3").text();
                        String company = keywords; // Use the firm name as company
                        String jobLocation = extractLocationFromTitle(title);
                        String description = result.select("div.VwiC3b").text();
                        String url = result.select("a").first().attr("href");
                        
                        JobListing job = new JobListing(
                            title,
                            company,
                            jobLocation,
                            description,
                            url,
                            null,
                            "Google Search"
                        );
                        
                        jobs.add(job);
                    } catch (Exception e) {
                        // Skip malformed results
                        continue;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return jobs;
    }
    
    public List<JobListing> searchInternships(Firm firm) {
        List<JobListing> jobs = new ArrayList<>();
        try {
            String query = firm.getName() + " internship jobs careers";
            String searchUrl = "https://www.google.com/search?q=" + 
                             URLEncoder.encode(query, StandardCharsets.UTF_8);
            
            Document doc = Jsoup.connect(searchUrl)
                               .userAgent("Mozilla/5.0")
                               .get();
            
            Elements results = doc.select("div.g");
            for (Element result : results) {
                try {
                    String title = result.select("h3").text();
                    String company = firm.getName();
                    String location = extractLocationFromTitle(title);
                    String description = result.select("div.VwiC3b").text();
                    String url = result.select("a").first().attr("href");
                    
                    JobListing job = new JobListing(
                        title,
                        company,
                        location,
                        description,
                        url,
                        null,
                        "Google Search"
                    );
                    
                    jobs.add(job);
                } catch (Exception e) {
                    continue;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return jobs;
    }
    
    private String extractCompanyFromTitle(String title) {
        // Simple extraction - assumes company name is before any special characters
        int endIndex = title.indexOf(" - ");
        if (endIndex == -1) {
            endIndex = title.indexOf(" | ");
        }
        if (endIndex == -1) {
            endIndex = title.indexOf(" in ");
        }
        return endIndex == -1 ? title : title.substring(0, endIndex).trim();
    }
    
    private String extractLocationFromTitle(String title) {
        // Simple extraction - assumes location is after "in" or "at"
        int startIndex = title.toLowerCase().indexOf(" in ");
        if (startIndex == -1) {
            startIndex = title.toLowerCase().indexOf(" at ");
        }
        if (startIndex == -1) {
            return "Location not specified";
        }
        return title.substring(startIndex + 5).trim();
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