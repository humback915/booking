package com.concertbooking.concert.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("hall_seat_positions")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HallSeatPosition {

  @Id private Long id;

  @Column("hall_template_id")
  private Long hallTemplateId;

  @Column("row_num")
  private Integer rowNum;

  @Column("seat_num")
  private Integer seatNum;

  @Column("x_coord")
  private Double xCoord;

  @Column("y_coord")
  private Double yCoord;
}
