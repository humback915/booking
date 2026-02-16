package com.concertbooking.auth.domain;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("social_accounts")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialAccount {

  @Id private Long id;

  @Column("user_id")
  private Long userId;

  @Column("provider")
  private String provider;

  @Column("provider_id")
  private String providerId;

  @CreatedDate
  @Column("created_at")
  private LocalDateTime createdAt;
}
