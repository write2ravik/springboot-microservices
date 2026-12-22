package com.learning.notificationservice.service;

import com.learning.notificationservice.entity.Notification;
import com.learning.notificationservice.event.CrewScheduleEvent;
import com.learning.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

  private final NotificationRepository notificationRepository;

  @Transactional
  public void handle(CrewScheduleEvent event) {
    if (notificationRepository.existsByEventId(event.eventId())) {          // idempotency check
      log.info("Duplicate event {}: already handled, skipping", event.eventId());
      return;
    }

    String message = "Hi %s, you are assigned as %s on flight %s departing %s"
        .formatted(event.crewName(), event.role(), event.flightNumber(), event.departureTime());

    Notification n = new Notification();
    n.setEventId(event.eventId());
    n.setEmployeeNumber(event.employeeNumber());
    n.setMessage(message);
    n.setCreatedAt(Instant.now());
    notificationRepository.save(n);

    log.info("NOTIFY {}: {}", event.employeeNumber(), message);   // a real service would send email/SMS here
  }
}