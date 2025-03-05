package com.capnetwork.firms;

import java.util.ArrayList;
import java.util.List;

public class ConsultingFirm extends Firm {
    private List<String> divisions;
    private List<String> practiceAreas;
    private List<String> industries;
    private boolean hasTechnologyConsulting;
    private boolean hasStrategyConsulting;
    private boolean hasImplementationConsulting;
    private String interviewFormat;
    private boolean hasWrittenCases;

    public ConsultingFirm(String name, String headquarters, String website) {
        super(name, headquarters, website);
        this.divisions = new ArrayList<>();
        this.practiceAreas = new ArrayList<>();
        this.industries = new ArrayList<>();
    }

    @Override
    public String getFirmType() {
        return "Consulting Firm";
    }

    // Getters
    public List<String> getDivisions() {
        return divisions;
    }

    public List<String> getPracticeAreas() {
        return practiceAreas;
    }

    public List<String> getIndustries() {
        return industries;
    }

    public String getInterviewFormat() {
        return interviewFormat;
    }

    // Setters
    public void setDivisions(List<String> divisions) {
        this.divisions = divisions != null ? divisions : new ArrayList<>();
    }

    public void setPracticeAreas(List<String> practiceAreas) {
        this.practiceAreas = practiceAreas != null ? practiceAreas : new ArrayList<>();
    }

    public void setIndustries(List<String> industries) {
        this.industries = industries != null ? industries : new ArrayList<>();
    }

    public void setInterviewFormat(String interviewFormat) {
        this.interviewFormat = interviewFormat;
    }

    public boolean hasTechnologyConsulting() {
        return hasTechnologyConsulting;
    }

    public void setHasTechnologyConsulting(boolean hasTechnologyConsulting) {
        this.hasTechnologyConsulting = hasTechnologyConsulting;
    }

    public boolean hasStrategyConsulting() {
        return hasStrategyConsulting;
    }

    public void setHasStrategyConsulting(boolean hasStrategyConsulting) {
        this.hasStrategyConsulting = hasStrategyConsulting;
    }

    public boolean hasImplementationConsulting() {
        return hasImplementationConsulting;
    }

    public void setHasImplementationConsulting(boolean hasImplementationConsulting) {
        this.hasImplementationConsulting = hasImplementationConsulting;
    }

    public boolean hasWrittenCases() {
        return hasWrittenCases;
    }

    public void setHasWrittenCases(boolean hasWrittenCases) {
        this.hasWrittenCases = hasWrittenCases;
    }
} 