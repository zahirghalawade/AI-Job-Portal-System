package com.project.aijobportal.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserId(Long userId);

    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    // 🔥 ADDED ONLY
    long countByUserIdAndReadFalse(Long userId);
}