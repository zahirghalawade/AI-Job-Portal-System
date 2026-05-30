package com.project.aijobportal.application;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.aijobportal.dto.ApplicationResponse;
import com.project.aijobportal.email.EmailService;
import com.project.aijobportal.job.Job;
import com.project.aijobportal.job.JobRepository;
import com.project.aijobportal.notification.Notification;
import com.project.aijobportal.notification.NotificationRepository;
import com.project.aijobportal.user.User;
import com.project.aijobportal.user.UserRepository;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    // ================= AI MATCH SCORE =================
    public int calculateMatchScore(String jobSkills, String userSkills) {

        if (jobSkills == null || userSkills == null) return 0;

        String[] job = jobSkills.toLowerCase().split(",");
        String[] user = userSkills.toLowerCase().split(",");

        int match = 0;
        for (String js : job) {
            for (String us : user) {
                if (js.trim().equals(us.trim())) match++;
            }
        }

        return (match * 100) / job.length;
    }

    // ================= APPLY JOB =================
    public Application apply(Application application) {

        boolean exists = applicationRepository
                .existsByUserIdAndJobId(application.getUserId(), application.getJobId());

        if (exists) {
            throw new IllegalStateException("You already applied for this job");
        }

        application.setStatus("APPLIED");

        // AI match score
        Job job = jobRepository.findById(application.getJobId()).orElse(null);
        User user = userRepository.findById(application.getUserId()).orElse(null);

        if (job != null && user != null) {
            int score = calculateMatchScore(job.getRequiredSkills(), user.getSkills());
            application.setMatchScore(score);
        }

        Application saved = applicationRepository.save(application);

        // Notify recruiter
        if (job != null) {
            User candidate = userRepository.findById(application.getUserId()).orElse(null);
            String candidateName = candidate != null ? candidate.getName() : "A candidate";

            Notification recruiterNotif = new Notification();
            recruiterNotif.setUserId(job.getUserId());
            recruiterNotif.setJobId(job.getId());
            recruiterNotif.setMessage(candidateName + " applied for " + job.getTitle());
            recruiterNotif.setType("NEW_APPLICATION");
            recruiterNotif.setRead(false);
            notificationRepository.save(recruiterNotif);
        }

        // Notify applicant
        Notification userNotif = new Notification();
        userNotif.setUserId(application.getUserId());
        userNotif.setJobId(application.getJobId());
        userNotif.setMessage("You successfully applied for "
                + (job != null ? job.getTitle() : "the job"));
        userNotif.setType("APPLIED");
        userNotif.setRead(false);
        notificationRepository.save(userNotif);

        return saved;
    }

    // ================= APPLY WITH RESUME =================
    public Application applyWithResume(Application application) {
        return apply(application);
    }

    // ================= GET ALL =================
    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    public List<Application> getUserApplications(Long userId) {
        return applicationRepository.findByUserId(userId);
    }

    public List<Application> getJobApplications(Long jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    // ================= GET BY ID =================
    public Application getById(Long id) {
        return applicationRepository.findById(id).orElse(null);
    }

    // ================= ACCEPT / REJECT (UPDATE STATUS) =================
    /**
     * Called by the recruiter to accept or reject an application.
     * Sends an in-app notification AND an email to the candidate.
     */
    public Application updateStatus(Long id, String status) {

        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setStatus(status.toUpperCase());
        Application updated = applicationRepository.save(app);

        // Resolve related entities
        User candidate = userRepository.findById(app.getUserId()).orElse(null);
        Job job = jobRepository.findById(app.getJobId()).orElse(null);
        User recruiter = (job != null)
                ? userRepository.findById(job.getUserId()).orElse(null)
                : null;

        String jobTitle = job != null ? job.getTitle() : "the job";
        String company = job != null ? job.getCompany() : "";
        String recruiterEmail = recruiter != null ? recruiter.getEmail() : "ghalawadezahir@gmail.com";

        // ── In-app notification to candidate ──────────────────────────────────
        if (candidate != null) {
            String notifMsg;
            String notifType;

            if ("ACCEPTED".equalsIgnoreCase(status)) {
                notifMsg = "Congratulations! Your application for " + jobTitle
                        + " at " + company + " has been ACCEPTED.";
                notifType = "APPLICATION_ACCEPTED";
            } else if ("REJECTED".equalsIgnoreCase(status)) {
                notifMsg = "Your application for " + jobTitle
                        + " at " + company + " was not shortlisted this time.";
                notifType = "APPLICATION_REJECTED";
            } else {
                notifMsg = "Your application status for " + jobTitle + " is now: " + status;
                notifType = "STATUS_UPDATE";
            }

            Notification userNotif = new Notification();
            userNotif.setUserId(candidate.getId());
            userNotif.setJobId(app.getJobId());
            userNotif.setMessage(notifMsg);
            userNotif.setType(notifType);
            userNotif.setRead(false);
            notificationRepository.save(userNotif);

            // ── Email to candidate ─────────────────────────────────────────────
            emailService.sendApplicationStatusEmail(
                    candidate.getEmail(),
                    candidate.getName(),
                    jobTitle,
                    company,
                    status,
                    recruiterEmail
            );
        }

        // ── In-app notification to recruiter (confirmation) ───────────────────
        if (recruiter != null && job != null) {
            String candidateName = candidate != null ? candidate.getName() : "The candidate";
            Notification recruiterNotif = new Notification();
            recruiterNotif.setUserId(recruiter.getId());
            recruiterNotif.setJobId(job.getId());
            recruiterNotif.setMessage("You " + status.toLowerCase() + "ed "
                    + candidateName + "'s application for " + jobTitle);
            recruiterNotif.setType("RECRUITER_ACTION");
            recruiterNotif.setRead(false);
            notificationRepository.save(recruiterNotif);
        }

        return updated;
    }

    // ================= SCHEDULE INTERVIEW =================
    /**
     * Called by the recruiter to schedule an interview.
     * Sets status to INTERVIEW_SCHEDULED, sends in-app notification + email to candidate.
     */
    public Application scheduleInterview(Long id, String dateTime,
                                         String message, String location) {

        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setInterviewDateTime(dateTime);
        app.setMessage(message);
        app.setInterviewLocation(location);
        app.setStatus("INTERVIEW_SCHEDULED");

        Application updated = applicationRepository.save(app);

        // Resolve related entities
        User candidate = userRepository.findById(app.getUserId()).orElse(null);
        Job job = jobRepository.findById(app.getJobId()).orElse(null);
        User recruiter = (job != null)
                ? userRepository.findById(job.getUserId()).orElse(null)
                : null;

        String jobTitle = job != null ? job.getTitle() : "the job";
        String company = job != null ? job.getCompany() : "";
        String recruiterEmail = recruiter != null ? recruiter.getEmail() : "ghalawadezahir@gmail.com";

        // ── In-app notification to candidate ──────────────────────────────────
        if (candidate != null) {
            Notification userNotif = new Notification();
            userNotif.setUserId(candidate.getId());
            userNotif.setJobId(app.getJobId());
            userNotif.setMessage("Your interview for " + jobTitle + " at " + company
                    + " is scheduled on " + dateTime + " at " + location);
            userNotif.setType("INTERVIEW_SCHEDULED");
            userNotif.setRead(false);
            notificationRepository.save(userNotif);

            // ── Email to candidate ─────────────────────────────────────────────
            emailService.sendInterviewScheduledEmail(
                    candidate.getEmail(),
                    candidate.getName(),
                    jobTitle,
                    company,
                    dateTime,
                    location,
                    message,
                    recruiterEmail
            );
        }

        // ── In-app notification to recruiter (confirmation) ───────────────────
        if (recruiter != null && job != null) {
            String candidateName = candidate != null ? candidate.getName() : "The candidate";
            Notification recruiterNotif = new Notification();
            recruiterNotif.setUserId(recruiter.getId());
            recruiterNotif.setJobId(job.getId());
            recruiterNotif.setMessage("Interview scheduled for " + candidateName
                    + " (" + jobTitle + ") on " + dateTime);
            recruiterNotif.setType("INTERVIEW_SCHEDULED_CONFIRM");
            recruiterNotif.setRead(false);
            notificationRepository.save(recruiterNotif);
        }

        return updated;
    }

    // ================= RECRUITER DASHBOARD: all applications for recruiter's jobs =================
    /**
     * Returns all applications across all jobs posted by the given recruiter,
     * enriched with candidate info, job info, and interview details.
     */
    public List<java.util.Map<String, Object>> getApplicationsForRecruiter(Long recruiterId) {

        List<Job> recruiterJobs = jobRepository.findByUserId(recruiterId);
        List<java.util.Map<String, Object>> result = new ArrayList<>();

        for (Job job : recruiterJobs) {
            List<Application> apps = applicationRepository.findByJobId(job.getId());

            for (Application app : apps) {
                User candidate = userRepository.findById(app.getUserId()).orElse(null);

                java.util.Map<String, Object> map = new java.util.HashMap<>();
                map.put("applicationId", app.getId());
                map.put("status", app.getStatus());
                map.put("matchScore", app.getMatchScore());
                map.put("jobId", job.getId());
                map.put("jobTitle", job.getTitle());
                map.put("company", job.getCompany());
                map.put("requiredSkills", job.getRequiredSkills());
                map.put("candidateId", app.getUserId());
                map.put("candidateName", candidate != null ? candidate.getName() : "Unknown");
                map.put("candidateEmail", candidate != null ? candidate.getEmail() : "");
                map.put("candidateSkills", candidate != null ? candidate.getSkills() : "");
                map.put("candidateExperience", candidate != null ? candidate.getExperience() : "");
                map.put("resumePath", app.getResumePath());
                map.put("interviewDateTime", app.getInterviewDateTime());
                map.put("interviewLocation", app.getInterviewLocation());
                map.put("interviewMessage", app.getMessage());
                result.add(map);
            }
        }

        // Sort: APPLIED first, then by matchScore descending
        result.sort((a, b) -> {
            String sa = (String) a.get("status");
            String sb = (String) b.get("status");
            if ("APPLIED".equals(sa) && !"APPLIED".equals(sb)) return -1;
            if (!"APPLIED".equals(sa) && "APPLIED".equals(sb)) return 1;
            return Integer.compare((int) b.get("matchScore"), (int) a.get("matchScore"));
        });

        return result;
    }

    // ================= USER DASHBOARD =================
    /**
     * Returns all applications for a user, enriched with job info and interview details.
     */
    public List<ApplicationResponse> getUserApplicationsWithJob(Long userId) {

        List<Application> apps = applicationRepository.findByUserId(userId);
        List<ApplicationResponse> result = new ArrayList<>();

        for (Application app : apps) {
            Job job = jobRepository.findById(app.getJobId()).orElse(null);
            User user = userRepository.findById(app.getUserId()).orElse(null);

            result.add(new ApplicationResponse(
                    app.getId(),
                    app.getJobId(),
                    job != null ? job.getTitle() : "N/A",
                    job != null ? job.getDescription() : "N/A",
                    job != null ? job.getCompany() : "N/A",
                    app.getStatus(),
                    user != null ? user.getName() : "Unknown",
                    app.getMatchScore(),
                    app.getInterviewDateTime(),
                    app.getInterviewLocation(),
                    app.getMessage()
            ));
        }

        return result;
    }
}
