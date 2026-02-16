package com.concertbooking.common.redis;

public final class QueueRedisKey {

  private QueueRedisKey() {}

  public static String queue(Long concertId) {
    return "queue:" + concertId;
  }

  public static String active(Long concertId) {
    return "active:" + concertId;
  }

  public static String token(Long concertId, Long userId) {
    return "token:" + concertId + ":" + userId;
  }

  public static final String OPEN_CONCERTS = "openConcerts";
}
