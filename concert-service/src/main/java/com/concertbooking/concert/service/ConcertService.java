package com.concertbooking.concert.service;

import com.concertbooking.common.enums.SeatStatus;
import com.concertbooking.common.exception.BusinessException;
import com.concertbooking.concert.domain.Concert;
import com.concertbooking.concert.dto.ConcertCursorRequest;
import com.concertbooking.concert.dto.ConcertCursorResponse;
import com.concertbooking.concert.dto.ConcertDetailResponse;
import com.concertbooking.concert.dto.SeatResponse;
import com.concertbooking.concert.exception.ConcertErrorCode;
import com.concertbooking.concert.repository.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ConcertService {

  private final ConcertRepository concertRepository;
  private final ConcertCustomRepository concertCustomRepository;
  private final ConcertSectionRepository sectionRepository;
  private final ConcertSeatRepository seatRepository;
  private final HallTemplateRepository hallTemplateRepository;
  private final HallSeatPositionRepository seatPositionRepository;
  private final BuildingRepository buildingRepository;

  public Mono<ConcertCursorResponse> getConcerts(ConcertCursorRequest request) {
    return concertCustomRepository.findWithCursor(request);
  }

  public Mono<ConcertDetailResponse> getConcertDetail(Long concertId) {
    return concertRepository
        .findById(concertId)
        .switchIfEmpty(Mono.error(new BusinessException(ConcertErrorCode.CONCERT_NOT_FOUND)))
        .flatMap(this::buildDetailResponse);
  }

  public Mono<List<SeatResponse>> getSeats(Long concertId) {
    return seatRepository
        .findByConcertId(concertId)
        .flatMap(
            seat ->
                seatPositionRepository
                    .findById(seat.getHallSeatPositionId())
                    .map(
                        pos ->
                            SeatResponse.builder()
                                .id(seat.getId())
                                .concertId(seat.getConcertId())
                                .rowNum(pos.getRowNum())
                                .seatNum(pos.getSeatNum())
                                .xCoord(pos.getXCoord())
                                .yCoord(pos.getYCoord())
                                .sectionLabel(seat.getSectionLabel().name())
                                .seatStatus(seat.getSeatStatus().name())
                                .build()))
        .collectList();
  }

  public Mono<Void> updateSeatStatus(Long seatId, String statusStr) {
    SeatStatus status;
    try {
      status = SeatStatus.valueOf(statusStr);
    } catch (IllegalArgumentException e) {
      return Mono.error(new BusinessException(ConcertErrorCode.INVALID_SEAT_STATUS));
    }

    return seatRepository
        .findById(seatId)
        .switchIfEmpty(Mono.error(new BusinessException(ConcertErrorCode.SEAT_NOT_FOUND)))
        .flatMap(
            seat -> {
              seat.updateStatus(status);
              return seatRepository.save(seat).then();
            });
  }

  private Mono<ConcertDetailResponse> buildDetailResponse(Concert concert) {
    Mono<String> venueMono =
        hallTemplateRepository
            .findById(concert.getHallTemplateId())
            .flatMap(
                hall ->
                    buildingRepository
                        .findById(hall.getBuildingId())
                        .map(
                            building ->
                                building.getName()
                                    + " "
                                    + hall.getHallName()
                                    + "|"
                                    + hall.getHallName()
                                    + "|"
                                    + hall.getTotalSeats()));

    Mono<List<ConcertDetailResponse.SectionInfo>> sectionsMono =
        sectionRepository
            .findByConcertId(concert.getId())
            .map(
                s ->
                    ConcertDetailResponse.SectionInfo.builder()
                        .sectionLabel(s.getSectionLabel().name())
                        .rowStart(s.getRowStart())
                        .rowEnd(s.getRowEnd())
                        .price(s.getPrice())
                        .color(s.getColor())
                        .build())
            .collectList();

    return Mono.zip(venueMono, sectionsMono)
        .map(
            tuple -> {
              String[] venueParts = tuple.getT1().split("\\|");
              return ConcertDetailResponse.builder()
                  .id(concert.getId())
                  .title(concert.getTitle())
                  .artist(concert.getArtist())
                  .description(concert.getDescription())
                  .posterUrl(concert.getPosterUrl())
                  .genre(concert.getGenre().name())
                  .concertStatus(concert.getConcertStatus().name())
                  .startDate(concert.getStartDate())
                  .endDate(concert.getEndDate())
                  .bookingStartAt(concert.getBookingStartAt())
                  .bookingEndAt(concert.getBookingEndAt())
                  .viewCount(concert.getViewCount())
                  .minPrice(concert.getMinPrice())
                  .maxPrice(concert.getMaxPrice())
                  .venueName(venueParts[0])
                  .hallName(venueParts[1])
                  .totalSeats(Integer.parseInt(venueParts[2]))
                  .sections(tuple.getT2())
                  .build();
            });
  }
}
