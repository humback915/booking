package com.concertbooking.payment.domain;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("payment_logs")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentLog {

  @Id private Long id;

  @Column("payment_id")
  private Long paymentId;

  @Column("action")
  private String action;

  @Column("status")
  private String status;

  @Column("message")
  private String message;

  @CreatedDate
  @Column("created_at")
  private LocalDateTime createdAt;
}
