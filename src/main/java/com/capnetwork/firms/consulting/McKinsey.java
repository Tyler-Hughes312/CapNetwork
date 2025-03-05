package com.capnetwork.firms.consulting;

import com.capnetwork.firms.ConsultingFirm;
import java.util.Arrays;

public class McKinsey extends ConsultingFirm {
    public McKinsey() {
        super("McKinsey & Company", "New York", "https://www.mckinsey.com");
        
        setPracticeAreas(Arrays.asList(
            "Strategy & Corporate Finance",
            "Operations",
            "Marketing & Sales",
            "Organization",
            "Digital & Analytics",
            "Implementation"
        ));
        
        setIndustries(Arrays.asList(
            "Financial Services",
            "Healthcare",
            "Technology",
            "Consumer",
            "Industrial",
            "Energy"
        ));
        
        setInterviewFormat("Case Interview");
    }

    @Override
    public String getFirmType() {
        return "MBB Consulting Firm";
    }
} 