package com.learning.flightservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

  public static final String CREW_SCHEDULE_TOPIC = "crew-schedule-updates";
  public static final String CREW_ASSIGNMENT_REQUESTED = "crew-assignment-requested";
  public static final String CREW_RESERVATION_RESULTS = "crew-reservation-results";
  public static final String FLIGHT_CANCELLED = "flight-cancelled";

  @Bean
  NewTopic crewAssignmentRequestedTopic() {
    return TopicBuilder.name(CREW_ASSIGNMENT_REQUESTED).partitions(3).replicas(1).build();
  }

  @Bean
  NewTopic crewReservationResultsTopic() {
    return TopicBuilder.name(CREW_RESERVATION_RESULTS).partitions(3).replicas(1).build();
  }

  @Bean
  NewTopic flightCancelledTopic() {
    return TopicBuilder.name(FLIGHT_CANCELLED).partitions(3).replicas(1).build();
  }

  @Bean
  NewTopic crewScheduleUpdatesTopic() {
    return TopicBuilder.name(CREW_SCHEDULE_TOPIC).partitions(3).replicas(1).build();
  }
}
