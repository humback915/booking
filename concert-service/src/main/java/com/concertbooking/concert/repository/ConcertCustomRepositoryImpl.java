package com.concertbooking.concert.repository;

import com.concertbooking.concert.dto.ConcertCursorRequest;
import com.concertbooking.concert.dto.ConcertCursorResponse;
import com.concertbooking.concert.dto.ConcertSummary;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ConcertCustomRepositoryImpl implements ConcertCustomRepository {

  private final DatabaseClient databaseClient;

  @Override
  public Mono<ConcertCursorResponse> findWithCursor(ConcertCursorRequest request) {
    StringBuilder sql = new StringBuilder("SELECT * FROM concerts WHERE 1=1");
    List<Object> params = new ArrayList<>();

    // search conditions
    if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
      sql.append(" AND (title LIKE ? OR artist LIKE ?)");
      String keyword = "%" + request.getKeyword() + "%";
      params.add(keyword);
      params.add(keyword);
    }
    if (request.getGenre() != null && !request.getGenre().isBlank()) {
      sql.append(" AND genre = ?");
      params.add(request.getGenre());
    }
    if (request.getStatus() != null && !request.getStatus().isBlank()) {
      sql.append(" AND concert_status = ?");
      params.add(request.getStatus());
    }

    // cursor condition
    String sortColumn = resolveSortColumn(request.getSortType());
    boolean asc = request.getAscending() != null && request.getAscending();

    if (request.getCursorId() != null && request.getCursorValue() != null) {
      String op = asc ? ">" : "<";
      sql.append(" AND ((")
          .append(sortColumn)
          .append(" ")
          .append(op)
          .append(" ?) OR (")
          .append(sortColumn)
          .append(" = ? AND id ")
          .append(op)
          .append(" ?))");
      params.add(request.getCursorValue());
      params.add(request.getCursorValue());
      params.add(request.getCursorId());
    }

    // order
    String dir = asc ? "ASC" : "DESC";
    sql.append(" ORDER BY ").append(sortColumn).append(" ").append(dir);
    sql.append(", id ").append(dir);
    sql.append(" LIMIT ?");
    params.add(request.getSize() + 1);

    DatabaseClient.GenericExecuteSpec spec = databaseClient.sql(sql.toString());
    for (int i = 0; i < params.size(); i++) {
      spec = spec.bind(i, params.get(i));
    }

    return spec.map(
            (row, metadata) ->
                ConcertSummary.builder()
                    .id(row.get("id", Long.class))
                    .title(row.get("title", String.class))
                    .artist(row.get("artist", String.class))
                    .posterUrl(row.get("poster_url", String.class))
                    .genre(row.get("genre", String.class))
                    .concertStatus(row.get("concert_status", String.class))
                    .startDate(row.get("start_date", LocalDateTime.class))
                    .bookingStartAt(row.get("booking_start_at", LocalDateTime.class))
                    .viewCount(row.get("view_count", Long.class))
                    .minPrice(row.get("min_price", Integer.class))
                    .maxPrice(row.get("max_price", Integer.class))
                    .build())
        .all()
        .collectList()
        .map(
            list -> {
              boolean hasNext = list.size() > request.getSize();
              List<ConcertSummary> content = hasNext ? list.subList(0, request.getSize()) : list;

              Long nextCursorId = null;
              String nextCursorValue = null;
              if (hasNext && !content.isEmpty()) {
                ConcertSummary last = content.get(content.size() - 1);
                nextCursorId = last.getId();
                nextCursorValue = resolveCursorValue(last, request.getSortType());
              }

              return ConcertCursorResponse.builder()
                  .concerts(content)
                  .hasNext(hasNext)
                  .nextCursorId(nextCursorId)
                  .nextCursorValue(nextCursorValue)
                  .build();
            });
  }

  private String resolveSortColumn(String sortType) {
    if (sortType == null) return "id";
    return switch (sortType) {
      case "VIEW_COUNT" -> "view_count";
      case "PRICE" -> "min_price";
      case "BOOKING_START" -> "booking_start_at";
      case "CONCERT_DATE" -> "start_date";
      default -> "id";
    };
  }

  private String resolveCursorValue(ConcertSummary concert, String sortType) {
    if (sortType == null) return String.valueOf(concert.getId());
    return switch (sortType) {
      case "VIEW_COUNT" -> String.valueOf(concert.getViewCount());
      case "PRICE" -> String.valueOf(concert.getMinPrice());
      case "BOOKING_START" -> concert.getBookingStartAt().toString();
      case "CONCERT_DATE" -> concert.getStartDate().toString();
      default -> String.valueOf(concert.getId());
    };
  }
}
