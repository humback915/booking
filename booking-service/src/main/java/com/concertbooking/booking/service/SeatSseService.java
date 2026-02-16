package com.concertbooking.booking.service;

import com.concertbooking.booking.dto.SeatStatusMessage;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Service
public class SeatSseService {

  private final ConcurrentHashMap<Long, Sinks.Many<SeatStatusMessage>> sinkMap =
      new ConcurrentHashMap<>();

  public void broadcast(Long concertId, SeatStatusMessage message) {
    Sinks.Many<SeatStatusMessage> sink = sinkMap.get(concertId);
    if (sink != null) {
      sink.tryEmitNext(message);
    }
  }

  public Flux<SeatStatusMessage> subscribe(Long concertId) {
    Sinks.Many<SeatStatusMessage> sink =
        sinkMap.computeIfAbsent(
            concertId, id -> Sinks.many().multicast().onBackpressureBuffer(256));
    return sink.asFlux();
  }
}
