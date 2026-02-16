package com.concertbooking.concert;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
    scanBasePackages = {"com.concertbooking.concert", "com.concertbooking.common"})
public class ConcertServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(ConcertServiceApplication.class, args);
  }
}
