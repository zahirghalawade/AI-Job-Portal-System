package com.project.aijobportal.otp;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.aijobportal.email.EmailService;

@Service
public class OtpService {

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private EmailService emailService;

    // 🔹 Generate 6-digit OTP
    public String generateOtp() {
        return String.valueOf(new Random().nextInt(900000) + 100000);
    }

    // 🔹 Save OTP in DB + SEND EMAIL
    public void saveOtp(String email, String otp) {

        Otp otpEntity = otpRepository.findByEmail(email)
                .orElse(new Otp());

        otpEntity.setEmail(email);
        otpEntity.setOtp(otp);
        otpEntity.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        otpRepository.save(otpEntity);

        // 🔥 SEND EMAIL HERE
        emailService.sendOtp(email, otp);
    }

    // 🔹 Verify OTP
    public boolean verifyOtp(String email, String otp) {

        Optional<Otp> optionalOtp = otpRepository.findByEmail(email);

        if (optionalOtp.isEmpty()) {
            return false;
        }

        Otp otpEntity = optionalOtp.get();

        // Check expiry
        if (otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
            return false;
        }

        return otpEntity.getOtp().equals(otp);
    }

    // 🔹 Delete OTP after success
    public void deleteOtp(String email) {
        otpRepository.findByEmail(email)
                .ifPresent(otpRepository::delete);
    }
}