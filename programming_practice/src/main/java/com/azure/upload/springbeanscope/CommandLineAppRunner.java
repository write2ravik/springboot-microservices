package com.azure.upload.springbeanscope;

import com.azure.upload.springbeanscope.pojo.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CommandLineAppRunner implements CommandLineRunner {

  @Autowired
  private ClientService clientService;

  @Override
  public void run(String... args) throws Exception {
    System.out.println("Testing Bean Scopes:");

    clientService.testUsers();

//    System.out.println("\nSecond call to User beans:");
//    clientService.testUsers();
  }
}
