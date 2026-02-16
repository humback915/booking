package com.concertbooking.concert.repository;

import com.concertbooking.concert.domain.ConcertSeat;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ConcertSeatRepository extends ReactiveCrudRepository<ConcertSeat, Long> {

  Flux<ConcertSeat> findByConcertId(Long concertId);

  Mono<ConcertSeat> findByConcertIdAndId(Long concertId, Long seatId);
}
