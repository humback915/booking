package com.concertbooking.auth.controller;

import com.concertbooking.auth.dto.LoginRequest;
import com.concertbooking.auth.dto.LoginResponse;
import com.concertbooking.auth.dto.SignupRequest;
import com.concertbooking.auth.service.AuthService;
import com.concertbooking.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpCookie;
import org.springframework.http.ResponseCookie;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/signup")
  public Mono<ApiResponse<Void>> signup(@Valid @RequestBody SignupRequest request) {
    return authService.signup(request).thenReturn(ApiResponse.ok("회원가입이 완료되었습니다"));
  }

  @PostMapping("/login")
  public Mono<ApiResponse<LoginResponse>> login(
      @Valid @RequestBody LoginRequest request, ServerHttpResponse response) {
    return authService
        .login(request)
        .map(
            loginResponse -> {
              addRefreshTokenCookie(response, loginResponse.getRefreshToken());
              return ApiResponse.ok(loginResponse);
            });
  }

  @PostMapping("/refresh")
  public Mono<ApiResponse<LoginResponse>> refresh(
      ServerHttpRequest request, ServerHttpResponse response) {
    String refreshToken = extractRefreshTokenFromCookie(request);
    return authService
        .refresh(refreshToken)
        .map(
            loginResponse -> {
              addRefreshTokenCookie(response, loginResponse.getRefreshToken());
              return ApiResponse.ok(loginResponse);
            });
  }

  @PostMapping("/logout")
  public Mono<ApiResponse<Void>> logout(ServerHttpRequest request, ServerHttpResponse response) {
    String token = extractBearerToken(request);
    response.addCookie(
        ResponseCookie.from("refreshToken", "").maxAge(0).path("/").httpOnly(true).build());
    return authService.logout(token).thenReturn(ApiResponse.ok("로그아웃되었습니다"));
  }

  private void addRefreshTokenCookie(ServerHttpResponse response, String refreshToken) {
    ResponseCookie cookie =
        ResponseCookie.from("refreshToken", refreshToken)
            .httpOnly(true)
            .secure(false)
            .path("/")
            .maxAge(7 * 24 * 60 * 60)
            .build();
    response.addCookie(cookie);
  }

  private String extractBearerToken(ServerHttpRequest request) {
    String authorization = request.getHeaders().getFirst("Authorization");
    if (authorization != null && authorization.startsWith("Bearer ")) {
      return authorization.substring(7);
    }
    return "";
  }

  private String extractRefreshTokenFromCookie(ServerHttpRequest request) {
    HttpCookie cookie = request.getCookies().getFirst("refreshToken");
    return cookie != null ? cookie.getValue() : "";
  }
}
