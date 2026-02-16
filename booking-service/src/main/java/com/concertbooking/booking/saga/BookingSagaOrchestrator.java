package com.concertbooking.booking.saga;

import com.concertbooking.booking.client.ConcertServiceClient;
import com.concertbooking.booking.client.PaymentServiceClient;
import com.concertbooking.booking.exception.BookingErrorCode;
import com.concertbooking.booking.service.ReservationService;
import com.concertbooking.common.exception.BusinessException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingSagaOrchestrator {

  private final ReservationService reservationService;
  private final ConcertServiceClient concertServiceClient;
  private final PaymentServiceClient paymentServiceClient;

  /** Saga 흐름: 1. 결제 시작 (PENDING) 2. 예약 확정 (CONFIRMED) 3. 좌석 상태 변경 (SOLD) 실패 시 보상 트랜잭션 수행 */
  public Mono<Void> executeBookingSaga(
      Long reservationId, Long seatId, Integer amount, String paymentMethod) {

    return paymentServiceClient
        .initiatePayment(reservationId, amount, paymentMethod)
        .flatMap(
            paymentResponse -> {
              Object paymentIdObj = ((Map<?, ?>) paymentResponse.get("data")).get("paymentId");
              Long paymentId = Long.valueOf(paymentIdObj.toString());

              // Step 2: 예약 확정
              return reservationService
                  .confirmReservation(reservationId)
                  .flatMap(
                      confirmed ->
                          // Step 3: 결제 확정
                          paymentServiceClient
                              .confirmPayment(paymentId)
                              .then(
                                  // Step 4: 좌석 상태 SOLD로 변경
                                  concertServiceClient.updateSeatStatus(seatId, "SOLD")))
                  .onErrorResume(
                      error -> {
                        log.error(
                            "Saga failed at confirmation step, "
                                + "compensating. reservationId={}, error={}",
                            reservationId,
                            error.getMessage());
                        // 보상: 결제 환불 + 예약 취소
                        return paymentServiceClient
                            .refundPayment(paymentId)
                            .then(reservationService.cancelReservation(reservationId))
                            .then(
                                Mono.error(new BusinessException(BookingErrorCode.PAYMENT_FAILED)));
                      });
            })
        .onErrorResume(
            error -> {
              if (error instanceof BusinessException) {
                return Mono.error(error);
              }
              log.error(
                  "Saga failed at payment initiation. reservationId={}, error={}",
                  reservationId,
                  error.getMessage());
              return reservationService
                  .cancelReservation(reservationId)
                  .then(Mono.error(new BusinessException(BookingErrorCode.PAYMENT_FAILED)));
            });
  }
}
