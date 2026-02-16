package com.concertbooking.concert.domain;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("buildings")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Building {

  @Id private Long id;

  @Column("name")
  private String name;

  @Column("address")
  private String address;

  @CreatedDate
  @Column("created_at")
  private LocalDateTime createdAt;
}
