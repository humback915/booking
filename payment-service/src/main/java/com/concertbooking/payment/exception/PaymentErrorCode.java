package com.concertbooking.payment.exception;

import com.concertbooking.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum PaymentErrorCode implements ErrorCode {
  PAYMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "PAY001", "결제 정보를 찾을 수 없습니다"),
  PAYMENT_ALREADY_COMPLETED(HttpStatus.CONFLICT, "PAY002", "이미 완료된 결제입니다"),
  PAYMENT_CANNOT_REFUND(HttpStatus.BAD_REQUEST, "PAY003", "환불할 수 없는 상태입니다"),
  INVALID_PAYMENT_METHOD(HttpStatus.BAD_REQUEST, "PAY004", "잘못된 결제 수단입니다"),
  ;

  private final HttpStatus status;
  private final String code;
  private final String message;
}
