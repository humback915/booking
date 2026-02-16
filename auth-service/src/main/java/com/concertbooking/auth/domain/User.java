package com.concertbooking.auth.domain;

import com.concertbooking.common.enums.Role;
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

@Table("users")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

  @Id private Long id;

  @Column("email")
  private String email;

  @Column("password")
  private String password;

  @Column("name")
  private String name;

  @Column("role")
  private Role role;

  @CreatedDate
  @Column("created_at")
  private LocalDateTime createdAt;

  @LastModifiedDate
  @Column("updated_at")
  private LocalDateTime updatedAt;

  public static User createUser(String email, String encodedPassword, String name) {
    return User.builder().email(email).password(encodedPassword).name(name).role(Role.USER).build();
  }

  public void grantAdminRole() {
    this.role = Role.ADMIN;
  }
}
