package com.concertbooking.concert.domain;

import com.concertbooking.common.enums.SeatLabel;
import com.concertbooking.common.enums.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("concert_seats")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConcertSeat {

  @Id private Long id;

  @Column("concert_id")
  private Long concertId;

  @Column("hall_seat_position_id")
  private Long hallSeatPositionId;

  @Column("section_label")
  private SeatLabel sectionLabel;

  @Column("seat_status")
  private SeatStatus seatStatus;

  public void updateStatus(SeatStatus status) {
    this.seatStatus = status;
  }
}
