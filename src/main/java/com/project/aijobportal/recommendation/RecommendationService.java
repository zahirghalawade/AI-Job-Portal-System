package com.project.aijobportal.recommendation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.aijobportal.job.Job;
import com.project.aijobportal.job.JobRepository;
import com.project.aijobportal.user.User;
import com.project.aijobportal.user.UserRepository;

@Service
public class RecommendationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    public List<Map<String, Object>> getRecommendedJobs(Long userId) {

        User user = userRepository.findById(userId).orElse(null);

        if (user == null || user.getSkills() == null) {
            return Collections.emptyList();
        }

        // 🔹 Convert user skills
        Set<String> userSkills = Arrays.stream(user.getSkills().toLowerCase().split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        List<Job> jobs = jobRepository.findAll();

        List<Map<String, Object>> result = new ArrayList<>();

        for (Job job : jobs) {

            // ✅ FIX HERE
            if (job.getRequiredSkills() == null) continue;

            // 🔹 Convert job skills
            Set<String> jobSkills = Arrays.stream(job.getRequiredSkills().toLowerCase().split(","))
                    .map(String::trim)
                    .collect(Collectors.toSet());

            // 🔹 Match skills
            Set<String> matched = new HashSet<>(userSkills);
            matched.retainAll(jobSkills);

            int matchScore = (int) ((double) matched.size() / jobSkills.size() * 100);

            // 🔥 FILTER (only good matches)
            if (matchScore >= 30) {

                Map<String, Object> map = new HashMap<>();
                map.put("jobId", job.getId());
                map.put("title", job.getTitle());
                map.put("company", job.getCompany());
                map.put("matchScore", matchScore);

                // 🔥 EXTRA FEATURE
                map.put("matchedSkills", matched);

                result.add(map);
            }
        }

        // 🔹 Sort by best match
        result.sort((a, b) -> (int) b.get("matchScore") - (int) a.get("matchScore"));

        // 🔥 LIMIT TOP 5
        return result.stream().limit(5).toList();
    }
}