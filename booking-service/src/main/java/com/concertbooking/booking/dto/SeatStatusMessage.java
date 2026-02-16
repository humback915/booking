package com.concertbooking.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class SeatStatusMessage {

  private final Long seatId;
  private final String status;
  private final Long userId;
  private final String action; // HOLD, RELEASE, SOLD
}
