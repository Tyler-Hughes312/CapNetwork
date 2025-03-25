package com.capnetwork.tasks.banking;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;

public class ModelingTask extends AbstractTask {
    private String companyName;
    private String modelType; // e.g., "DCF", "LBO", "Comps"
    private String industry;
    private String dealContext;
    private String assumptions;

    public ModelingTask(String title, String description, LocalDate dueDate,
                       String companyName, String modelType, String industry,
                       String dealContext, Task.Priority priority) {
        super(title, description, dueDate, priority);
        this.companyName = companyName;
        this.modelType = modelType;
        this.industry = industry;
        this.dealContext = dealContext;
        this.assumptions = "";
    }

    // Getters
    public String getCompanyName() { return companyName; }
    public String getModelType() { return modelType; }
    public String getIndustry() { return industry; }
    public String getDealContext() { return dealContext; }
    public String getAssumptions() { return assumptions; }

    // Setters
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
        updateTimestamp();
    }

    public void setModelType(String modelType) {
        this.modelType = modelType;
        updateTimestamp();
    }

    public void setIndustry(String industry) {
        this.industry = industry;
        updateTimestamp();
    }

    public void setDealContext(String dealContext) {
        this.dealContext = dealContext;
        updateTimestamp();
    }

    public void setAssumptions(String assumptions) {
        this.assumptions = assumptions;
        updateTimestamp();
    }

    public void addAssumption(String assumption) {
        this.assumptions = this.assumptions.isEmpty() ? 
            assumption : this.assumptions + "\n" + assumption;
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Modeling Task";
    }
} 