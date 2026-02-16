package com.concertbooking.booking.exception;

import com.concertbooking.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum BookingErrorCode implements ErrorCode {
  SEAT_ALREADY_LOCKED(HttpStatus.CONFLICT, "BOOKING001", "이미 선점된 좌석입니다"),
  SEAT_LOCK_FAILED(HttpStatus.CONFLICT, "BOOKING002", "좌석 선점에 실패했습니다"),
  RESERVATION_NOT_FOUND(HttpStatus.NOT_FOUND, "BOOKING003", "예약을 찾을 수 없습니다"),
  RESERVATION_EXPIRED(HttpStatus.BAD_REQUEST, "BOOKING004", "예약이 만료되었습니다"),
  RESERVATION_NOT_PENDING(HttpStatus.BAD_REQUEST, "BOOKING005", "대기 상태의 예약만 처리할 수 있습니다"),
  SEAT_NOT_AVAILABLE(HttpStatus.CONFLICT, "BOOKING006", "예매 가능한 좌석이 아닙니다"),
  PAYMENT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "BOOKING007", "결제 처리에 실패했습니다"),
  CONCERT_SERVICE_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "BOOKING008", "콘서트 서비스 연결 오류"),
  ;

  private final HttpStatus status;
  private final String code;
  private final String message;
}
