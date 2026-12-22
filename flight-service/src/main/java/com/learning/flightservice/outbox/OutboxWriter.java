package com.learning.flightservice.outbox;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Component
public class OutboxWriter {

  private final OutboxEventRepository outboxEventRepository;
  private final JsonMapper jsonMapper;

  public OutboxWriter(OutboxEventRepository outboxEventRepository,
                      JsonMapper jsonMapper) {
    this.outboxEventRepository = outboxEventRepository;
    this.jsonMapper = jsonMapper;
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public void add(String topic, String messageKey, String eventId, Object event) {
    OutboxEvent row = new OutboxEvent();
    row.setTopic(topic);
    row.setMessageKey(messageKey);
    row.setEventId(eventId);
    row.setPayload(jsonMapper.writeValueAsString(event));
    row.setCreatedAt(Instant.now());
    outboxEventRepository.save(row);
  }
}
