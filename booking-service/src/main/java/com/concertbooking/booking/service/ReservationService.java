package com.concertbooking.booking.service;

import com.concertbooking.booking.domain.Reservation;
import com.concertbooking.booking.dto.SeatHoldResponse;
import com.concertbooking.booking.dto.SeatStatusMessage;
import com.concertbooking.booking.exception.BookingErrorCode;
import com.concertbooking.booking.repository.ReservationRepository;
import com.concertbooking.common.enums.ReservationStatus;
import com.concertbooking.common.exception.BusinessException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

  private final ReservationRepository reservationRepository;
  private final SeatLockService seatLockService;
  private final SeatSseService seatSseService;

  private static final int RESERVATION_TTL_MINUTES = 5;

  public Mono<SeatHoldResponse> holdSeat(Long userId, Long concertId, Long seatId, Integer price) {
    return seatLockService
        .holdSeat(concertId, seatId, userId)
        .flatMap(
            acquired -> {
              if (!acquired) {
                return Mono.error(new BusinessException(BookingErrorCode.SEAT_ALREADY_LOCKED));
              }

              LocalDateTime now = LocalDateTime.now();
              Reservation reservation =
                  Reservation.builder()
                      .userId(userId)
                      .concertId(concertId)
                      .seatId(seatId)
                      .price(price != null ? price : 0)
                      .reservationStatus(ReservationStatus.PENDING)
                      .reservedAt(now)
                      .expiresAt(now.plusMinutes(RESERVATION_TTL_MINUTES))
                      .build();

              return reservationRepository
                  .save(reservation)
                  .doOnNext(
                      saved ->
                          seatSseService.broadcast(
                              concertId,
                              SeatStatusMessage.builder()
                                  .seatId(seatId)
                                  .status("LOCKED")
                                  .userId(userId)
                                  .action("HOLD")
                                  .build()))
                  .map(
                      saved ->
                          SeatHoldResponse.builder()
                              .reservationId(saved.getId())
                              .seatId(seatId)
                              .status("LOCKED")
                              .expiresAt(saved.getExpiresAt())
                              .build());
            });
  }

  public Mono<Void> releaseSeat(Long userId, Long concertId, Long seatId) {
    return seatLockService
        .releaseSeat(concertId, seatId, userId)
        .doOnNext(
            released -> {
              if (released) {
                seatSseService.broadcast(
                    concertId,
                    SeatStatusMessage.builder()
                        .seatId(seatId)
                        .status("AVAILABLE")
                        .userId(userId)
                        .action("RELEASE")
                        .build());
              }
            })
        .then();
  }

  public Mono<Reservation> confirmReservation(Long reservationId) {
    return reservationRepository
        .findById(reservationId)
        .switchIfEmpty(Mono.error(new BusinessException(BookingErrorCode.RESERVATION_NOT_FOUND)))
        .flatMap(
            reservation -> {
              if (reservation.getReservationStatus() != ReservationStatus.PENDING) {
                return Mono.error(new BusinessException(BookingErrorCode.RESERVATION_NOT_PENDING));
              }
              if (reservation.isExpired()) {
                reservation.expire();
                return reservationRepository
                    .save(reservation)
                    .then(Mono.error(new BusinessException(BookingErrorCode.RESERVATION_EXPIRED)));
              }
              reservation.confirm();
              return reservationRepository
                  .save(reservation)
                  .doOnNext(
                      confirmed ->
                          seatSseService.broadcast(
                              confirmed.getConcertId(),
                              SeatStatusMessage.builder()
                                  .seatId(confirmed.getSeatId())
                                  .status("SOLD")
                                  .userId(confirmed.getUserId())
                                  .action("SOLD")
                                  .build()));
            });
  }

  public Mono<Void> cancelReservation(Long reservationId) {
    return reservationRepository
        .findById(reservationId)
        .switchIfEmpty(Mono.error(new BusinessException(BookingErrorCode.RESERVATION_NOT_FOUND)))
        .flatMap(
            reservation -> {
              reservation.cancel();
              return reservationRepository
                  .save(reservation)
                  .then(
                      seatLockService.releaseSeat(
                          reservation.getConcertId(),
                          reservation.getSeatId(),
                          reservation.getUserId()))
                  .doOnNext(
                      released ->
                          seatSseService.broadcast(
                              reservation.getConcertId(),
                              SeatStatusMessage.builder()
                                  .seatId(reservation.getSeatId())
                                  .status("AVAILABLE")
                                  .userId(reservation.getUserId())
                                  .action("RELEASE")
                                  .build()))
                  .then();
            });
  }

  public Mono<Long> expireOverdueReservations() {
    return reservationRepository
        .findExpiredReservations(LocalDateTime.now())
        .flatMap(
            reservation -> {
              reservation.expire();
              return reservationRepository
                  .save(reservation)
                  .then(
                      seatLockService.releaseSeat(
                          reservation.getConcertId(),
                          reservation.getSeatId(),
                          reservation.getUserId()))
                  .doOnNext(
                      released ->
                          seatSseService.broadcast(
                              reservation.getConcertId(),
                              SeatStatusMessage.builder()
                                  .seatId(reservation.getSeatId())
                                  .status("AVAILABLE")
                                  .userId(reservation.getUserId())
                                  .action("RELEASE")
                                  .build()))
                  .thenReturn(1L);
            })
        .count();
  }
}
