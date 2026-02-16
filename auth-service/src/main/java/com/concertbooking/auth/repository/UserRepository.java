package com.concertbooking.auth.repository;

import com.concertbooking.auth.domain.User;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveCrudRepository<User, Long> {

  Mono<User> findByEmail(String email);

  Mono<Boolean> existsByEmail(String email);
}
