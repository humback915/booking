package com.concertbooking.payment.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class PaymentResponse {

  private final Long paymentId;
  private final String orderId;
  private final BigDecimal amount;
  private final String paymentStatus;
  private final String paymentMethod;
}
