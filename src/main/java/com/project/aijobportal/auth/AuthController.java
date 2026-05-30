package com.project.aijobportal.auth;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.aijobportal.otp.OtpService;
import com.project.aijobportal.user.User;
import com.project.aijobportal.user.UserRepository;

@RestController
@RequestMapping("/auth") // ✅ FIXED (removed /api)
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private OtpService otpService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ================= REGISTER =================
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {

        Map<String, Object> response = new HashMap<>();

        if (user.getEmail() == null || user.getPassword() == null) {
            response.put("success", false);
            response.put("message", "Email and password required");
            return response;
        }

        String email = user.getEmail().trim().toLowerCase();

        if (!email.endsWith("@gmail.com")) {
            response.put("success", false);
            response.put("message", "Email must end with @gmail.com");
            return response;
        }

        if (userRepository.existsByEmail(email)) {
            response.put("success", false);
            response.put("message", "Email already registered");
            return response;
        }

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");  // default role
        } else {
            user.setRole(user.getRole().toUpperCase().trim()); // recruiter/user
        }
        userRepository.save(user);

        response.put("success", true);
        response.put("message", "User registered successfully");

        return response;
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {

        Map<String, Object> response = new HashMap<>();

        if (request.getEmail() == null || request.getPassword() == null) {
            response.put("success", false);
            response.put("message", "Email and password required");
            return response;
        }

        String email = request.getEmail().trim().toLowerCase();
        String password = request.getPassword().trim();

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(password, user.getPassword())) {
            response.put("success", false);
            response.put("message", "Invalid password");
            return response;
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

        response.put("success", true);
        response.put("token", token);
        response.put("userId", user.getId());
        response.put("role", user.getRole().toUpperCase().trim());

        return response;
    }

    // ================= SEND OTP =================
    @PostMapping("/forgot-password")
    public Map<String, Object> sendOtp(@RequestParam String email) {

        Map<String, Object> response = new HashMap<>();

        if (email == null) {
            response.put("success", false);
            response.put("message", "Email required");
            return response;
        }

        email = email.trim().toLowerCase();

        if (!userRepository.existsByEmail(email)) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        String otp = otpService.generateOtp();
        otpService.saveOtp(email, otp);

        response.put("success", true);
        response.put("message", "OTP sent successfully");

        return response;
    }

    // ================= VERIFY OTP =================
    @PostMapping("/verify-otp")
    public Map<String, Object> verifyOtp(@RequestBody Map<String, String> request) {

        Map<String, Object> response = new HashMap<>();

        String email = request.get("email");
        String otp = request.get("otp");

        if (email == null || otp == null) {
            response.put("success", false);
            response.put("message", "Invalid request");
            return response;
        }

        boolean isValid = otpService.verifyOtp(email.trim().toLowerCase(), otp.trim());

        response.put("success", isValid);
        response.put("message", isValid ? "Valid OTP" : "Invalid or Expired OTP");

        return response;
    }

    // ================= RESET PASSWORD =================
    @PostMapping("/reset-password")
    public Map<String, Object> resetPassword(@RequestParam String email,
                                             @RequestParam String otp,
                                             @RequestParam String newPassword) {

        Map<String, Object> response = new HashMap<>();

        if (email == null || otp == null || newPassword == null) {
            response.put("success", false);
            response.put("message", "Invalid request");
            return response;
        }

        email = email.trim().toLowerCase();

        boolean isValid = otpService.verifyOtp(email, otp);

        if (!isValid) {
            response.put("success", false);
            response.put("message", "Invalid or Expired OTP");
            return response;
        }

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "User not found");
            return response;
        }

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        otpService.deleteOtp(email);

        response.put("success", true);
        response.put("message", "Password reset successful");

        return response;
    }
}