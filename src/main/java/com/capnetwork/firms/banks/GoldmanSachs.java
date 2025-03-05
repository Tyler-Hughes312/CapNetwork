package com.capnetwork.firms.banks;

import com.capnetwork.firms.Bank;
import java.util.Arrays;

public class GoldmanSachs extends Bank {
    public GoldmanSachs() {
        super("Goldman Sachs", "New York", "https://www.goldmansachs.com");
        
        setDivisions(Arrays.asList(
            "Investment Banking",
            "Global Markets",
            "Asset Management",
            "Consumer & Wealth Management"
        ));
        
        setProductGroups(Arrays.asList(
            "Mergers & Acquisitions",
            "Equity Capital Markets",
            "Debt Capital Markets",
            "Leveraged Finance"
        ));
        
        setCoverageGroups(Arrays.asList(
            "Financial Institutions",
            "Technology, Media & Telecom",
            "Healthcare",
            "Industrials",
            "Natural Resources",
            "Real Estate"
        ));
        
        // Add locations
        addLocation("New York");
        addLocation("London");
        addLocation("Hong Kong");
        addLocation("Singapore");
        addLocation("Frankfurt");
        
        // Set capabilities
        setHasAssetManagement(true);
        setHasResearch(true);
        setHasSalesTrading(true);
    }

    @Override
    public String getFirmType() {
        return "Bulge Bracket Investment Bank";
    }
} 