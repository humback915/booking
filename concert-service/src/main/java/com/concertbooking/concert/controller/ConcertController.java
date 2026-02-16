package com.concertbooking.concert.controller;

import com.concertbooking.common.dto.ApiResponse;
import com.concertbooking.concert.dto.*;
import com.concertbooking.concert.service.ConcertService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/concerts")
@RequiredArgsConstructor
public class ConcertController {

  private final ConcertService concertService;

  @GetMapping
  public Mono<ApiResponse<ConcertCursorResponse>> getConcerts(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) String genre,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) Long cursorId,
      @RequestParam(required = false) String cursorValue,
      @RequestParam(required = false, defaultValue = "CONCERT_DATE") String sortType,
      @RequestParam(required = false, defaultValue = "false") Boolean ascending,
      @RequestParam(required = false, defaultValue = "20") int size) {

    ConcertCursorRequest request =
        ConcertCursorRequest.builder()
            .keyword(keyword)
            .genre(genre)
            .status(status)
            .cursorId(cursorId)
            .cursorValue(cursorValue)
            .sortType(sortType)
            .ascending(ascending)
            .size(size)
            .build();

    return concertService.getConcerts(request).map(ApiResponse::ok);
  }

  @GetMapping("/{concertId}")
  public Mono<ApiResponse<ConcertDetailResponse>> getConcertDetail(@PathVariable Long concertId) {
    return concertService.getConcertDetail(concertId).map(ApiResponse::ok);
  }

  @GetMapping("/{concertId}/seats")
  public Mono<ApiResponse<List<SeatResponse>>> getSeats(@PathVariable Long concertId) {
    return concertService.getSeats(concertId).map(ApiResponse::ok);
  }

  @PutMapping("/seats/{seatId}/status")
  public Mono<ApiResponse<Void>> updateSeatStatus(
      @PathVariable Long seatId, @Valid @RequestBody SeatStatusUpdateRequest request) {
    return concertService
        .updateSeatStatus(seatId, request.getSeatStatus())
        .thenReturn(ApiResponse.ok());
  }
}
