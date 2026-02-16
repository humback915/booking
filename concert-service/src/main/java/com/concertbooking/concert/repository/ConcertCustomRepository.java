package com.concertbooking.concert.repository;

import com.concertbooking.concert.dto.ConcertCursorRequest;
import com.concertbooking.concert.dto.ConcertCursorResponse;
import reactor.core.publisher.Mono;

public interface ConcertCustomRepository {

  Mono<ConcertCursorResponse> findWithCursor(ConcertCursorRequest request);
}
