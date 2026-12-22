package com.azure.upload.springbeanscope.pojo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;

@Configuration
public class Config {

  @Bean
  public User singletonUser() {
    return new User("SingletonUser", 1);
  }

  @Bean
  @Scope(value = "prototype", proxyMode = ScopedProxyMode.TARGET_CLASS)
  public User prototypeUser() {
    return new User("PrototypeUser", 2);
  }

}
