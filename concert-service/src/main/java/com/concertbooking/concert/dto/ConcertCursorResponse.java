package com.concertbooking.concert.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class ConcertCursorResponse {

  private final List<ConcertSummary> concerts;
  private final boolean hasNext;
  private final Long nextCursorId;
  private final String nextCursorValue;
}
