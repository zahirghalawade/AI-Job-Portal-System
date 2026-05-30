package com.project.aijobportal.email;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // 🔹 General Email Method (already you had)
    public void sendEmail(String to, String subject, String body, String recruiterEmail) {

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            // ✅ Sender (your email)
            message.setFrom("ghalawadezahir@gmail.com");

            // 🔥 IMPORTANT: reply goes to recruiter
            message.setReplyTo(recruiterEmail);

            mailSender.send(message);

            System.out.println("✅ EMAIL SENT to " + to);

        } catch (Exception e) {
            System.out.println("❌ EMAIL FAILED: " + e.getMessage());
        }
    }
    public void sendEmail(String to, String subject, String body) {
        sendEmail(to, subject, body, "ghalawadezahir@gmail.com");
    }
    // 🔥 OTP Email Method (already you had)
    public void sendOtp(String toEmail, String otp) {

        String subject = "Password Reset OTP";
        String body = "Your OTP is: " + otp + "\nValid for 5 minutes.";

        sendEmail(toEmail, subject, body);
    }

    // 🔥 NEW: Job Match Email Notification (ADDED ONLY)
    public void sendJobMatchEmail(String toEmail, String jobTitle, String company, String recruiterEmail) {

        String subject = "🔥 New Job Match Found!";
        
        String body = "Good news!\n\n"
                + "A job matching your skills is available.\n\n"
                + "Job Title: " + jobTitle + "\n"
                + "Company: " + company + "\n\n"
                + "Recruiter: " + recruiterEmail + "\n\n"
                + "Login to your dashboard and apply now.\n\n"
                + "AI Job Portal";

        sendEmail(toEmail, subject, body, recruiterEmail); // 🔥 IMPORTANT
    }

    // ── Application status update email (ACCEPTED / REJECTED) ──────────────
    public void sendApplicationStatusEmail(String toEmail, String candidateName,
                                           String jobTitle, String company,
                                           String status, String recruiterEmail) {

        boolean accepted = "ACCEPTED".equalsIgnoreCase(status);

        String subject = accepted
                ? "Congratulations! Your application for " + jobTitle + " has been Accepted"
                : "Update on your application for " + jobTitle;

        String body;
        if (accepted) {
            body = "Dear " + candidateName + ",\n\n"
                    + "We are pleased to inform you that your application for the position of\n"
                    + jobTitle + " at " + company + " has been ACCEPTED.\n\n"
                    + "The recruiter will be in touch with you shortly regarding next steps.\n\n"
                    + "Best regards,\n"
                    + "AI Job Portal";
        } else {
            body = "Dear " + candidateName + ",\n\n"
                    + "Thank you for applying for " + jobTitle + " at " + company + ".\n\n"
                    + "After careful consideration, we regret to inform you that your application\n"
                    + "has not been shortlisted at this time.\n\n"
                    + "We encourage you to keep applying for other opportunities.\n\n"
                    + "Best regards,\n"
                    + "AI Job Portal";
        }

        sendEmail(toEmail, subject, body, recruiterEmail);
    }

    // ── Interview scheduled email ───────────────────────────────────────────
    public void sendInterviewScheduledEmail(String toEmail, String candidateName,
                                            String jobTitle, String company,
                                            String dateTime, String location,
                                            String message, String recruiterEmail) {

        String subject = "Interview Scheduled: " + jobTitle + " at " + company;

        String body = "Dear " + candidateName + ",\n\n"
                + "Your interview has been scheduled for the position of " + jobTitle
                + " at " + company + ".\n\n"
                + "Interview Details:\n"
                + "  Date & Time : " + dateTime + "\n"
                + "  Location    : " + location + "\n\n"
                + (message != null && !message.isBlank()
                        ? "Message from Recruiter:\n" + message + "\n\n"
                        : "")
                + "Please be on time and carry a copy of your resume.\n\n"
                + "Best regards,\n"
                + "AI Job Portal";

        sendEmail(toEmail, subject, body, recruiterEmail);
    }
}