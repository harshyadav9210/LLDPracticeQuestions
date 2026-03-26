package com.example.LLD.FlipkartLLD.BugBounty;

import java.util.*;

class BugReport {
    private final String title;
    private String description;
    private String status;
    private String severity;
    private long bountyAmount;
    private String reporterEmail;
    private String assignedUser;
    private final long createdTimeStamp;
    private long closedTimeStamp;
    private final List<String> comments;

    BugReport(String title, String description, String severity, String reporterEmail) {
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.reporterEmail = reporterEmail;
        this.status = "Open";
        this.bountyAmount = 0;
        this.assignedUser = "";
        this.createdTimeStamp = System.currentTimeMillis();
        this.closedTimeStamp = 0;
        this.comments = new ArrayList<>();
    }

    // Getters
    String getTitle()           { return title; }
    String getDescription()     { return description; }
    String getStatus()          { return status; }
    String getSeverity()        { return severity; }
    long getBountyAmount()      { return bountyAmount; }
    String getReporterEmail()   { return reporterEmail; }
    String getAssignedUser()    { return assignedUser; }
    long getCreatedTimeStamp()  { return createdTimeStamp; }
    long getClosedTimeStamp()   { return closedTimeStamp; }
    List<String> getComments()  { return comments; }

    // Setters for mutable fields
    void setDescription(String description)     { this.description = description; }
    void setSeverity(String severity)           { this.severity = severity; }
    void setBountyAmount(long bountyAmount)     { this.bountyAmount = bountyAmount; }
    void setAssignedUser(String assignedUser)   { this.assignedUser = assignedUser; }

    void setStatus(String status) {
        this.status = status;
        if ("Closed".equals(status)) {
            this.closedTimeStamp = System.currentTimeMillis();
        }
    }

    void addComment(String comment) { comments.add(comment); }

    boolean isClosed() { return "Closed".equals(status); }

    String toDisplayString() {
        return "title=" + title
                + ",status=" + status
                + ",severity=" + severity
                + ",bountyAmount=" + bountyAmount
                + ",reporterEmail=" + reporterEmail
                + ",assignedUser=" + assignedUser;
    }
}

