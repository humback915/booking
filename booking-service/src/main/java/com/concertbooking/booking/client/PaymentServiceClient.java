package com.concertbooking.booking.client;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class PaymentServiceClient {

  private final WebClient webClient;

  public PaymentServiceClient(
      @Value("${services.payment.url:http://localhost:8085}") String baseUrl) {
    this.webClient = WebClient.builder().baseUrl(baseUrl).build();
  }

  public Mono<Map> initiatePayment(Long reservationId, Integer amount, String paymentMethod) {
    Map<String, Object> body =
        Map.of(
            "reservationId", reservationId,
            "amount", amount,
            "paymentMethod", paymentMethod);
    return webClient
        .post()
        .uri("/api/v1/payments/initiate")
        .bodyValue(body)
        .retrieve()
        .bodyToMono(Map.class);
  }

  public Mono<Void> confirmPayment(Long paymentId) {
    return webClient
        .post()
        .uri("/api/v1/payments/{paymentId}/confirm", paymentId)
        .retrieve()
        .bodyToMono(Void.class);
  }

  public Mono<Void> refundPayment(Long paymentId) {
    return webClient
        .post()
        .uri("/api/v1/payments/{paymentId}/refund", paymentId)
        .retrieve()
        .bodyToMono(Void.class);
  }
}
