package com.learning.flightservice.outbox;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class OutboxRelay {

  private final OutboxEventRepository outboxEventRepository;
  private final KafkaTemplate<String, String> kafkaTemplate;

  public OutboxRelay(OutboxEventRepository outboxEventRepository,
                     KafkaTemplate<String, String> kafkaTemplate) {
    this.outboxEventRepository = outboxEventRepository;
    this.kafkaTemplate = kafkaTemplate;
  }

  @Scheduled(fixedRate = 2000)
  public void publishPending() {
    List<OutboxEvent> pending = outboxEventRepository.findTop50ByPublishedAtIsNullOrderByIdAsc();
    for (OutboxEvent row : pending) {
      try {
        var result = kafkaTemplate.send(row.getTopic(), row.getMessageKey(), row.getPayload())
            .get(5, TimeUnit.SECONDS);
        outboxEventRepository.markPublished(row.getId(), Instant.now());
        log.info("Relayed {} to partition {} at offset {}", row.getEventId(),
            result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
      } catch (Exception e) {
        if (e instanceof InterruptedException) {
          Thread.currentThread().interrupt();
        }
        log.warn("Could not relay {}: {}. Will retry.", row.getEventId(), e.getMessage());
        break;
      }
    }
  }
}
