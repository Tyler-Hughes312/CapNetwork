package com.capnetwork.tasks;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class EmailTask extends Task {
    private String recipient;
    private String subject;
    private String emailContent;
    private List<String> attachments;

    public EmailTask(String title, String description, Date dueDate,
                    String recipient, String subject, String emailContent,
                    TaskPriority priority) {
        super(title, description, dueDate, priority);
        this.recipient = recipient;
        this.subject = subject;
        this.emailContent = emailContent;
        this.attachments = new ArrayList<>();
    }

    // Getters
    public String getRecipient() {
        return recipient;
    }

    public String getSubject() {
        return subject;
    }

    public String getEmailContent() {
        return emailContent;
    }

    public List<String> getAttachments() {
        return new ArrayList<>(attachments);
    }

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

    public void addAttachment(String attachment) {
        this.attachments.add(attachment);
        updateTimestamp();
    }

    public void removeAttachment(String attachment) {
        this.attachments.remove(attachment);
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Email Task";
    }

    @Override
    public String toString() {
        return String.format("Email Task: %s - To: %s - Subject: %s", getTitle(), recipient, subject);
    }
} 