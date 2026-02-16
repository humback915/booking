package com.concertbooking.booking.client;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class ConcertServiceClient {

  private final WebClient webClient;

  public ConcertServiceClient(
      @Value("${services.concert.url:http://localhost:8082}") String baseUrl) {
    this.webClient = WebClient.builder().baseUrl(baseUrl).build();
  }

  public Mono<Void> updateSeatStatus(Long seatId, String status) {
    return webClient
        .put()
        .uri("/api/v1/concerts/seats/{seatId}/status", seatId)
        .bodyValue(Map.of("seatStatus", status))
        .retrieve()
        .bodyToMono(Void.class);
  }
}
