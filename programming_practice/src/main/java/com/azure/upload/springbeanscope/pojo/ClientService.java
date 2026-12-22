package com.azure.upload.springbeanscope.pojo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClientService {

  @Autowired
  Config config;

  public void testUsers() {
    System.out.println("Singleton User1: " + config.singletonUser());
    System.out.println("Prototype User1: " + config.prototypeUser());

    System.out.println("Singleton User2: " + config.singletonUser());
    System.out.println("Prototype User2: " + config.prototypeUser());
  }
}
