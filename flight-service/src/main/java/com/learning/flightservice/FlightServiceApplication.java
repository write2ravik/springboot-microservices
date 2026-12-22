package com.learning.flightservice;

import com.learning.flightservice.ratelimit.RateLimitProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(RateLimitProperties.class)
public class FlightServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(FlightServiceApplication.class, args);
  }

}
