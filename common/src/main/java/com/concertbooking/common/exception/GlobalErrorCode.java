package com.concertbooking.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum GlobalErrorCode implements ErrorCode {
  INVALID_INPUT(HttpStatus.BAD_REQUEST, "G001", "잘못된 입력입니다"),
  INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "G002", "내부 서버 오류가 발생했습니다"),
  UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "G003", "인증이 필요합니다"),
  FORBIDDEN(HttpStatus.FORBIDDEN, "G004", "권한이 없습니다"),
  NOT_FOUND(HttpStatus.NOT_FOUND, "G005", "리소스를 찾을 수 없습니다"),
  INVALID_CURSOR(HttpStatus.BAD_REQUEST, "G006", "잘못된 커서 형식입니다"),
  ;

  private final HttpStatus status;
  private final String code;
  private final String message;
}
