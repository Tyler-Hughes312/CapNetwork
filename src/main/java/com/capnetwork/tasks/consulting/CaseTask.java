package com.capnetwork.tasks.consulting;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CaseTask extends AbstractTask {
    private String clientName;
    private String industry;
    private String caseType; // e.g., "Strategy", "Operations", "Digital Transformation"
    private String problemStatement;
    private List<String> keyFindings;
    private List<String> recommendations;
    private List<String> stakeholders;
    private String deliveryFormat; // e.g., "Presentation", "Report", "Workshop"

    public CaseTask(String title, String description, LocalDate dueDate,
                   String clientName, String industry, String caseType,
                   String problemStatement, Task.Priority priority) {
        super(title, description, dueDate, priority);
        this.clientName = clientName;
        this.industry = industry;
        this.caseType = caseType;
        this.problemStatement = problemStatement;
        this.keyFindings = new ArrayList<>();
        this.recommendations = new ArrayList<>();
        this.stakeholders = new ArrayList<>();
        this.deliveryFormat = "Presentation";
    }

    // Getters
    public String getClientName() { return clientName; }
    public String getIndustry() { return industry; }
    public String getCaseType() { return caseType; }
    public String getProblemStatement() { return problemStatement; }
    public List<String> getKeyFindings() { return new ArrayList<>(keyFindings); }
    public List<String> getRecommendations() { return new ArrayList<>(recommendations); }
    public List<String> getStakeholders() { return new ArrayList<>(stakeholders); }
    public String getDeliveryFormat() { return deliveryFormat; }

    // Setters
    public void setClientName(String clientName) {
        this.clientName = clientName;
        updateTimestamp();
    }

    public void setIndustry(String industry) {
        this.industry = industry;
        updateTimestamp();
    }

    public void setCaseType(String caseType) {
        this.caseType = caseType;
        updateTimestamp();
    }

    public void setProblemStatement(String problemStatement) {
        this.problemStatement = problemStatement;
        updateTimestamp();
    }

    public void setDeliveryFormat(String deliveryFormat) {
        this.deliveryFormat = deliveryFormat;
        updateTimestamp();
    }

    public void addKeyFinding(String finding) {
        this.keyFindings.add(finding);
        updateTimestamp();
    }

    public void removeKeyFinding(String finding) {
        this.keyFindings.remove(finding);
        updateTimestamp();
    }

    public void addRecommendation(String recommendation) {
        this.recommendations.add(recommendation);
        updateTimestamp();
    }

    public void removeRecommendation(String recommendation) {
        this.recommendations.remove(recommendation);
        updateTimestamp();
    }

    public void addStakeholder(String stakeholder) {
        this.stakeholders.add(stakeholder);
        updateTimestamp();
    }

    public void removeStakeholder(String stakeholder) {
        this.stakeholders.remove(stakeholder);
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Case Task";
    }
} 