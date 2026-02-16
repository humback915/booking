package com.concertbooking.booking.repository;

import com.concertbooking.booking.domain.Reservation;
import java.time.LocalDateTime;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReservationRepository extends ReactiveCrudRepository<Reservation, Long> {

  Mono<Reservation> findByUserIdAndSeatIdAndReservationStatus(
      Long userId, Long seatId, String reservationStatus);

  Flux<Reservation> findByUserIdAndConcertId(Long userId, Long concertId);

  @Query("SELECT * FROM reservations WHERE reservation_status = 'PENDING' AND expires_at < :now")
  Flux<Reservation> findExpiredReservations(LocalDateTime now);
}
