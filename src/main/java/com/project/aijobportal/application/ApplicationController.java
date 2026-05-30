package com.project.aijobportal.application;

import java.io.File;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.project.aijobportal.auth.JwtUtil;
import com.project.aijobportal.email.EmailService;
import com.project.aijobportal.job.Job;
import com.project.aijobportal.job.JobRepository;
import com.project.aijobportal.notification.NotificationRepository;
import com.project.aijobportal.user.User;
import com.project.aijobportal.user.UserService;

@RestController
@RequestMapping("/applications")
@CrossOrigin("*")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JobRepository jobRepository;

    public ApplicationController(ApplicationService applicationService,
                                 JwtUtil jwtUtil,
                                 UserService userService) {
        this.applicationService = applicationService;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    // ================= APPLY JOB =================
    @PostMapping("/apply/{jobId}")
    public String applyJob(@PathVariable Long jobId,
                           @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            String token = authHeader.substring(7);
            String email = jwtUtil.extractUsername(token);
            User user = userService.getUserByEmail(email);

            Application application = new Application();
            application.setUserId(user.getId());
            application.setJobId(jobId);
            application.setStatus("APPLIED");

            applicationService.apply(application);

            return "Applied successfully";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    // ================= APPLY WITH RESUME =================
    @PostMapping("/apply-with-resume/{jobId}")
    public String applyWithResume(
            @PathVariable Long jobId,
            @RequestParam("file") MultipartFile file,
            @RequestHeader("Authorization") String authHeader) {

        try {
            String token = authHeader.substring(7);
            String email = jwtUtil.extractUsername(token);
            User user = userService.getUserByEmail(email);

            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            File folder = new File(uploadDir);
            if (!folder.exists()) folder.mkdirs();

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File savedFile = new File(uploadDir + fileName);
            file.transferTo(savedFile);

            user.setResumePath(savedFile.getAbsolutePath());
            userService.save(user);

            Application app = new Application();
            app.setUserId(user.getId());
            app.setJobId(jobId);
            app.setStatus("APPLIED");
            app.setResumePath(savedFile.getAbsolutePath());

            applicationService.applyWithResume(app);

            return "Applied with resume successfully";

        } catch (IllegalStateException e) {
            return "Resume uploaded successfully (already applied)";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error uploading resume: " + e.getMessage();
        }
    }

    // ================= DOWNLOAD RESUME =================
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) throws MalformedURLException {

        Application app = applicationService.getById(id);
        if (app == null || app.getResumePath() == null) {
            return ResponseEntity.notFound().build();
        }

        Path path = Paths.get(app.getResumePath());
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + path.getFileName().toString() + "\"")
                .body(resource);
    }

    // ================= GET ALL APPLICATIONS =================
    @GetMapping
    public List<Map<String, Object>> getAllApplications() {

        List<Application> apps = applicationService.getAllApplications();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Application app : apps) {
            User user = userService.getUserById(app.getUserId());
            Job job = jobRepository.findById(app.getJobId()).orElse(null);

            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("status", app.getStatus());
            map.put("matchScore", app.getMatchScore());
            map.put("jobId", app.getJobId());
            map.put("userName", user != null ? user.getName() : "Unknown");
            map.put("userEmail", user != null ? user.getEmail() : "");
            map.put("job", job);
            map.put("interviewDateTime", app.getInterviewDateTime());
            map.put("interviewLocation", app.getInterviewLocation());
            map.put("interviewMessage", app.getMessage());
            result.add(map);
        }

        return result;
    }

    // ================= RECRUITER DASHBOARD =================
    /**
     * Returns all applications for all jobs posted by the given recruiter.
     * Each entry includes candidate info, match score, status, and interview details.
     *
     * GET /applications/recruiter/{recruiterId}
     */
    @GetMapping("/recruiter/{recruiterId}")
    public List<Map<String, Object>> getApplicationsForRecruiter(@PathVariable Long recruiterId) {
        return applicationService.getApplicationsForRecruiter(recruiterId);
    }

    // ================= ACCEPT APPLICATION =================
    /**
     * Recruiter accepts a candidate's application.
     * Sends in-app notification + email to the candidate.
     *
     * PUT /applications/accept/{applicationId}
     */
    @PutMapping("/accept/{id}")
    public Map<String, Object> acceptApplication(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Application updated = applicationService.updateStatus(id, "ACCEPTED");
            response.put("success", true);
            response.put("message", "Application accepted. Candidate has been notified.");
            response.put("application", updated);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    // ================= REJECT APPLICATION =================
    /**
     * Recruiter rejects a candidate's application.
     * Sends in-app notification + email to the candidate.
     *
     * PUT /applications/reject/{applicationId}
     */
    @PutMapping("/reject/{id}")
    public Map<String, Object> rejectApplication(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Application updated = applicationService.updateStatus(id, "REJECTED");
            response.put("success", true);
            response.put("message", "Application rejected. Candidate has been notified.");
            response.put("application", updated);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    // ================= GENERIC STATUS UPDATE =================
    /**
     * Generic status update (kept for backward compatibility).
     * PUT /applications/status/{id}?status=ACCEPTED
     */
    @PutMapping("/status/{id}")
    public Application updateStatus(@PathVariable Long id,
                                    @RequestParam String status) {
        return applicationService.updateStatus(id, status);
    }

    // ================= SCHEDULE INTERVIEW =================
    /**
     * Recruiter schedules an interview for a candidate.
     * Sets status to INTERVIEW_SCHEDULED, sends in-app notification + email.
     *
     * PUT /applications/interview/{applicationId}
     * Body params: dateTime, message (optional), location
     */
    @PutMapping("/interview/{id}")
    public Map<String, Object> scheduleInterview(
            @PathVariable Long id,
            @RequestParam String dateTime,
            @RequestParam(required = false, defaultValue = "") String message,
            @RequestParam String location) {

        Map<String, Object> response = new HashMap<>();
        try {
            Application updated = applicationService.scheduleInterview(id, dateTime, message, location);
            response.put("success", true);
            response.put("message", "Interview scheduled. Candidate has been notified.");
            response.put("application", updated);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    // ================= TOP 10 SKILLED APPLICANTS =================
    @GetMapping("/top10")
    public List<Map<String, Object>> getTop10Applicants() {

        List<Application> apps = applicationService.getAllApplications();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Application app : apps) {
            User user = userService.getUserById(app.getUserId());
            Job job = jobRepository.findById(app.getJobId()).orElse(null);

            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("status", app.getStatus());
            map.put("matchScore", app.getMatchScore());
            map.put("jobId", app.getJobId());
            map.put("userName", user != null ? user.getName() : "Unknown");
            map.put("userEmail", user != null ? user.getEmail() : "");
            map.put("userSkills", user != null ? user.getSkills() : "");
            map.put("job", job);
            result.add(map);
        }

        result.sort((a, b) -> Integer.compare(
                (int) b.get("matchScore"), (int) a.get("matchScore")));

        return result.stream().limit(10).collect(java.util.stream.Collectors.toList());
    }

    // ================= TOP 10 PER JOB ROLE =================
    @GetMapping("/top10-by-job")
    public List<Map<String, Object>> getTop10ByJob() {

        List<Application> apps = applicationService.getAllApplications();
        Map<Long, List<Map<String, Object>>> grouped = new HashMap<>();

        for (Application app : apps) {
            User user = userService.getUserById(app.getUserId());
            Job job = jobRepository.findById(app.getJobId()).orElse(null);

            Map<String, Object> entry = new HashMap<>();
            entry.put("id", app.getId());
            entry.put("status", app.getStatus());
            entry.put("matchScore", app.getMatchScore());
            entry.put("jobId", app.getJobId());
            entry.put("userName", user != null ? user.getName() : "Unknown");
            entry.put("userEmail", user != null ? user.getEmail() : "");
            entry.put("userSkills", user != null ? user.getSkills() : "");

            grouped.computeIfAbsent(app.getJobId(), k -> new ArrayList<>()).add(entry);
        }

        List<Map<String, Object>> result = new ArrayList<>();

        for (Map.Entry<Long, List<Map<String, Object>>> entry : grouped.entrySet()) {
            Long jobId = entry.getKey();
            Job job = jobRepository.findById(jobId).orElse(null);

            List<Map<String, Object>> applicants = entry.getValue();
            applicants.sort((a, b) -> Integer.compare(
                    (int) b.get("matchScore"), (int) a.get("matchScore")));

            List<Map<String, Object>> top10 = applicants.stream()
                    .limit(10).collect(java.util.stream.Collectors.toList());

            Map<String, Object> jobGroup = new HashMap<>();
            jobGroup.put("jobId", jobId);
            jobGroup.put("jobTitle", job != null ? job.getTitle() : "Unknown Job");
            jobGroup.put("company", job != null ? job.getCompany() : "");
            jobGroup.put("requiredSkills", job != null ? job.getRequiredSkills() : "");
            jobGroup.put("totalApplicants", applicants.size());
            jobGroup.put("applicants", top10);
            result.add(jobGroup);
        }

        result.sort((a, b) -> Integer.compare(
                (int) b.get("totalApplicants"), (int) a.get("totalApplicants")));

        return result;
    }

    // ================= MY APPLICATIONS (user dashboard) =================
    @GetMapping("/my")
    public Object getMyApplications(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String email = jwtUtil.extractUsername(token);
        User user = userService.getUserByEmail(email);
        return applicationService.getUserApplicationsWithJob(user.getId());
    }

    // ================= BY JOB =================
    @GetMapping("/job/{jobId}")
    public List<Map<String, Object>> getApplicationsByJob(@PathVariable Long jobId) {

        List<Application> apps = applicationService.getJobApplications(jobId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Application app : apps) {
            User user = userService.getUserById(app.getUserId());
            Job job = jobRepository.findById(app.getJobId()).orElse(null);

            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("status", app.getStatus());
            map.put("matchScore", app.getMatchScore());
            map.put("jobId", app.getJobId());
            map.put("userName", user != null ? user.getName() : "Unknown");
            map.put("userEmail", user != null ? user.getEmail() : "");
            map.put("job", job);
            map.put("interviewDateTime", app.getInterviewDateTime());
            map.put("interviewLocation", app.getInterviewLocation());
            map.put("interviewMessage", app.getMessage());
            result.add(map);
        }

        return result;
    }

    // ================= USER APPLICATIONS BY ID =================
    @GetMapping("/user/{userId}")
    public List<Application> getUserApplications(@PathVariable Long userId) {
        return applicationService.getUserApplications(userId);
    }

    // ================= USER APPLICATIONS WITH JOB DETAILS =================
    /**
     * Returns enriched application list for the user dashboard:
     * status (APPLIED / ACCEPTED / REJECTED / INTERVIEW_SCHEDULED),
     * job title, company, match score, and interview details when scheduled.
     *
     * GET /applications/with-job/{userId}
     */
    @GetMapping("/with-job/{userId}")
    public List<Map<String, Object>> getApplicationsWithJob(@PathVariable Long userId) {

        List<Application> apps = applicationService.getUserApplications(userId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Application app : apps) {
            Job job = jobRepository.findById(app.getJobId()).orElse(null);

            Map<String, Object> map = new HashMap<>();
            map.put("id", app.getId());
            map.put("status", app.getStatus());
            map.put("matchScore", app.getMatchScore());
            map.put("jobId", app.getJobId());
            map.put("jobTitle", job != null ? job.getTitle() : "N/A");
            map.put("company", job != null ? job.getCompany() : "N/A");
            map.put("location", job != null ? job.getLocation() : "N/A");
            map.put("job", job);

            // Interview details — only meaningful when INTERVIEW_SCHEDULED
            map.put("interviewDateTime", app.getInterviewDateTime());
            map.put("interviewLocation", app.getInterviewLocation());
            map.put("interviewMessage", app.getMessage());

            result.add(map);
        }

        return result;
    }
}
