package com.project.aijobportal.dto;

public class ApplicationResponse {

    private Long id;
    private Long jobId;
    private String jobTitle;
    private String jobDescription;
    private String company;
    private String status;
    private String userName;
    private int matchScore;

    // Interview details (populated when status = INTERVIEW_SCHEDULED)
    private String interviewDateTime;
    private String interviewLocation;
    private String interviewMessage;

    // ── Full constructor ──────────────────────────────────────────────────────
    public ApplicationResponse(Long id, Long jobId, String jobTitle, String jobDescription,
                                String company, String status, String userName,
                                int matchScore, String interviewDateTime,
                                String interviewLocation, String interviewMessage) {
        this.id = id;
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.jobDescription = jobDescription;
        this.company = company;
        this.status = status;
        this.userName = userName;
        this.matchScore = matchScore;
        this.interviewDateTime = interviewDateTime;
        this.interviewLocation = interviewLocation;
        this.interviewMessage = interviewMessage;
    }

    // ── Legacy constructor (keeps existing callers compiling) ─────────────────
    public ApplicationResponse(Long id, Long jobId, String jobTitle,
                                String jobDescription, String status, String userName) {
        this(id, jobId, jobTitle, jobDescription, null, status, userName, 0, null, null, null);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId() { return id; }

    public Long getJobId() { return jobId; }

    public String getJobTitle() { return jobTitle; }

    public String getJobDescription() { return jobDescription; }

    public String getCompany() { return company; }

    public String getStatus() { return status; }

    public String getUserName() { return userName; }

    public int getMatchScore() { return matchScore; }

    public String getInterviewDateTime() { return interviewDateTime; }

    public String getInterviewLocation() { return interviewLocation; }

    public String getInterviewMessage() { return interviewMessage; }
}
