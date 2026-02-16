package com.concertbooking.booking.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookingConfirmRequest {

  @NotNull private Long reservationId;
  @NotNull private String paymentMethod;
}
