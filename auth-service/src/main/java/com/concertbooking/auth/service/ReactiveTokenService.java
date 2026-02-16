package com.concertbooking.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ReactiveTokenService {

  private final ReactiveStringRedisTemplate redisTemplate;

  private static final String BLACKLIST_PREFIX = "blacklist:at:";
  private static final String WHITELIST_PREFIX = "whitelist:rt:";

  public Mono<Boolean> addToBlacklist(String token, long expirationMillis) {
    String key = BLACKLIST_PREFIX + sha256(token);
    long ttlMillis = expirationMillis - System.currentTimeMillis();
    if (ttlMillis <= 0) {
      return Mono.just(true);
    }
    return redisTemplate.opsForValue().set(key, "logout", Duration.ofMillis(ttlMillis));
  }

  public Mono<Boolean> isBlacklisted(String token) {
    String key = BLACKLIST_PREFIX + sha256(token);
    return redisTemplate.hasKey(key);
  }

  public Mono<Boolean> addToWhitelist(Long userId, String refreshToken, long expirationMillis) {
    String key = WHITELIST_PREFIX + userId;
    long ttlMillis = expirationMillis - System.currentTimeMillis();
    if (ttlMillis <= 0) {
      return Mono.just(false);
    }
    return redisTemplate.opsForValue().set(key, refreshToken, Duration.ofMillis(ttlMillis));
  }

  public Mono<Boolean> isValidRefreshToken(Long userId, String clientToken) {
    String key = WHITELIST_PREFIX + userId;
    return redisTemplate
        .opsForValue()
        .get(key)
        .map(stored -> stored.equals(clientToken))
        .defaultIfEmpty(false);
  }

  public Mono<Boolean> deleteRefreshToken(Long userId) {
    String key = WHITELIST_PREFIX + userId;
    return redisTemplate.delete(key).map(count -> count > 0);
  }

  private String sha256(String input) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("SHA-256 not available", e);
    }
  }
}
