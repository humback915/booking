package com.concertbooking.payment.domain;

import com.concertbooking.common.enums.PaymentMethod;
import com.concertbooking.common.enums.PaymentStatus;
import java.math.BigDecimal;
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

@Table("payments")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

  @Id private Long id;

  @Column("reservation_id")
  private Long reservationId;

  @Column("order_id")
  private String orderId;

  @Column("amount")
  private BigDecimal amount;

  @Column("payment_method")
  private PaymentMethod paymentMethod;

  @Column("payment_status")
  private PaymentStatus paymentStatus;

  @Column("pg_transaction_id")
  private String pgTransactionId;

  @Column("pg_response_code")
  private String pgResponseCode;

  @Column("initiated_at")
  private LocalDateTime initiatedAt;

  @Column("confirmed_at")
  private LocalDateTime confirmedAt;

  @Column("refunded_at")
  private LocalDateTime refundedAt;

  @CreatedDate
  @Column("created_at")
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column("updated_at")
  private LocalDateTime updatedAt;

  public void confirm(String pgTransactionId) {
    this.paymentStatus = PaymentStatus.COMPLETED;
    this.pgTransactionId = pgTransactionId;
    this.confirmedAt = LocalDateTime.now();
  }

  public void fail(String pgResponseCode) {
    this.paymentStatus = PaymentStatus.FAILED;
    this.pgResponseCode = pgResponseCode;
  }

  public void refund() {
    this.paymentStatus = PaymentStatus.REFUNDED;
    this.refundedAt = LocalDateTime.now();
  }
}
