package com.concertbooking.concert.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConcertCursorRequest {

  private String keyword;
  private String genre;
  private String status;
  private Long cursorId;
  private String cursorValue;
  private String sortType; // VIEW_COUNT, PRICE, BOOKING_START, CONCERT_DATE
  private Boolean ascending;

  @Builder.Default private int size = 20;
}
