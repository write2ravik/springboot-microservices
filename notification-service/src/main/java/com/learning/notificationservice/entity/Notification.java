package com.learning.notificationservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notification {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 100)   // the database also refuses duplicates
  private String eventId;

  @Column(nullable = false, length = 20)
  private String employeeNumber;

  @Column(nullable = false, length = 500)
  private String message;

  @Column(nullable = false)
  private Instant createdAt;
}