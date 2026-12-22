package com.learning.flightservice.event;

import com.learning.flightservice.config.KafkaTopicConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@Deprecated // no longer in use as we introduced the OutBoxWriter
public class CrewEventPublisher {

  private final KafkaTemplate<String, CrewScheduleEvent> kafkaTemplate;

  public CrewEventPublisher(KafkaTemplate<String, CrewScheduleEvent> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  public void publish(CrewScheduleEvent crewScheduleEvent) {
    try {
      SendResult<String, CrewScheduleEvent> result = kafkaTemplate
          .send(KafkaTopicConfig.CREW_SCHEDULE_TOPIC,
              String.valueOf(crewScheduleEvent.flightId()), crewScheduleEvent)
          .get(5, TimeUnit.SECONDS);

      log.info("Published {} to partition {} at offset {}", crewScheduleEvent.eventId(),
          result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
    } catch (Exception e) {
      if (e instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      throw new IllegalStateException("Could not publish " + crewScheduleEvent.eventId(), e);
    }
  }
}
