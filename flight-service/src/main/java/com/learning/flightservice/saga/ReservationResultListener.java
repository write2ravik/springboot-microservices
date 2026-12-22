package com.learning.flightservice.saga;

import com.learning.flightservice.config.KafkaTopicConfig;
import com.learning.flightservice.event.CrewReservationResult;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ReservationResultListener {

  private final AssignmentSagaService sagaService;

  public ReservationResultListener(AssignmentSagaService sagaService) {
    this.sagaService = sagaService;
  }

  @KafkaListener(topics = KafkaTopicConfig.CREW_RESERVATION_RESULTS, groupId = "flight-service-saga",
      properties = "spring.json.value.default.type=com.learning.flightservice.event.CrewReservationResult")
  public void onResult(CrewReservationResult result) {
    sagaService.onReservationResult(result);
  }
}
