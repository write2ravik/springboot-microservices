package com.learning.crewservice.schedule;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CrewScheduleListener {

  private final CrewScheduleProjector crewScheduleProjector;

  public CrewScheduleListener(CrewScheduleProjector crewScheduleProjector) {
    this.crewScheduleProjector = crewScheduleProjector;
  }

  @KafkaListener(topics = "crew-schedule-updates")
  public void onEvent(CrewScheduleEvent event) {
    crewScheduleProjector.apply(event);
  }
}
