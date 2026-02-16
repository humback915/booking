package com.concertbooking.concert.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SeatStatusUpdateRequest {

  @NotNull(message = "좌석 상태는 필수입니다")
  private String seatStatus;
}
