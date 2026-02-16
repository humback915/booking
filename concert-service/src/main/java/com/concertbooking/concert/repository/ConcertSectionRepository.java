package com.concertbooking.concert.repository;

import com.concertbooking.concert.domain.ConcertSection;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ConcertSectionRepository extends ReactiveCrudRepository<ConcertSection, Long> {

  Flux<ConcertSection> findByConcertId(Long concertId);
}
