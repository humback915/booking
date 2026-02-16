package com.concertbooking.queue.controller;

import com.concertbooking.common.dto.ApiResponse;
import com.concertbooking.queue.dto.QueueEnterRequest;
import com.concertbooking.queue.dto.QueueStatusResponse;
import com.concertbooking.queue.service.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/queue")
@RequiredArgsConstructor
public class QueueController {

  private final QueueService queueService;

  @PostMapping("/{concertId}/enter")
  public Mono<ApiResponse<QueueStatusResponse>> enter(
      @PathVariable Long concertId,
      @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
      @RequestBody(required = false) QueueEnterRequest request) {
    Long userId =
        headerUserId != null ? headerUserId : (request != null ? request.getUserId() : null);
    return queueService.enter(concertId, userId).map(ApiResponse::ok);
  }

  @GetMapping("/{concertId}/status")
  public Mono<ApiResponse<QueueStatusResponse>> getStatus(
      @PathVariable Long concertId,
      @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
      @RequestParam(required = false) Long userId) {
    Long resolvedUserId = headerUserId != null ? headerUserId : userId;
    return queueService.getStatus(concertId, resolvedUserId).map(ApiResponse::ok);
  }
}
