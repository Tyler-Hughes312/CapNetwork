package com.capnetwork.tasks.consulting;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;

public class ConsultingEmailTask extends AbstractTask {
    private String recipient;
    private String subject;
    private String emailContent;
    private String practiceArea; // e.g., "Strategy", "Operations", "Digital"
    private String projectReference;
    private String clientTeam;

    public ConsultingEmailTask(String title, String description, LocalDate dueDate,
                             String recipient, String subject, String emailContent,
                             String practiceArea, String projectReference,
                             String clientTeam, Task.Priority priority) {
        super(title, description, dueDate, priority);
        this.recipient = recipient;
        this.subject = subject;
        this.emailContent = emailContent;
        this.practiceArea = practiceArea;
        this.projectReference = projectReference;
        this.clientTeam = clientTeam;
    }

    // Getters
    public String getRecipient() { return recipient; }
    public String getSubject() { return subject; }
    public String getEmailContent() { return emailContent; }
    public String getPracticeArea() { return practiceArea; }
    public String getProjectReference() { return projectReference; }
    public String getClientTeam() { return clientTeam; }

    // Setters
    public void setRecipient(String recipient) {
        this.recipient = recipient;
        updateTimestamp();
    }

    public void setSubject(String subject) {
        this.subject = subject;
        updateTimestamp();
    }

    public void setEmailContent(String emailContent) {
        this.emailContent = emailContent;
        updateTimestamp();
    }

    public void setPracticeArea(String practiceArea) {
        this.practiceArea = practiceArea;
        updateTimestamp();
    }

    public void setProjectReference(String projectReference) {
        this.projectReference = projectReference;
        updateTimestamp();
    }

    public void setClientTeam(String clientTeam) {
        this.clientTeam = clientTeam;
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Consulting Email Task";
    }
} 