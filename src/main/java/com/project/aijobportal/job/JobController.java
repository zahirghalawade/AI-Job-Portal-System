package com.project.aijobportal.job;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import com.project.aijobportal.auth.JwtUtil;
import com.project.aijobportal.user.UserRepository;
import com.project.aijobportal.user.User;

@RestController
@RequestMapping("/jobs")
@CrossOrigin("*")

public class JobController {
	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private UserRepository userRepository;

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // ================= GET ALL JOBS =================
    @GetMapping
    public List<Job> getAllJobs() {
        return jobService.getAllJobs();
    }

    // ================= CREATE JOB =================
    @PostMapping
    public Job createJob(@RequestBody Job job,
                         @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        String email = jwtUtil.extractUsername(token);

        User recruiter = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        job.setUserId(recruiter.getId());

        return jobService.saveJob(job);
    }

    // ================= AI RECOMMENDED JOBS =================
    @GetMapping("/recommended/{userId}")
    public List<Job> getRecommendedJobs(@PathVariable Long userId) {
        return jobService.getRecommendedJobs(userId);
    }
}