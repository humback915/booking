package com.concertbooking.auth.config;

import com.concertbooking.common.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

  private final SecretKey secretKey;
  private final long accessTokenExpiration;
  private final long refreshTokenExpiration;

  public JwtProvider(
      @Value("${jwt.secret}") String secret,
      @Value("${jwt.access-token-expiration}") long accessTokenExpiration,
      @Value("${jwt.refresh-token-expiration}") long refreshTokenExpiration) {
    this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.accessTokenExpiration = accessTokenExpiration;
    this.refreshTokenExpiration = refreshTokenExpiration;
  }

  public String generateAccessToken(Long userId, Role role) {
    return generateToken(userId, role, "access", accessTokenExpiration);
  }

  public String generateRefreshToken(Long userId, Role role) {
    return generateToken(userId, role, "refresh", refreshTokenExpiration);
  }

  private String generateToken(Long userId, Role role, String type, long expirationMillis) {
    Date now = new Date();
    Date expiration = new Date(now.getTime() + expirationMillis);

    return Jwts.builder()
        .subject(String.valueOf(userId))
        .claim("type", type)
        .claim("role", role.getRole())
        .issuedAt(now)
        .expiration(expiration)
        .signWith(secretKey)
        .compact();
  }

  public boolean validateToken(String token) {
    try {
      Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }

  public Long getUserId(String token) {
    return Long.parseLong(getClaims(token).getSubject());
  }

  public Role getRole(String token) {
    String role = getClaims(token).get("role", String.class);
    return role.equals(Role.ADMIN.getRole()) ? Role.ADMIN : Role.USER;
  }

  public long getExpiration(String token) {
    return getClaims(token).getExpiration().getTime();
  }

  private Claims getClaims(String token) {
    return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
  }
}
