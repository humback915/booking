package com.concertbooking.auth.service;

import com.concertbooking.auth.config.JwtProvider;
import com.concertbooking.auth.domain.User;
import com.concertbooking.auth.dto.LoginRequest;
import com.concertbooking.auth.dto.LoginResponse;
import com.concertbooking.auth.dto.SignupRequest;
import com.concertbooking.auth.exception.AuthErrorCode;
import com.concertbooking.auth.repository.UserRepository;
import com.concertbooking.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final JwtProvider jwtProvider;
  private final ReactiveTokenService tokenService;
  private final PasswordEncoder passwordEncoder;

  public Mono<Void> signup(SignupRequest request) {
    return userRepository
        .existsByEmail(request.getEmail())
        .flatMap(
            exists -> {
              if (exists) {
                return Mono.error(new BusinessException(AuthErrorCode.DUPLICATE_EMAIL));
              }
              String encoded = passwordEncoder.encode(request.getPassword());
              User user = User.createUser(request.getEmail(), encoded, request.getName());
              return userRepository.save(user).then();
            });
  }

  public Mono<LoginResponse> login(LoginRequest request) {
    return userRepository
        .findByEmail(request.getEmail())
        .switchIfEmpty(Mono.error(new BusinessException(AuthErrorCode.USER_NOT_FOUND)))
        .flatMap(
            user -> {
              if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                return Mono.error(new BusinessException(AuthErrorCode.INVALID_PASSWORD));
              }
              return createTokens(user);
            });
  }

  public Mono<LoginResponse> refresh(String refreshToken) {
    if (!jwtProvider.validateToken(refreshToken)) {
      return Mono.error(new BusinessException(AuthErrorCode.INVALID_REFRESH_TOKEN));
    }

    Long userId = jwtProvider.getUserId(refreshToken);
    return tokenService
        .isValidRefreshToken(userId, refreshToken)
        .flatMap(
            valid -> {
              if (!valid) {
                return Mono.error(new BusinessException(AuthErrorCode.INVALID_REFRESH_TOKEN));
              }
              return userRepository
                  .findById(userId)
                  .switchIfEmpty(Mono.error(new BusinessException(AuthErrorCode.USER_NOT_FOUND)))
                  .flatMap(this::createTokens);
            });
  }

  public Mono<Void> logout(String accessToken) {
    if (!jwtProvider.validateToken(accessToken)) {
      return Mono.empty();
    }

    Long userId = jwtProvider.getUserId(accessToken);
    long expiration = jwtProvider.getExpiration(accessToken);

    return Mono.when(
        tokenService.addToBlacklist(accessToken, expiration),
        tokenService.deleteRefreshToken(userId));
  }

  private Mono<LoginResponse> createTokens(User user) {
    String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getRole());
    String refreshToken = jwtProvider.generateRefreshToken(user.getId(), user.getRole());
    long refreshExpiration = jwtProvider.getExpiration(refreshToken);

    return tokenService
        .addToWhitelist(user.getId(), refreshToken, refreshExpiration)
        .thenReturn(
            LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .name(user.getName())
                .role(user.getRole().name())
                .build());
  }
}
