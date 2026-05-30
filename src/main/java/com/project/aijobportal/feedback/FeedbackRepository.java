package com.project.aijobportal.feedback;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.aijobportal.feedback.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

}