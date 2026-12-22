package com.learning.notificationservice.listener;

import com.learning.notificationservice.event.CrewScheduleEvent;
import com.learning.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CrewScheduleListener {

  private final NotificationService notificationService;

  @KafkaListener(topics = "crew-schedule-updates")
  public void onEvent(ConsumerRecord<String, CrewScheduleEvent> record) {
    log.info("Received key={} partition={} offset={}", record.key(), record.partition(), record.offset());
    notificationService.handle(record.value());
  }
}