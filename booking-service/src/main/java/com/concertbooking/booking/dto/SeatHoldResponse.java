package com.concertbooking.booking.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class SeatHoldResponse {

  private final Long reservationId;
  private final Long seatId;
  private final String status;
  private final LocalDateTime expiresAt;
}
