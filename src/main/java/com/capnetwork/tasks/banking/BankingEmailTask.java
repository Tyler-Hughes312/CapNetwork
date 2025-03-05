package com.capnetwork.tasks.banking;

import com.capnetwork.tasks.Task;
import java.util.Date;

public class BankingEmailTask extends Task {
    private String recipient;
    private String subject;
    private String emailContent;
    private String bankingTeam; // e.g., "M&A", "ECM", "DCM", "Leveraged Finance"
    private String dealReference;

    public BankingEmailTask(String title, String description, Date dueDate,
                          String recipient, String subject, String emailContent,
                          String bankingTeam, String dealReference,
                          TaskPriority priority) {
        super(title, description, dueDate, priority);
        this.recipient = recipient;
        this.subject = subject;
        this.emailContent = emailContent;
        this.bankingTeam = bankingTeam;
        this.dealReference = dealReference;
    }

    // Getters
    public String getRecipient() { return recipient; }
    public String getSubject() { return subject; }
    public String getEmailContent() { return emailContent; }
    public String getBankingTeam() { return bankingTeam; }
    public String getDealReference() { return dealReference; }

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

    public void setBankingTeam(String bankingTeam) {
        this.bankingTeam = bankingTeam;
        updateTimestamp();
    }

    public void setDealReference(String dealReference) {
        this.dealReference = dealReference;
        updateTimestamp();
    }

    @Override
    public String getTaskType() {
        return "Banking Email Task";
    }
} 