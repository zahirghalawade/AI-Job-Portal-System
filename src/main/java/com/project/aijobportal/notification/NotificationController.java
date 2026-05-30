package com.project.aijobportal.notification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@CrossOrigin("*")
public class NotificationController {

    @Autowired
    private NotificationRepository notificationRepository;

    // 🔥 EXISTING (or ADD if not present)
    @GetMapping("/{userId}")
    public List<Notification> getNotifications(@PathVariable Long userId) {

        System.out.println("🔥 API HIT: /notifications/" + userId);

        try {
            List<Notification> list = notificationRepository.findByUserId(userId);

            System.out.println("🔥 DB RESULT: " + list.size());

            return list;

        } catch (Exception e) {
            System.out.println("🔥 ERROR IN NOTIFICATION API");
            e.printStackTrace(); // 🔥 VERY IMPORTANT
            return List.of(); // prevent crash
        }
    }
    // 🔥 ADDED ONLY (MARK AS READ)
    @PutMapping("/read/{id}")
    public void markAsRead(@PathVariable Long id) {
        Notification n = notificationRepository.findById(id).orElse(null);
        if (n != null) {
            n.setRead(true);
            notificationRepository.save(n);
        }
    }

    // 🔥 ADDED ONLY (UNREAD COUNT)
    @GetMapping("/unread/{userId}")
    public long getUnreadCount(@PathVariable Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }
}