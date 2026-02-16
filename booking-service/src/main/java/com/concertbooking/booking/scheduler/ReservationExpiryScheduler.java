package com.concertbooking.booking.scheduler;

import com.concertbooking.booking.service.ReservationService;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationExpiryScheduler {

  private final ReservationService reservationService;
  private Disposable disposable;

  @jakarta.annotation.PostConstruct
  public void start() {
    disposable =
        Flux.interval(Duration.ofSeconds(30))
            .flatMap(
                tick ->
                    reservationService
                        .expireOverdueReservations()
                        .doOnNext(
                            count -> {
                              if (count > 0) {
                                log.info("Expired {} overdue reservations", count);
                              }
                            }))
            .subscribe();
    log.info("Reservation expiry scheduler started");
  }

  @jakarta.annotation.PreDestroy
  public void stop() {
    if (disposable != null && !disposable.isDisposed()) {
      disposable.dispose();
    }
  }
}
