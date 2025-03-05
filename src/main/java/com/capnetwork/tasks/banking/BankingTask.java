package com.capnetwork.tasks.banking;

import com.capnetwork.tasks.Task;
import java.util.Date;

public class BankingTask extends Task {
    private String bank;
    private String position;
    private String division;
    private String productGroup;
    private String coverageGroup;
    private String location;

    public BankingTask(String title, String description, Date dueDate, String bank,
                      String position, String division, String productGroup,
                      String coverageGroup, String location, TaskPriority priority) {
        super(title, description, dueDate, priority);
        this.bank = bank;
        this.position = position;
        this.division = division;
        this.productGroup = productGroup;
        this.coverageGroup = coverageGroup;
        this.location = location;
    }

    @Override
    public String getTaskType() {
        return "Banking Task";
    }

    // Getters
    public String getBank() { return bank; }
    public String getPosition() { return position; }
    public String getDivision() { return division; }
    public String getProductGroup() { return productGroup; }
    public String getCoverageGroup() { return coverageGroup; }
    public String getLocation() { return location; }

    // Setters
    public void setBank(String bank) { this.bank = bank; }
    public void setPosition(String position) { this.position = position; }
    public void setDivision(String division) { this.division = division; }
    public void setProductGroup(String productGroup) { this.productGroup = productGroup; }
    public void setCoverageGroup(String coverageGroup) { this.coverageGroup = coverageGroup; }
    public void setLocation(String location) { this.location = location; }
} 