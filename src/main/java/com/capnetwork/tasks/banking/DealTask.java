package com.capnetwork.tasks.banking;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DealTask extends AbstractTask {
    private String dealType; // e.g., "M&A", "IPO", "Debt Offering"
    private String clientName;
    private String industry;
    private double dealSize;
    private List<String> keyStakeholders;
    private List<String> deliverables;

    public DealTask(String title, String description, LocalDate dueDate,
                   String dealType, String clientName, String industry,
                   double dealSize, Task.Priority priority) {
        super(title, description, dueDate, priority);
        this.dealType = dealType;
        this.clientName = clientName;
        this.industry = industry;
        this.dealSize = dealSize;
        this.keyStakeholders = new ArrayList<>();
        this.deliverables = new ArrayList<>();
    }

    // Getters
    public String getDealType() { return dealType; }
    public String getClientName() { return clientName; }
    public String getIndustry() { return industry; }
    public double getDealSize() { return dealSize; }
    public List<String> getKeyStakeholders() { return new ArrayList<>(keyStakeholders); }
    public List<String> getDeliverables() { return new ArrayList<>(deliverables); }

    // Setters
    public void setDealType(String dealType) {
        this.dealType = dealType;
        updateTimestamp();
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
        updateTimestamp();
    }

    public void setIndustry(String industry) {
        this.industry = industry;
        updateTimestamp();
    }

    public void setDealSize(double dealSize) {
        this.dealSize = dealSize;
        updateTimestamp();
    }

    public void addStakeholder(String stakeholder) {
        this.keyStakeholders.add(stakeholder);
        updateTimestamp();
    }

    public void removeStakeholder(String stakeholder) {
        this.keyStakeholders.remove(stakeholder);
        updateTimestamp();
    }

    public void addDeliverable(String deliverable) {
        this.deliverables.add(deliverable);
        updateTimestamp();
    }

    public void removeDeliverable(String deliverable) {
        this.deliverables.remove(deliverable);
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Deal Task";
    }
} 