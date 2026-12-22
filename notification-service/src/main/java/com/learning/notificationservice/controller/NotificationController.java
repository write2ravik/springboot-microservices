package com.learning.notificationservice.controller;

import com.learning.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

  private final NotificationRepository notificationRepository;

  public record NotificationResponse(String eventId, String employeeNumber, String message, Instant createdAt) {
  }

  @GetMapping
  public List<NotificationResponse> all() {
    return notificationRepository.findAllByOrderByCreatedAtDesc().stream()
        .map(n -> new NotificationResponse(n.getEventId(), n.getEmployeeNumber(), n.getMessage(), n.getCreatedAt()))
        .toList();
  }
}