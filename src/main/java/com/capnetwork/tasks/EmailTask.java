package com.capnetwork.tasks;

import java.time.LocalDate;

public class EmailTask extends AbstractTask {
    public enum EmailCategory {
        NETWORKING,
        INTERVIEW,
        INTERVIEW_FOLLOWUP,
        APPLICATION_FOLLOWUP,
        THANK_YOU,
        OTHER
    }

    private String recipient;
    private String subject;
    private String content;
    private final EmailCategory category;

    public EmailTask(String recipient, String subject, String content, LocalDate dueDate, Priority priority, EmailCategory category) {
        super(subject, content, dueDate, priority);
        this.recipient = recipient;
        this.subject = subject;
        this.content = content;
        this.category = category;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
        updateTimestamp();
    }

    @Override
    public String getTitle() {
        return subject;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
        setTitle(subject);
        updateTimestamp();
    }

    @Override
    public String getDescription() {
        return content;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
        setDescription(content);
        updateTimestamp();
    }

    public EmailCategory getCategory() {
        return category;
    }

    public String generateAIPrompt() {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Please help me write a professional email with the following details:\n\n");
        prompt.append("Category: ").append(category).append("\n");
        prompt.append("Recipient: ").append(recipient).append("\n");
        if (!subject.isEmpty()) {
            prompt.append("Subject: ").append(subject).append("\n");
        }
        if (!content.isEmpty()) {
            prompt.append("\nExisting content to improve or build upon:\n").append(content).append("\n");
        }
        
        prompt.append("\nPlease provide a JSON response with 'subject' and 'content' fields. The content should be professional, concise, and appropriate for the category.");
        
        switch (category) {
            case NETWORKING:
                prompt.append("\nThis is a networking email. Focus on building a professional connection.");
                break;
            case INTERVIEW:
                prompt.append("\nThis is an interview-related email. Keep it formal and show enthusiasm.");
                break;
            case INTERVIEW_FOLLOWUP:
                prompt.append("\nThis is an interview follow-up. Express gratitude and reinforce interest.");
                break;
            case APPLICATION_FOLLOWUP:
                prompt.append("\nThis is an application follow-up. Show continued interest and ask about next steps.");
                break;
            case THANK_YOU:
                prompt.append("\nThis is a thank you email. Express sincere appreciation.");
                break;
            default:
                prompt.append("\nKeep the tone professional and appropriate for business communication.");
        }
        
        return prompt.toString();
    }

    @Override
    public String getTaskType() {
        return "Email Task";
    }
} 