package com.project.aijobportal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                // ✅ Allow all static pages
                .requestMatchers(
                        "/",
                        "/index.html",
                        "/login.html",
                        "/register.html",
                        "/dashboard.html",
                        "/recruiter.html",
                        "/jobs.html",
                        "/job-details.html",
                        "/profile.html",
                        "/applications.html",
                        "/forgot.html",
                        "/otp.html",
                        "/reset.html",
                        "/notification.wav",
                        "/css/**",
                        "/js/**",
                        "/images/**"
                ).permitAll()

                // ✅ Allow APIs
                .requestMatchers(
                        "/auth/**",
                        "/user/**",
                        "/jobs/**",
                        "/applications/**",
                        "/otp/**"
                ).permitAll()

                .anyRequest().permitAll() // 🔥 for demo (no blocking)
            )

            .formLogin(form -> form.disable()) // ❌ Disable default login page
            .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}