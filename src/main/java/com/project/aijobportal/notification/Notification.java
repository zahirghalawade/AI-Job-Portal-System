package com.project.aijobportal.notification;

import jakarta.persistence.*;

@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long jobId;

    private boolean emailSent;

    // 🔥 ADDED ONLY (NEW FIELD)
    private String message;

    // 🔥 ADDED ONLY (READ STATUS)
    @Column(name = "`read`")
    private boolean read;

    // Notification type: APPLICATION_ACCEPTED, APPLICATION_REJECTED, INTERVIEW_SCHEDULED, APPLIED, etc.
    private String type;

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public boolean isEmailSent() {
        return emailSent;
    }

    public void setEmailSent(boolean emailSent) {
        this.emailSent = emailSent;
    }

    // 🔥 ADDED ONLY (GETTER)
    public String getMessage() {
        return message;
    }

    // 🔥 ADDED ONLY (SETTER)
    public void setMessage(String message) {
        this.message = message;
    }

    // 🔥 ADDED ONLY (READ GETTER)
    public boolean isRead() {
        return read;
    }

    // 🔥 ADDED ONLY (READ SETTER)
    public void setRead(boolean read) {
        this.read = read;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}