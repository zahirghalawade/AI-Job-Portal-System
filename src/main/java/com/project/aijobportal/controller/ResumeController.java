package com.project.aijobportal.controller;

import com.project.aijobportal.dto.ResumeAnalysisResult;
import com.project.aijobportal.user.User;
import com.project.aijobportal.user.UserRepository;
import com.project.aijobportal.user.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/resume")
@CrossOrigin(origins = "*")
public class ResumeController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    // ================= UPLOAD RESUME (auto-analyzes on upload) =================
    @PostMapping("/upload")
    public Map<String, Object> uploadResume(
            @RequestParam("userId") Long userId,
            @RequestParam("file") MultipartFile file) {

        Map<String, Object> response = new HashMap<>();

        try {
            if (userId == null) {
                response.put("success", false);
                response.put("message", "UserId is missing");
                return response;
            }

            if (file == null || file.isEmpty()) {
                response.put("success", false);
                response.put("message", "File is missing");
                return response;
            }

            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "User not found");
                return response;
            }

            User user = userOpt.get();

            // Create uploads folder if it doesn't exist
            File folder = new File(UPLOAD_DIR);
            if (!folder.exists()) {
                folder.mkdirs();
            }

            // Save file to disk
            String fileName = userId + "_" + file.getOriginalFilename();
            File savedFile = new File(UPLOAD_DIR + fileName);
            file.transferTo(savedFile);

            // Save path in DB
            user.setResumePath(savedFile.getAbsolutePath());

            // ── Auto-analyze: extract skills + summary immediately on upload ──
            ResumeAnalysisResult analysis = userService.analyzeResumeFull(savedFile);
            user.setSkills(analysis.getSkills());
            user.setResumeSummary(analysis.getSummary());

            userRepository.save(user);

            response.put("success", true);
            response.put("message", "Resume uploaded and analysed successfully");
            response.put("skills", analysis.getSkills());
            response.put("summary", analysis.getSummary());

            return response;

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Upload failed: " + e.getMessage());
            return response;
        }
    }

    // ================= ANALYZE RESUME (skills only, quick) =================
    @PostMapping("/analyze")
    public Map<String, Object> analyzeResume(@RequestParam Long userId) {

        Map<String, Object> response = new HashMap<>();

        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "User not found");
                return response;
            }

            User user = userOpt.get();

            if (user.getResumePath() == null) {
                response.put("success", false);
                response.put("message", "No resume uploaded");
                return response;
            }

            File file = new File(user.getResumePath());
            if (!file.exists()) {
                response.put("success", false);
                response.put("message", "Resume file not found on server");
                return response;
            }

            String skills = userService.extractSkillsFromResume(file);
            user.setSkills(skills);
            userRepository.save(user);

            response.put("success", true);
            response.put("skills", skills);

            return response;

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Analysis failed: " + e.getMessage());
            return response;
        }
    }

    // ================= FULL ANALYSIS (skills + summary + domains) =================
    /**
     * Performs a comprehensive resume analysis:
     * - Extracts skills from the full resume text (languages, frameworks, tools, soft skills)
     * - Analyses project descriptions to infer additional skills
     * - Generates a human-readable summary covering domains, project areas, and experience level
     * - Saves both skills and summary to the user profile
     *
     * POST /resume/analyze-full?userId=1
     */
    @PostMapping("/analyze-full")
    public Map<String, Object> analyzeResumeFull(@RequestParam Long userId) {

        Map<String, Object> response = new HashMap<>();

        try {
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "User not found");
                return response;
            }

            User user = userOpt.get();

            if (user.getResumePath() == null) {
                response.put("success", false);
                response.put("message", "No resume uploaded. Please upload a resume first.");
                return response;
            }

            File file = new File(user.getResumePath());
            if (!file.exists()) {
                response.put("success", false);
                response.put("message", "Resume file not found on server");
                return response;
            }

            // Full analysis: skills + summary
            ResumeAnalysisResult analysis = userService.analyzeResumeFull(file);

            user.setSkills(analysis.getSkills());
            user.setResumeSummary(analysis.getSummary());
            userRepository.save(user);

            response.put("success", true);
            response.put("skills", analysis.getSkills());
            response.put("summary", analysis.getSummary());
            response.put("message", "Resume fully analysed and profile updated");

            return response;

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Full analysis failed: " + e.getMessage());
            return response;
        }
    }

    // ================= GET RESUME SUMMARY =================
    /**
     * Returns the stored resume summary and skills for a user's profile page.
     * GET /resume/summary/{userId}
     */
    @GetMapping("/summary/{userId}")
    public Map<String, Object> getResumeSummary(@PathVariable Long userId) {

        Map<String, Object> response = new HashMap<>();

        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        User user = userOpt.get();

        response.put("success", true);
        response.put("skills", user.getSkills() != null ? user.getSkills() : "");
        response.put("summary", user.getResumeSummary() != null ? user.getResumeSummary() : "");
        response.put("hasResume", user.getResumePath() != null);

        return response;
    }

    // ================= DOWNLOAD RESUME =================
    @GetMapping("/download/{userId}")
    public ResponseEntity<InputStreamResource> downloadResume(@PathVariable Long userId)
            throws FileNotFoundException {

        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty() || userOpt.get().getResumePath() == null) {
            return ResponseEntity.notFound().build();
        }

        File file = new File(userOpt.get().getResumePath());

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + file.getName())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.length())
                .body(resource);
    }
}
