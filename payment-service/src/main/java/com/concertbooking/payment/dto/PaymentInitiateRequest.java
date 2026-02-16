package com.concertbooking.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInitiateRequest {

  @NotNull private Long reservationId;
  @NotNull private Integer amount;
  @NotNull private String paymentMethod;
}
