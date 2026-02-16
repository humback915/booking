package com.concertbooking.common.redis;

public final class SeatRedisKey {

  private SeatRedisKey() {}

  public static String hold(Long concertId, Long seatId) {
    return "seat:hold:" + concertId + ":" + seatId;
  }

  public static String lock(Long concertId, Long seatId) {
    return "seat:lock:" + concertId + ":" + seatId;
  }
}
