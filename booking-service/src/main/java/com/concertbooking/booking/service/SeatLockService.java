package com.concertbooking.booking.service;

import com.concertbooking.common.redis.SeatRedisKey;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLockReactive;
import org.redisson.api.RedissonReactiveClient;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeatLockService {

  private final RedissonReactiveClient redissonClient;
  private final ReactiveStringRedisTemplate redisTemplate;

  private static final long LOCK_WAIT_SECONDS = 3;
  private static final long LOCK_LEASE_SECONDS = 5;
  private static final Duration HOLD_TTL = Duration.ofMinutes(5);

  /**
   * Redisson 분산 락으로 좌석 선점을 시도합니다. 1. Redisson Lock 획득 (3초 대기, 5초 리스) 2. Redis hold key 설정 (5분 TTL)
   * 3. Lock 해제
   */
  public Mono<Boolean> holdSeat(Long concertId, Long seatId, Long userId) {
    String lockKey = SeatRedisKey.lock(concertId, seatId);
    String holdKey = SeatRedisKey.hold(concertId, seatId);
    RLockReactive lock = redissonClient.getLock(lockKey);

    return lock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_SECONDS, TimeUnit.SECONDS)
        .flatMap(
            acquired -> {
              if (!acquired) {
                return Mono.just(false);
              }

              return redisTemplate
                  .opsForValue()
                  .setIfAbsent(holdKey, String.valueOf(userId), HOLD_TTL)
                  .flatMap(
                      success -> {
                        if (success == null || !success) {
                          // 이미 다른 사용자가 hold 중인지 확인
                          return redisTemplate
                              .opsForValue()
                              .get(holdKey)
                              .map(holder -> holder.equals(String.valueOf(userId)))
                              .defaultIfEmpty(false);
                        }
                        return Mono.just(true);
                      })
                  .doFinally(signal -> lock.unlock().subscribe());
            });
  }

  public Mono<Boolean> releaseSeat(Long concertId, Long seatId, Long userId) {
    String holdKey = SeatRedisKey.hold(concertId, seatId);

    return redisTemplate
        .opsForValue()
        .get(holdKey)
        .flatMap(
            holder -> {
              if (holder.equals(String.valueOf(userId))) {
                return redisTemplate.delete(holdKey).map(count -> count > 0);
              }
              return Mono.just(false);
            })
        .defaultIfEmpty(false);
  }

  public Mono<Long> getHolder(Long concertId, Long seatId) {
    String holdKey = SeatRedisKey.hold(concertId, seatId);
    return redisTemplate.opsForValue().get(holdKey).map(Long::parseLong);
  }
}
