package com.project.aijobportal.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Check if email already exists (for registration)
    boolean existsByEmail(String email);

    // Find user by email (used in login & forgot password)
    Optional<User> findByEmail(String email);
}