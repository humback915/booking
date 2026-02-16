package com.concertbooking.concert.repository;

import com.concertbooking.concert.domain.Concert;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ConcertRepository extends ReactiveCrudRepository<Concert, Long> {

  Flux<Concert> findByConcertStatus(String concertStatus);
}
