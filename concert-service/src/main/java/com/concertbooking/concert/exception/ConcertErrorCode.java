package com.concertbooking.concert.exception;

import com.concertbooking.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ConcertErrorCode implements ErrorCode {
  CONCERT_NOT_FOUND(HttpStatus.NOT_FOUND, "CONCERT001", "콘서트를 찾을 수 없습니다"),
  SEAT_NOT_FOUND(HttpStatus.NOT_FOUND, "CONCERT002", "좌석을 찾을 수 없습니다"),
  HALL_NOT_FOUND(HttpStatus.NOT_FOUND, "CONCERT003", "공연장을 찾을 수 없습니다"),
  INVALID_SEAT_STATUS(HttpStatus.BAD_REQUEST, "CONCERT004", "잘못된 좌석 상태입니다"),
  ;

  private final HttpStatus status;
  private final String code;
  private final String message;
}
