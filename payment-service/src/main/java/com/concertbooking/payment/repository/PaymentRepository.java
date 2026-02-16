package com.concertbooking.payment.repository;

import com.concertbooking.payment.domain.Payment;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface PaymentRepository extends ReactiveCrudRepository<Payment, Long> {

  Mono<Payment> findByOrderId(String orderId);

  Mono<Payment> findByReservationId(Long reservationId);
}
