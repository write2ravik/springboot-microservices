package com.learning.notificationservice.repository;

import com.learning.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
  boolean existsByEventId(String eventId);

  List<Notification> findAllByOrderByCreatedAtDesc();
}