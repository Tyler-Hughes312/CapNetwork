package com.capnetwork.firms;

import java.util.ArrayList;
import java.util.List;

public class Bank extends Firm {
    private List<String> divisions;
    private List<String> productGroups;
    private List<String> coverageGroups;
    private boolean hasAssetManagement;
    private boolean hasResearch;
    private boolean hasSalesTrading;

    public Bank(String name, String headquarters, String website) {
        super(name, headquarters, website);
        this.divisions = new ArrayList<>();
        this.productGroups = new ArrayList<>();
        this.coverageGroups = new ArrayList<>();
    }

    public List<String> getDivisions() {
        return divisions;
    }

    public void setDivisions(List<String> divisions) {
        this.divisions = divisions != null ? divisions : new ArrayList<>();
    }

    public List<String> getProductGroups() {
        return productGroups;
    }

    public void setProductGroups(List<String> productGroups) {
        this.productGroups = productGroups != null ? productGroups : new ArrayList<>();
    }

    public List<String> getCoverageGroups() {
        return coverageGroups;
    }

    public void setCoverageGroups(List<String> coverageGroups) {
        this.coverageGroups = coverageGroups != null ? coverageGroups : new ArrayList<>();
    }

    public boolean hasAssetManagement() {
        return hasAssetManagement;
    }

    public void setHasAssetManagement(boolean hasAssetManagement) {
        this.hasAssetManagement = hasAssetManagement;
    }

    public boolean hasResearch() {
        return hasResearch;
    }

    public void setHasResearch(boolean hasResearch) {
        this.hasResearch = hasResearch;
    }

    public boolean hasSalesTrading() {
        return hasSalesTrading;
    }

    public void setHasSalesTrading(boolean hasSalesTrading) {
        this.hasSalesTrading = hasSalesTrading;
    }

    @Override
    public String getFirmType() {
        return "Investment Bank";
    }
} 