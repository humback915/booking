package com.concertbooking.concert.domain;

import com.concertbooking.common.enums.ConcertStatus;
import com.concertbooking.common.enums.Genre;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("concerts")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Concert {

  @Id private Long id;

  @Column("hall_template_id")
  private Long hallTemplateId;

  @Column("title")
  private String title;

  @Column("artist")
  private String artist;

  @Column("description")
  private String description;

  @Column("poster_url")
  private String posterUrl;

  @Column("start_date")
  private LocalDateTime startDate;

  @Column("end_date")
  private LocalDateTime endDate;

  @Column("booking_start_at")
  private LocalDateTime bookingStartAt;

  @Column("booking_end_at")
  private LocalDateTime bookingEndAt;

  @Column("concert_status")
  private ConcertStatus concertStatus;

  @Column("genre")
  private Genre genre;

  @Column("view_count")
  private long viewCount;

  @Column("min_price")
  private Integer minPrice;

  @Column("max_price")
  private Integer maxPrice;

  @CreatedDate
  @Column("created_at")
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column("updated_at")
  private LocalDateTime updatedAt;

  public void incrementViewCount() {
    this.viewCount++;
  }
}
