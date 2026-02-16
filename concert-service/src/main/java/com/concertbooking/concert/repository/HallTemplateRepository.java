package com.concertbooking.concert.repository;

import com.concertbooking.concert.domain.HallTemplate;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface HallTemplateRepository extends ReactiveCrudRepository<HallTemplate, Long> {}
