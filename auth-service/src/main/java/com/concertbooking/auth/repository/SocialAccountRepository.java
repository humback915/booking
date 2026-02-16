package com.concertbooking.auth.repository;

import com.concertbooking.auth.domain.SocialAccount;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface SocialAccountRepository extends ReactiveCrudRepository<SocialAccount, Long> {

  Mono<SocialAccount> findByProviderAndProviderId(String provider, String providerId);
}
