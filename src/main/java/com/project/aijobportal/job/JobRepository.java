package com.project.aijobportal.job;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // All jobs posted by a specific recruiter
    List<Job> findByUserId(Long userId);
}