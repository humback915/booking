package com.concertbooking.booking.controller;

import com.concertbooking.booking.dto.BookingConfirmRequest;
import com.concertbooking.booking.dto.SeatHoldRequest;
import com.concertbooking.booking.dto.SeatHoldResponse;
import com.concertbooking.booking.saga.BookingSagaOrchestrator;
import com.concertbooking.booking.service.ReservationService;
import com.concertbooking.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/booking")
@RequiredArgsConstructor
public class BookingController {

  private final ReservationService reservationService;
  private final BookingSagaOrchestrator sagaOrchestrator;

  @PostMapping("/concerts/{concertId}/seats/{seatId}/hold")
  public Mono<ApiResponse<SeatHoldResponse>> holdSeat(
      @PathVariable Long concertId,
      @PathVariable Long seatId,
      @RequestHeader("X-User-Id") Long userId,
      @RequestBody(required = false) SeatHoldRequest request) {
    Integer price = request != null ? request.getPrice() : 0;
    return reservationService.holdSeat(userId, concertId, seatId, price).map(ApiResponse::ok);
  }

  @PostMapping("/concerts/{concertId}/seats/{seatId}/release")
  public Mono<ApiResponse<Void>> releaseSeat(
      @PathVariable Long concertId,
      @PathVariable Long seatId,
      @RequestHeader("X-User-Id") Long userId) {
    return reservationService.releaseSeat(userId, concertId, seatId).thenReturn(ApiResponse.ok());
  }

  @PostMapping("/confirm")
  public Mono<ApiResponse<Void>> confirmBooking(
      @RequestHeader("X-User-Id") Long userId, @Valid @RequestBody BookingConfirmRequest request) {
    return reservationService
        .confirmReservation(request.getReservationId())
        .flatMap(
            reservation ->
                sagaOrchestrator.executeBookingSaga(
                    reservation.getId(),
                    reservation.getSeatId(),
                    reservation.getPrice(),
                    request.getPaymentMethod()))
        .thenReturn(ApiResponse.ok("예약이 확정되었습니다"));
  }

  @PostMapping("/reservations/{reservationId}/cancel")
  public Mono<ApiResponse<Void>> cancelReservation(
      @PathVariable Long reservationId, @RequestHeader("X-User-Id") Long userId) {
    return reservationService
        .cancelReservation(reservationId)
        .thenReturn(ApiResponse.ok("예약이 취소되었습니다"));
  }
}
