package com.concertbooking.payment.controller;

import com.concertbooking.common.dto.ApiResponse;
import com.concertbooking.payment.dto.PaymentInitiateRequest;
import com.concertbooking.payment.dto.PaymentResponse;
import com.concertbooking.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

  private final PaymentService paymentService;

  @PostMapping("/initiate")
  public Mono<ApiResponse<PaymentResponse>> initiatePayment(
      @Valid @RequestBody PaymentInitiateRequest request) {
    return paymentService
        .initiatePayment(
            request.getReservationId(), request.getAmount(), request.getPaymentMethod())
        .map(ApiResponse::ok);
  }

  @PostMapping("/{paymentId}/confirm")
  public Mono<ApiResponse<PaymentResponse>> confirmPayment(@PathVariable Long paymentId) {
    return paymentService.confirmPayment(paymentId).map(ApiResponse::ok);
  }

  @PostMapping("/{paymentId}/refund")
  public Mono<ApiResponse<PaymentResponse>> refundPayment(@PathVariable Long paymentId) {
    return paymentService.refundPayment(paymentId).map(ApiResponse::ok);
  }
}
