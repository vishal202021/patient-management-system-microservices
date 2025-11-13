package org.learner.notificationservice.controller;

import org.learner.notificationservice.Model.Notification;
import org.learner.notificationservice.repo.NotificationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    private final NotificationRepo notificationRepo;

    @Autowired
    public NotificationController(NotificationRepo notificationRepo) {
        this.notificationRepo = notificationRepo;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable String userId){
        List<Notification> notifications=notificationRepo.findByUserIdOrderByCreatedAtDesc(userId);
        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<String> markAsRead(@PathVariable String id) {
        UUID uuid = UUID.fromString(id);

        return notificationRepo.findById(uuid)
                .map(notification -> {
                    notification.setReadStatus(true);
                    notificationRepo.save(notification);
                    return ResponseEntity.ok("Notification marked as read successfully");
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(" Notification not found with id: " + id));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Notification>> getAllNotifications(){
        List<Notification> notifications=notificationRepo.findAllByOrderByCreatedAtDesc();
        return ResponseEntity.ok(notifications);
    }
}
