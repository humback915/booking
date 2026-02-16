package com.concertbooking.queue.service;

import com.concertbooking.common.redis.QueueRedisKey;
import com.concertbooking.queue.dto.QueueStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class QueueService {

  private final ReactiveStringRedisTemplate redisTemplate;

  private static final int PROCESS_RATE = 50;
  private static final int SCHEDULER_INTERVAL = 3;

  public Mono<QueueStatusResponse> enter(Long concertId, Long userId) {
    String activeKey = QueueRedisKey.active(concertId);
    String queueKey = QueueRedisKey.queue(concertId);
    String member = String.valueOf(userId);

    // 이미 활성 상태인지 확인
    return redisTemplate
        .opsForSet()
        .isMember(activeKey, member)
        .flatMap(
            isActive -> {
              if (isActive) {
                return Mono.just(
                    QueueStatusResponse.builder()
                        .status("ACTIVE")
                        .rank(0L)
                        .totalWaiting(0L)
                        .estimatedWaitSeconds(0L)
                        .build());
              }

              // 이미 대기열에 있는지 확인
              return redisTemplate
                  .opsForZSet()
                  .rank(queueKey, member)
                  .flatMap(rank -> buildWaitingResponse(queueKey, rank))
                  .switchIfEmpty(
                      // 새로 대기열 진입
                      redisTemplate
                          .opsForZSet()
                          .add(queueKey, member, (double) System.currentTimeMillis())
                          .then(
                              redisTemplate
                                  .opsForZSet()
                                  .rank(queueKey, member)
                                  .flatMap(rank -> buildWaitingResponse(queueKey, rank))));
            });
  }

  public Mono<QueueStatusResponse> getStatus(Long concertId, Long userId) {
    String activeKey = QueueRedisKey.active(concertId);
    String queueKey = QueueRedisKey.queue(concertId);
    String member = String.valueOf(userId);

    return redisTemplate
        .opsForSet()
        .isMember(activeKey, member)
        .flatMap(
            isActive -> {
              if (isActive) {
                return Mono.just(
                    QueueStatusResponse.builder()
                        .status("ACTIVE")
                        .rank(0L)
                        .totalWaiting(0L)
                        .estimatedWaitSeconds(0L)
                        .build());
              }

              return redisTemplate
                  .opsForZSet()
                  .rank(queueKey, member)
                  .flatMap(rank -> buildWaitingResponse(queueKey, rank))
                  .defaultIfEmpty(
                      QueueStatusResponse.builder()
                          .status("NOT_IN_QUEUE")
                          .rank(0L)
                          .totalWaiting(0L)
                          .estimatedWaitSeconds(0L)
                          .build());
            });
  }

  private Mono<QueueStatusResponse> buildWaitingResponse(String queueKey, Long rank) {
    return redisTemplate
        .opsForZSet()
        .size(queueKey)
        .map(
            total ->
                QueueStatusResponse.builder()
                    .status("WAITING")
                    .rank(rank + 1)
                    .totalWaiting(total)
                    .estimatedWaitSeconds(calculateEstimatedTime(rank + 1))
                    .build());
  }

  private long calculateEstimatedTime(long rank) {
    return ((rank - 1) / PROCESS_RATE + 1) * SCHEDULER_INTERVAL;
  }
}
