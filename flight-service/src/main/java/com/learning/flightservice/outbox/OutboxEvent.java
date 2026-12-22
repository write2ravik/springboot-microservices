package com.learning.flightservice.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@NoArgsConstructor
public class OutboxEvent {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 100)
  private String eventId;                // e.g. "assignment-42"; the consumer dedupes on this

  @Column(nullable = false, length = 100)
  private String topic;

  @Column(nullable = false, length = 100)
  private String messageKey;             // Kafka key (flightId) → keeps per-flight order

  @Column(nullable = false, columnDefinition = "text")
  private String payload;                // the event as JSON

  @Column(nullable = false)
  private Instant createdAt;

  private Instant publishedAt;           // null = still waiting to be sen
}
