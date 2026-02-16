package com.concertbooking.concert.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class ConcertSummary {

  private final Long id;
  private final String title;
  private final String artist;
  private final String posterUrl;
  private final String genre;
  private final String concertStatus;
  private final LocalDateTime startDate;
  private final LocalDateTime bookingStartAt;
  private final long viewCount;
  private final Integer minPrice;
  private final Integer maxPrice;
}
