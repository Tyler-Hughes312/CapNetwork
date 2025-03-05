package com.capnetwork.firms;

import java.util.Date;

public class Deadline {
    private String title;
    private Date date;
    private String program;
    private String position;
    private String location;
    private DeadlineType type;
    private String additionalInfo;

    public enum DeadlineType {
        APPLICATION("Application Deadline"),
        SUPERDAY("Superday"),
        ASSESSMENT("Assessment Center"),
        INTERVIEW("Interview Round"),
        INFO_SESSION("Information Session"),
        OTHER("Other");

        private final String displayName;

        DeadlineType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public Deadline(String title, Date date, String program, String position, 
                   String location, DeadlineType type, String additionalInfo) {
        this.title = title;
        this.date = date;
        this.program = program;
        this.position = position;
        this.location = location;
        this.type = type;
        this.additionalInfo = additionalInfo;
    }

    public String getTitle() {
        return title;
    }

    public Date getDate() {
        return date;
    }

    public String getProgram() {
        return program;
    }

    public String getPosition() {
        return position;
    }

    public String getLocation() {
        return location;
    }

    public DeadlineType getType() {
        return type;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }
} 