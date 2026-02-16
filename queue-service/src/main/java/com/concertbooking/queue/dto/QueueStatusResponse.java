package com.concertbooking.queue.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class QueueStatusResponse {

  private final String status; // WAITING, ACTIVE, NOT_IN_QUEUE
  private final Long rank;
  private final Long totalWaiting;
  private final Long estimatedWaitSeconds;
}
