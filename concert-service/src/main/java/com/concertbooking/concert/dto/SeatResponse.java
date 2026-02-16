package com.concertbooking.concert.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class SeatResponse {

  private final Long id;
  private final Long concertId;
  private final Integer rowNum;
  private final Integer seatNum;
  private final Double xCoord;
  private final Double yCoord;
  private final String sectionLabel;
  private final String seatStatus;
}
