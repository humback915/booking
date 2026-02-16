package com.concertbooking.concert.domain;

import com.concertbooking.common.enums.SeatLabel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("concert_sections")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConcertSection {

  @Id private Long id;

  @Column("concert_id")
  private Long concertId;

  @Column("section_label")
  private SeatLabel sectionLabel;

  @Column("row_start")
  private Integer rowStart;

  @Column("row_end")
  private Integer rowEnd;

  @Column("price")
  private Integer price;

  @Column("color")
  private String color;
}
