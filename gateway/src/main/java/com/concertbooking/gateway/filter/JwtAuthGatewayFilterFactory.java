package com.concertbooking.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JwtAuthGatewayFilterFactory
    extends AbstractGatewayFilterFactory<JwtAuthGatewayFilterFactory.Config> {

  private final SecretKey secretKey;

  public JwtAuthGatewayFilterFactory(@Value("${jwt.secret}") String secret) {
    super(Config.class);
    this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  @Override
  public GatewayFilter apply(Config config) {
    return (exchange, chain) -> {
      ServerHttpRequest request = exchange.getRequest();
      String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

      if (authHeader == null || !authHeader.startsWith("Bearer ")) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
      }

      String token = authHeader.substring(7);

      try {
        Claims claims =
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();

        String userId = claims.getSubject();
        String role = claims.get("role", String.class);

        ServerHttpRequest mutatedRequest =
            request.mutate().header("X-User-Id", userId).header("X-User-Role", role).build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
      } catch (JwtException e) {
        log.warn("JWT validation failed: {}", e.getMessage());
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
      }
    };
  }

  @Getter
  @Setter
  public static class Config {}
}
