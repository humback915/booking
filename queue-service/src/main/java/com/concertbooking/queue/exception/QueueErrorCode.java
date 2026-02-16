package com.concertbooking.queue.exception;

import com.concertbooking.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum QueueErrorCode implements ErrorCode {
  NOT_IN_QUEUE(HttpStatus.NOT_FOUND, "QUEUE001", "대기열에 존재하지 않습니다"),
  ALREADY_ACTIVE(HttpStatus.CONFLICT, "QUEUE002", "이미 활성 상태입니다"),
  ;

  private final HttpStatus status;
  private final String code;
  private final String message;
}
