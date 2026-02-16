package com.concertbooking.queue.scheduler;

import com.concertbooking.common.redis.QueueRedisKey;
import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class QueueScheduler {

  private final ReactiveStringRedisTemplate redisTemplate;

  private static final int MAX_ACTIVE_USERS = 100;
  private static final int PROCESS_RATE = 50;
  private static final Duration TOKEN_TTL = Duration.ofMinutes(10);

  private Disposable schedulerDisposable;

  @jakarta.annotation.PostConstruct
  public void start() {
    schedulerDisposable =
        Flux.interval(Duration.ofSeconds(3)).flatMap(tick -> processQueues()).subscribe();
    log.info("Queue scheduler started");
  }

  @jakarta.annotation.PreDestroy
  public void stop() {
    if (schedulerDisposable != null && !schedulerDisposable.isDisposed()) {
      schedulerDisposable.dispose();
    }
  }

  private Mono<Void> processQueues() {
    return redisTemplate
        .opsForSet()
        .members(QueueRedisKey.OPEN_CONCERTS)
        .flatMap(this::processConcertQueue)
        .then();
  }

  private Mono<Void> processConcertQueue(String concertIdStr) {
    Long concertId = Long.parseLong(concertIdStr);
    String activeKey = QueueRedisKey.active(concertId);
    String queueKey = QueueRedisKey.queue(concertId);

    return redisTemplate
        .opsForSet()
        .size(activeKey)
        .flatMap(
            activeCount -> {
              long availableSlots = Math.min(PROCESS_RATE, MAX_ACTIVE_USERS - activeCount);
              if (availableSlots <= 0) {
                return Mono.empty();
              }

              return redisTemplate
                  .opsForZSet()
                  .rangeWithScores(queueKey, Range.closed(0L, availableSlots - 1))
                  .flatMap(
                      entry -> {
                        String userId = entry.getValue();
                        return redisTemplate
                            .opsForZSet()
                            .remove(queueKey, userId)
                            .then(redisTemplate.opsForSet().add(activeKey, userId))
                            .then(createToken(concertId, Long.parseLong(userId)));
                      })
                  .then();
            });
  }

  private Mono<Boolean> createToken(Long concertId, Long userId) {
    String tokenKey = QueueRedisKey.token(concertId, userId);
    String tokenId = UUID.randomUUID().toString();
    return redisTemplate.opsForValue().set(tokenKey, tokenId, TOKEN_TTL);
  }
}
