package com.concertbooking.concert.repository;

import com.concertbooking.concert.domain.Building;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface BuildingRepository extends ReactiveCrudRepository<Building, Long> {}
