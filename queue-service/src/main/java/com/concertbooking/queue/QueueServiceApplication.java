package com.concertbooking.queue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.concertbooking.queue", "com.concertbooking.common"})
public class QueueServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(QueueServiceApplication.class, args);
  }
}
