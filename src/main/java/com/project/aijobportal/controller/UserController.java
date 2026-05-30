package com.project.aijobportal.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.project.aijobportal.user.User;
import com.project.aijobportal.user.UserService;

import java.io.File;

@RestController
@RequestMapping("/user")
@CrossOrigin("*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

   
    @GetMapping("/profile/{userId}")
    public User getProfileById(@PathVariable Long userId) {
        return userService.getUserById(userId);
    }

    // ✅ UPDATE PROFILE (FIXED)
    @PutMapping("/profile")
    public User updateProfile(@RequestBody User updatedUser) {

        // 🔴 get existing user
        User existingUser = userService.getUserByEmail(updatedUser.getEmail());

        if (existingUser == null) {
            return null;
        }

        // ✅ update only profile fields
        existingUser.setName(updatedUser.getName());
        existingUser.setCompany(updatedUser.getCompany());
        existingUser.setExperience(updatedUser.getExperience());
        existingUser.setSkills(updatedUser.getSkills());

        // 🔥 NEW (phone support if exists)
        if (updatedUser.getPhone() != null) {
            existingUser.setPhone(updatedUser.getPhone());
        }

        // ❌ DO NOT CHANGE PASSWORD

        return userService.save(existingUser);
    }
    
    @PutMapping("/profile/{userId}")
    public User updateProfileById(@PathVariable Long userId, @RequestBody User updatedUser) {

        User existingUser = userService.getUserById(userId);

        if (existingUser == null) {
            return null;
            
        }

        existingUser.setName(updatedUser.getName());
        existingUser.setCompany(updatedUser.getCompany());
        existingUser.setExperience(updatedUser.getExperience());
        existingUser.setSkills(updatedUser.getSkills());

        if (updatedUser.getPhone() != null) {
            existingUser.setPhone(updatedUser.getPhone());
        }

        return userService.save(existingUser);
    }
    @PutMapping("/recruiter/{userId}")
    public User updateRecruiter(@PathVariable Long userId, @RequestBody User updatedUser) {

        User existingUser = userService.getUserById(userId);

        if (existingUser == null) {
            return null;
        }

        existingUser.setName(updatedUser.getName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setCompany(updatedUser.getCompany());
        existingUser.setExperience(updatedUser.getExperience());

        existingUser.setRole("RECRUITER");

        return userService.save(existingUser);
    }

    // ✅ RESUME UPLOAD + FULL SKILL EXTRACTION + SUMMARY
    @PostMapping("/upload-resume/{userId}")
    public String uploadResume(@PathVariable Long userId,
                               @RequestParam("file") MultipartFile file) {

        try {
            if (file == null || file.isEmpty()) {
                return "No file selected";
            }

            String uploadDir = System.getProperty("user.dir") + "/uploads/";

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String originalName = file.getOriginalFilename().replaceAll(" ", "_");
            String fileName = System.currentTimeMillis() + "_" + originalName;

            File dest = new File(uploadDir + fileName);

            file.transferTo(dest);

            User user = userService.getUserById(userId);
            if (user == null) {
                return "User not found";
            }

            // Full analysis: extract skills + generate summary from entire resume
            com.project.aijobportal.dto.ResumeAnalysisResult analysis =
                    userService.analyzeResumeFull(dest);

            user.setResumePath(dest.getAbsolutePath());
            user.setSkills(analysis.getSkills());
            user.setResumeSummary(analysis.getSummary());

            userService.save(user);

            return "Resume uploaded and analysed successfully. Skills: " + analysis.getSkills();

        } catch (Exception e) {
            e.printStackTrace();
            return "Upload failed: " + e.getMessage();
        }
    }

    // 🔥 NEW: PROFILE IMAGE UPLOAD (ONLY ADDITION)
    @PostMapping("/upload-profile/{userId}")
    public String uploadProfile(@PathVariable Long userId,
                                @RequestParam("file") MultipartFile file){

        try{
            // Use project working directory so WebConfig can serve it
            String uploadDir = System.getProperty("user.dir") + "/uploads/profile/";

            File dir = new File(uploadDir);
            if(!dir.exists()){
                dir.mkdirs();
            }

            String originalName = file.getOriginalFilename().replaceAll(" ", "_");
            String fileName = System.currentTimeMillis() + "_" + originalName;

            File dest = new File(uploadDir + fileName);

            file.transferTo(dest);

            User user = userService.getUserById(userId);

            if(user == null){
                return "User not found";
            }

            // Store as a relative URL path so the frontend can load it via /uploads/...
            user.setProfileImage("/uploads/profile/" + fileName);

            userService.save(user);

            return "Profile image uploaded successfully";

        }catch(Exception e){
            e.printStackTrace();
            return "Upload failed";
        }
    }
}