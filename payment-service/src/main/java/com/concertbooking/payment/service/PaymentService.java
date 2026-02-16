package com.concertbooking.payment.service;

import com.concertbooking.common.enums.PaymentMethod;
import com.concertbooking.common.enums.PaymentStatus;
import com.concertbooking.common.exception.BusinessException;
import com.concertbooking.payment.domain.Payment;
import com.concertbooking.payment.domain.PaymentLog;
import com.concertbooking.payment.dto.PaymentResponse;
import com.concertbooking.payment.exception.PaymentErrorCode;
import com.concertbooking.payment.repository.PaymentLogRepository;
import com.concertbooking.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

  private final PaymentRepository paymentRepository;
  private final PaymentLogRepository paymentLogRepository;

  public Mono<PaymentResponse> initiatePayment(
      Long reservationId, Integer amount, String paymentMethodStr) {
    PaymentMethod paymentMethod;
    try {
      paymentMethod = PaymentMethod.valueOf(paymentMethodStr);
    } catch (IllegalArgumentException e) {
      return Mono.error(new BusinessException(PaymentErrorCode.INVALID_PAYMENT_METHOD));
    }

    Payment payment =
        Payment.builder()
            .reservationId(reservationId)
            .orderId(UUID.randomUUID().toString().substring(0, 32))
            .amount(BigDecimal.valueOf(amount))
            .paymentMethod(paymentMethod)
            .paymentStatus(PaymentStatus.PENDING)
            .initiatedAt(LocalDateTime.now())
            .build();

    return paymentRepository
        .save(payment)
        .flatMap(
            saved ->
                saveLog(saved.getId(), "INITIATE", "PENDING", "결제 시작")
                    .thenReturn(toResponse(saved)));
  }

  public Mono<PaymentResponse> confirmPayment(Long paymentId) {
    return paymentRepository
        .findById(paymentId)
        .switchIfEmpty(Mono.error(new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND)))
        .flatMap(
            payment -> {
              if (payment.getPaymentStatus() == PaymentStatus.COMPLETED) {
                return Mono.error(
                    new BusinessException(PaymentErrorCode.PAYMENT_ALREADY_COMPLETED));
              }
              String pgTxId = "PG_" + UUID.randomUUID().toString().substring(0, 16);
              payment.confirm(pgTxId);
              return paymentRepository
                  .save(payment)
                  .flatMap(
                      saved ->
                          saveLog(saved.getId(), "CONFIRM", "COMPLETED", "결제 확정")
                              .thenReturn(toResponse(saved)));
            });
  }

  public Mono<PaymentResponse> refundPayment(Long paymentId) {
    return paymentRepository
        .findById(paymentId)
        .switchIfEmpty(Mono.error(new BusinessException(PaymentErrorCode.PAYMENT_NOT_FOUND)))
        .flatMap(
            payment -> {
              if (payment.getPaymentStatus() != PaymentStatus.COMPLETED) {
                return Mono.error(new BusinessException(PaymentErrorCode.PAYMENT_CANNOT_REFUND));
              }
              payment.refund();
              return paymentRepository
                  .save(payment)
                  .flatMap(
                      saved ->
                          saveLog(saved.getId(), "REFUND", "REFUNDED", "환불 처리")
                              .thenReturn(toResponse(saved)));
            });
  }

  private Mono<PaymentLog> saveLog(Long paymentId, String action, String status, String message) {
    PaymentLog paymentLog =
        PaymentLog.builder()
            .paymentId(paymentId)
            .action(action)
            .status(status)
            .message(message)
            .build();
    return paymentLogRepository.save(paymentLog);
  }

  private PaymentResponse toResponse(Payment payment) {
    return PaymentResponse.builder()
        .paymentId(payment.getId())
        .orderId(payment.getOrderId())
        .amount(payment.getAmount())
        .paymentStatus(payment.getPaymentStatus().name())
        .paymentMethod(payment.getPaymentMethod().name())
        .build();
  }
}
