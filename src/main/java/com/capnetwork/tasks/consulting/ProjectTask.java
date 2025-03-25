package com.capnetwork.tasks.consulting;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProjectTask extends AbstractTask {
    private String projectName;
    private String workstream; // e.g., "Data Analysis", "Client Interviews", "Market Research"
    private String deliverableType;
    private List<String> dependencies;
    private List<String> teamMembers;
    private int estimatedHours;
    private List<String> risks;

    public ProjectTask(String title, String description, LocalDate dueDate,
                      String projectName, String workstream, String deliverableType,
                      int estimatedHours, Task.Priority priority) {
        super(title, description, dueDate, priority);
        this.projectName = projectName;
        this.workstream = workstream;
        this.deliverableType = deliverableType;
        this.estimatedHours = estimatedHours;
        this.dependencies = new ArrayList<>();
        this.teamMembers = new ArrayList<>();
        this.risks = new ArrayList<>();
    }

    // Getters
    public String getProjectName() { return projectName; }
    public String getWorkstream() { return workstream; }
    public String getDeliverableType() { return deliverableType; }
    public List<String> getDependencies() { return new ArrayList<>(dependencies); }
    public List<String> getTeamMembers() { return new ArrayList<>(teamMembers); }
    public int getEstimatedHours() { return estimatedHours; }
    public List<String> getRisks() { return new ArrayList<>(risks); }

    // Setters
    public void setProjectName(String projectName) {
        this.projectName = projectName;
        updateTimestamp();
    }

    public void setWorkstream(String workstream) {
        this.workstream = workstream;
        updateTimestamp();
    }

    public void setDeliverableType(String deliverableType) {
        this.deliverableType = deliverableType;
        updateTimestamp();
    }

    public void setEstimatedHours(int estimatedHours) {
        this.estimatedHours = estimatedHours;
        updateTimestamp();
    }

    public void addDependency(String dependency) {
        this.dependencies.add(dependency);
        updateTimestamp();
    }

    public void removeDependency(String dependency) {
        this.dependencies.remove(dependency);
        updateTimestamp();
    }

    public void addTeamMember(String member) {
        this.teamMembers.add(member);
        updateTimestamp();
    }

    public void removeTeamMember(String member) {
        this.teamMembers.remove(member);
        updateTimestamp();
    }

    public void addRisk(String risk) {
        this.risks.add(risk);
        updateTimestamp();
    }

    public void removeRisk(String risk) {
        this.risks.remove(risk);
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Project Task";
    }
} 