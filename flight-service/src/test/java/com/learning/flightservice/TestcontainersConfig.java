package com.learning.flightservice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {

  @Bean
  @ServiceConnection   // Spring Boot reads the container's URL/user/password; no datasource properties needed
  PostgreSQLContainer postgres() {
    return new PostgreSQLContainer(
        DockerImageName.parse("docker.io/library/postgres:17").asCompatibleSubstituteFor("postgres"));
  }
}