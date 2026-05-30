package com.project.aijobportal.service;

import org.springframework.stereotype.Service;

@Service
public class AIService {

    // ✅ Resume Score (0–100)
    public int calculateResumeScore(String skills, String experience) {

        int score = 0;

        if (skills != null && !skills.isEmpty()) {
            int skillCount = skills.split(",").length;
            score += skillCount * 10; // each skill = 10 points
        }

        if (experience != null && !experience.isEmpty()) {
            try {
                int exp = Integer.parseInt(experience.replaceAll("[^0-9]", ""));
                score += exp * 5; // each year = 5 points
            } catch (Exception e) {
                // ignore parsing error
            }
        }

        if (score > 100) score = 100;

        return score;
    }

    // ✅ Job Match %
    public int calculateMatchPercentage(String userSkills, String jobSkills) {

        if (userSkills == null || jobSkills == null) return 0;

        String[] userArr = userSkills.toLowerCase().split(",");
        String[] jobArr = jobSkills.toLowerCase().split(",");

        int match = 0;

        for (String js : jobArr) {
            for (String us : userArr) {
                if (us.trim().equals(js.trim())) {
                    match++;
                }
            }
        }

        return (match * 100) / jobArr.length;
    }
}