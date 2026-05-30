package com.project.aijobportal.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 🔥 EXISTING IMPORT
import com.project.aijobportal.email.EmailService;
import com.project.aijobportal.job.Job;
import com.project.aijobportal.job.JobRepository;
// 🔥 ADDED IMPORTS (ONLY ADD)
import com.project.aijobportal.notification.Notification;
import com.project.aijobportal.notification.NotificationRepository;
import com.project.aijobportal.service.AIService;
import com.project.aijobportal.user.User;
import com.project.aijobportal.user.UserRepository;

@RestController
@RequestMapping("/ai")
@CrossOrigin("*")
public class AIController {

    @Autowired
    private AIService aiService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    // 🔥 EXISTING
    @Autowired
    private EmailService emailService;

    // 🔥 ADDED
    @Autowired
    private NotificationRepository notificationRepository;

    // ================= RESUME SCORE =================
    @GetMapping("/score/{userId}")
    public Map<String, Object> getResumeScore(@PathVariable Long userId) {

        Map<String, Object> response = new HashMap<>();

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        int score = aiService.calculateResumeScore(
                user.getSkills(),
                user.getExperience()
        );

        response.put("success", true);
        response.put("score", score);

        return response;
    }

    // ================= JOB MATCH =================
    @GetMapping("/match/{userId}/{jobId}")
    public Map<String, Object> getMatch(@PathVariable Long userId,
                                        @PathVariable Long jobId) {

        Map<String, Object> response = new HashMap<>();

        User user = userRepository.findById(userId).orElse(null);
        Job job = jobRepository.findById(jobId).orElse(null);

        if (user == null || job == null) {
            response.put("success", false);
            response.put("message", "User or Job not found");
            return response;
        }

        int match = aiService.calculateMatchPercentage(
                user.getSkills(),
                job.getRequiredSkills()
        );

        // 🔥 UPDATED (ONLY ADD LOGIC, NO REMOVAL)
        if (match >= 70) {

            boolean alreadySent =
                    notificationRepository.existsByUserIdAndJobId(userId, jobId);

            if (!alreadySent) {

            	User recruiter = userRepository.findById(job.getUserId()).orElse(null);

            	emailService.sendJobMatchEmail(
            	    user.getEmail(),
            	    job.getTitle(),
            	    job.getCompany(),
            	    recruiter != null ? recruiter.getEmail() : "ghalawadezahir@gmail.com"
            	);

                Notification n = new Notification();
                n.setUserId(userId);
                n.setJobId(jobId);
                n.setEmailSent(true);

                // 🔥 ADDED ONLY (MESSAGE SAVE)
                String msg = "New job match: " + job.getTitle() + " at " + job.getCompany();
                n.setMessage(msg);

                notificationRepository.save(n);
            }
        }

        response.put("success", true);
        response.put("match", match);

        return response;
    }
}