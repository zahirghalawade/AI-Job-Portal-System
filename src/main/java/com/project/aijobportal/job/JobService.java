package com.project.aijobportal.job;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.aijobportal.notification.Notification;
import com.project.aijobportal.notification.NotificationRepository;
import com.project.aijobportal.user.User;
import com.project.aijobportal.user.UserRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private com.project.aijobportal.email.EmailService emailService;
    
    public JobService(JobRepository jobRepository,
                      UserRepository userRepository) {
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
    }

    // ================= GET ALL JOBS =================
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    // ================= SAVE JOB =================
    public Job saveJob(Job job) {

        Job savedJob = jobRepository.save(job);

        List<User> users = userRepository.findAll();

        for (User user : users) {

            // ❌ skip recruiter
            if (user.getId().equals(savedJob.getUserId())) {
                continue;
            }

            if (user.getSkills() != null && savedJob.getRequiredSkills() != null) {

                String userSkills = user.getSkills().toLowerCase();
                String jobSkills = savedJob.getRequiredSkills().toLowerCase();

                // ✅ SIMPLE MATCH (FIRST SKILL)
                boolean match = false;

                for (String skill : userSkills.split(",")) {
                    if (jobSkills.contains(skill.trim())) {
                        match = true;
                        break;
                    }
                }

                if (match) {

                    // 🔔 NOTIFICATION
                    Notification n = new Notification();
                    n.setUserId(user.getId());
                    n.setMessage("New job matching your skills: " + savedJob.getTitle());
                    n.setRead(false);

                    notificationRepository.save(n);

                    // 📧 EMAIL
                    if (user.getEmail() != null && !user.getEmail().isEmpty()) {

                        System.out.println("Sending email to: " + user.getEmail());

                        User recruiter = userRepository.findById(savedJob.getUserId()).orElse(null);

                        emailService.sendJobMatchEmail(
                            user.getEmail(),
                            savedJob.getTitle(),
                            savedJob.getCompany(),
                            recruiter != null ? recruiter.getEmail() : "ghalawadezahir@gmail.com"
                        );
                    }
                }
            }
        }

        return savedJob;
    }
    // ================= AI RECOMMENDED JOBS =================
    public List<Job> getRecommendedJobs(Long userId) {

        User user = userRepository.findById(userId).orElse(null);

        // 🔥 fallback: if no user or no skills → return all jobs
        if (user == null || user.getSkills() == null || user.getSkills().isEmpty()) {
            return jobRepository.findAll();
        }

        String[] userSkills = user.getSkills().toLowerCase().split(",");

        List<Job> allJobs = jobRepository.findAll();
        List<Job> recommended = new ArrayList<>();

        for (Job job : allJobs) {

            if (job.getRequiredSkills() == null) continue;

            String jobSkills = job.getRequiredSkills().toLowerCase();

            for (String skill : userSkills) {

                if (jobSkills.contains(skill.trim())) {
                    recommended.add(job);
                    break;
                }
            }
        }

        return recommended;
    }
} 