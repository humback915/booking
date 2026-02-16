package com.concertbooking.auth.exception;

import com.concertbooking.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements ErrorCode {
  DUPLICATE_EMAIL(HttpStatus.CONFLICT, "AUTH001", "이미 사용 중인 이메일입니다"),
  USER_NOT_FOUND(HttpStatus.NOT_FOUND, "AUTH002", "사용자를 찾을 수 없습니다"),
  INVALID_PASSWORD(HttpStatus.UNAUTHORIZED, "AUTH003", "비밀번호가 일치하지 않습니다"),
  INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH004", "유효하지 않은 토큰입니다"),
  TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "AUTH005", "만료된 토큰입니다"),
  INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH006", "유효하지 않은 리프레시 토큰입니다"),
  ;

  private final HttpStatus status;
  private final String code;
  private final String message;
}
