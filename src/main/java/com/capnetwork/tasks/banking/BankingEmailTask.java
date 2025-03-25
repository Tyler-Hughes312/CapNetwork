package com.capnetwork.tasks.banking;

import com.capnetwork.tasks.AbstractTask;
import com.capnetwork.tasks.Task;
import java.time.LocalDate;

public class BankingEmailTask extends AbstractTask {
    private String recipient;
    private String subject;
    private String emailContent;
    private String bankingTeam; // e.g., "M&A", "ECM", "DCM", "Leveraged Finance"
    private String dealReference;

    public BankingEmailTask(String recipient, String subject, String emailContent,
                          String bankingTeam, String dealReference,
                          LocalDate dueDate, Task.Priority priority) {
        super(subject, emailContent, dueDate, priority);
        this.recipient = recipient;
        this.subject = subject;
        this.emailContent = emailContent;
        this.bankingTeam = bankingTeam;
        this.dealReference = dealReference;
    }

    @Override
    public String getTitle() {
        return subject;
    }

    @Override
    public String getDescription() {
        return emailContent;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
        updateTimestamp();
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
        setTitle(subject);
        updateTimestamp();
    }

    public String getEmailContent() {
        return emailContent;
    }

    public void setEmailContent(String emailContent) {
        this.emailContent = emailContent;
        setDescription(emailContent);
        updateTimestamp();
    }

    public String getBankingTeam() {
        return bankingTeam;
    }

    public void setBankingTeam(String bankingTeam) {
        this.bankingTeam = bankingTeam;
        updateTimestamp();
    }

    public String getDealReference() {
        return dealReference;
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