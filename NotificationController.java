package com.smarttourism.controller;

import com.smarttourism.dto.ActivityDtos.NotificationResponse;
import com.smarttourism.dto.AuthDtos.MessageResponse;
import com.smarttourism.security.SecurityUtils;
import com.smarttourism.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> list() {
        return ResponseEntity.ok(notificationService.getForUser(SecurityUtils.requireCurrentUserId()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount() {
        return ResponseEntity.ok(Map.of("count", notificationService.getUnreadCount(SecurityUtils.requireCurrentUserId())));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<MessageResponse> markRead(@PathVariable Long id) {
        notificationService.markAsRead(id, SecurityUtils.requireCurrentUserId());
        return ResponseEntity.ok(new MessageResponse("Notification marked as read."));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<MessageResponse> markAllRead() {
        notificationService.markAllAsRead(SecurityUtils.requireCurrentUserId());
        return ResponseEntity.ok(new MessageResponse("All notifications marked as read."));
    }
}
