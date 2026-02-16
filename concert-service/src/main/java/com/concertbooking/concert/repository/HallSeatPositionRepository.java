package com.concertbooking.concert.repository;

import com.concertbooking.concert.domain.HallSeatPosition;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface HallSeatPositionRepository extends ReactiveCrudRepository<HallSeatPosition, Long> {

  Flux<HallSeatPosition> findByHallTemplateId(Long hallTemplateId);
}
