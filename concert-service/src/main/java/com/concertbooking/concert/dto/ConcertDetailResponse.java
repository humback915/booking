package com.concertbooking.concert.dto;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class ConcertDetailResponse {

  private final Long id;
  private final String title;
  private final String artist;
  private final String description;
  private final String posterUrl;
  private final String genre;
  private final String concertStatus;
  private final LocalDateTime startDate;
  private final LocalDateTime endDate;
  private final LocalDateTime bookingStartAt;
  private final LocalDateTime bookingEndAt;
  private final long viewCount;
  private final Integer minPrice;
  private final Integer maxPrice;

  // venue info
  private final String venueName;
  private final String hallName;
  private final Integer totalSeats;

  private final List<SectionInfo> sections;

  @Getter
  @Builder
  @AllArgsConstructor
  public static class SectionInfo {
    private final String sectionLabel;
    private final Integer rowStart;
    private final Integer rowEnd;
    private final Integer price;
    private final String color;
  }
}
