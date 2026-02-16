package com.concertbooking.booking.controller;

import com.concertbooking.booking.dto.SeatStatusMessage;
import com.concertbooking.booking.service.SeatSseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/booking")
@RequiredArgsConstructor
public class SeatSseController {

  private final SeatSseService seatSseService;

  @GetMapping(
      value = "/concerts/{concertId}/seats/stream",
      produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<ServerSentEvent<SeatStatusMessage>> streamSeatUpdates(@PathVariable Long concertId) {
    return seatSseService
        .subscribe(concertId)
        .map(
            message ->
                ServerSentEvent.<SeatStatusMessage>builder()
                    .event("seat-update")
                    .data(message)
                    .build());
  }
}
