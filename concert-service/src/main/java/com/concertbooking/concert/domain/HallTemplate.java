package com.concertbooking.concert.domain;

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

@Table("hall_templates")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HallTemplate {

  @Id private Long id;

  @Column("building_id")
  private Long buildingId;

  @Column("hall_name")
  private String hallName;

  @Column("total_seats")
  private Integer totalSeats;

  @Column("total_rows")
  private Integer totalRows;

  @CreatedDate
  @Column("created_at")
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column("updated_at")
  private LocalDateTime updatedAt;
}
