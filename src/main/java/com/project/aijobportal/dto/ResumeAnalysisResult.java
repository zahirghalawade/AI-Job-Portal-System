package com.project.aijobportal.dto;

/**
 * Holds the result of a full resume analysis:
 * - skills: comma-separated list of detected skills
 * - summary: human-readable analysis covering domains, projects, and experience level
 */
public class ResumeAnalysisResult {

    private String skills;
    private String summary;

    public ResumeAnalysisResult() {}

    public ResumeAnalysisResult(String skills, String summary) {
        this.skills = skills;
        this.summary = summary;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
