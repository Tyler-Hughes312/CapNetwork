package com.capnetwork.services;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import com.capnetwork.firms.JobListing;
import com.capnetwork.ui.CareerArea;

public class GoogleSearchService {

    public List<JobListing> searchJobs(CareerArea careerArea, String keywords, String location, String experienceLevel) {
        List<JobListing> jobs = new ArrayList<>();
        try {
            // Build search query
            StringBuilder query = new StringBuilder();
            
            // Add career area specific terms
            if (careerArea == CareerArea.INVESTMENT_BANKING) {
                query.append("investment banking ");
            } else if (careerArea == CareerArea.CONSULTING) {
                query.append("management consulting ");
            }
            
            // Add keywords if provided
            if (keywords != null && !keywords.isEmpty()) {
                query.append(keywords).append(" ");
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
            query.append("jobs careers positions openings");
            
            // Perform the search
            String searchUrl = "https://www.google.com/search?q=" + 
                             URLEncoder.encode(query.toString(), StandardCharsets.UTF_8);
            
            Document doc = Jsoup.connect(searchUrl)
                               .userAgent("Mozilla/5.0")
                               .get();
            
            // Parse search results
            Elements results = doc.select("div.g");
            for (Element result : results) {
                try {
                    String title = result.select("h3").text();
                    String company = extractCompanyFromTitle(title);
                    String jobLocation = extractLocationFromTitle(title);
                    String description = result.select("div.VwiC3b").text();
                    String url = result.select("a").first().attr("href");
                    
                    // Create job listing
                    JobListing job = new JobListing(
                        title,
                        company,
                        jobLocation,
                        description,
                        url,
                        null, // Deadline will be null for general search results
                        "Google Search"  // Source will be Google Search for general results
                    );
                    
                    jobs.add(job);
                } catch (Exception e) {
                    // Skip malformed results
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
} 