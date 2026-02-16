package com.concertbooking.booking.domain;

import com.concertbooking.common.enums.ReservationStatus;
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

@Table("reservations")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

  @Id private Long id;

  @Column("user_id")
  private Long userId;

  @Column("concert_id")
  private Long concertId;

  @Column("seat_id")
  private Long seatId;

  @Column("price")
  private Integer price;

  @Column("reservation_status")
  private ReservationStatus reservationStatus;

  @Column("reserved_at")
  private LocalDateTime reservedAt;

  @Column("confirmed_at")
  private LocalDateTime confirmedAt;

  @Column("cancelled_at")
  private LocalDateTime cancelledAt;

  @Column("expires_at")
  private LocalDateTime expiresAt;

  @CreatedDate
  @Column("created_at")
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column("updated_at")
  private LocalDateTime updatedAt;

  public void confirm() {
    this.reservationStatus = ReservationStatus.CONFIRMED;
    this.confirmedAt = LocalDateTime.now();
  }

  public void cancel() {
    this.reservationStatus = ReservationStatus.CANCELLED;
    this.cancelledAt = LocalDateTime.now();
  }

  public void expire() {
    this.reservationStatus = ReservationStatus.EXPIRED;
    this.cancelledAt = LocalDateTime.now();
  }

  public boolean isExpired() {
    return this.expiresAt != null && LocalDateTime.now().isAfter(this.expiresAt);
  }
}
