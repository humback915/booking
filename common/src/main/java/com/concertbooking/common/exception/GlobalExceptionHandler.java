package com.concertbooking.common.exception;

import com.concertbooking.common.dto.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(BusinessException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleBusinessException(BusinessException e) {
    ErrorCode errorCode = e.getErrorCode();
    ErrorResponse response = new ErrorResponse(errorCode.getCode(), e.getMessage());
    return Mono.just(ResponseEntity.status(errorCode.getStatus()).body(response));
  }

  @ExceptionHandler(WebExchangeBindException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleValidationException(WebExchangeBindException e) {
    String message =
        e.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .orElse("유효성 검사 실패");
    ErrorResponse response = new ErrorResponse(GlobalErrorCode.INVALID_INPUT.getCode(), message);
    return Mono.just(ResponseEntity.badRequest().body(response));
  }

  @ExceptionHandler(Exception.class)
  public Mono<ResponseEntity<ErrorResponse>> handleException(Exception e) {
    ErrorResponse response =
        new ErrorResponse(
            GlobalErrorCode.INTERNAL_ERROR.getCode(), GlobalErrorCode.INTERNAL_ERROR.getMessage());
    return Mono.just(ResponseEntity.internalServerError().body(response));
  }
}
