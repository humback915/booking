# Concert Booking MSA - 프로젝트 전체 요약

## 1. 프로젝트 개요

TicketBlitz 모놀리식 프로젝트(Spring Boot 4.0 + JPA)를 참고하여 설계한 **MSA 기반 대용량 콘서트 좌석 예매 시스템**.

- **목표**: 10만 동시접속, 1만 TPS 대기열 처리, Redisson 분산 락 기반 좌석 선점
- **프로젝트 경로**: `/Users/jangroot/Desktop/spring/booking`

---

## 2. 기술 스택

| 구분 | 기술 |
|------|------|
| Language | Java 21 |
| Backend Framework | Spring Boot 3.4.1, WebFlux (Reactive) |
| Database Access | R2DBC (런타임), Flyway + JDBC (마이그레이션) |
| Database | MySQL 8.0 x 4개 (서비스별 분리) |
| Cache / Queue | Redis 7.2 |
| 분산 락 | Redisson Reactive |
| API Gateway | Spring Cloud Gateway 2024.0.0 |
| 인증 | JWT (JJWT 0.12.6) + Redis 토큰 관리 |
| Frontend | React 19 + TypeScript + Zustand + TailwindCSS (Vite) |
| 빌드 | Gradle 8.12 멀티모듈, Spotless (Google Java Format) |
| 인프라 | Docker Compose |

---

## 3. MSA 서비스 구조

```
                         ┌──────────────────┐
                         │    Frontend      │
                         │  User  :5173     │
                         │  Admin :5174     │
                         └────────┬─────────┘
                                  │
                         ┌────────▼─────────┐
                         │    Gateway       │
                         │     :8080        │
                         │  JWT 검증 / CORS  │
                         │  라우팅           │
                         └────────┬─────────┘
                                  │
        ┌─────────────┬───────────┼───────────┬──────────────┐
        │             │           │           │              │
  ┌─────▼─────┐ ┌─────▼─────┐ ┌──▼──────┐ ┌──▼───────┐ ┌───▼────────┐
  │   Auth    │ │  Concert  │ │  Queue  │ │ Booking  │ │  Payment   │
  │  :8081   │ │  :8082   │ │  :8083  │ │  :8084   │ │  :8085    │
  │ 회원/JWT  │ │ CRUD/검색 │ │ 대기열   │ │ 분산락/SSE│ │ 결제/환불  │
  └─────┬─────┘ └─────┬─────┘ └────────┘ │ Saga     │ └───────────┘
        │             │                   └──┬───┬───┘
        │             │    WebClient 호출     │   │
        │             │◄─────────────────────┘   │
        │             │                          │ WebClient 호출
        │             │         ┌────────────────▼──────┐
        │             │         │      Payment          │
        │             │         │      :8085             │
        │             │         └───────────────────────┘
        │             │
  ┌─────▼─────────────▼─────────────────────────────────┐
  │                     Redis :6379                      │
  │  대기열(ZSet) / 활성사용자(Set) / 토큰 / 좌석선점     │
  │  JWT 블랙리스트 / 리프레시 화이트리스트                │
  └─────────────────────────────────────────────────────┘
```

---

## 4. 모듈별 상세

### 4.1 common (공유 라이브러리)

| 패키지 | 내용 |
|--------|------|
| `exception` | `ErrorCode` 인터페이스, `BusinessException`, `GlobalErrorCode`, `GlobalExceptionHandler` (WebFlux Mono 반환) |
| `dto` | `ApiResponse<T>`, `ErrorResponse` |
| `enums` | `Role`, `Genre`, `ConcertStatus`, `SeatStatus`, `SeatLabel`, `ReservationStatus`, `PaymentStatus`, `PaymentMethod` |
| `redis` | `QueueRedisKey`, `SeatRedisKey` (키 패턴 유틸) |

### 4.2 gateway (포트 8080)

| 파일 | 역할 |
|------|------|
| `JwtAuthGatewayFilterFactory` | JWT 검증 후 `X-User-Id`, `X-User-Role` 헤더 주입 |
| `CorsGlobalConfig` | localhost:5173, 5174 CORS 허용 |
| `application.yml` | 서비스별 라우트 정의 (auth, concert, queue, booking, payment) |

**라우팅 규칙**:
- `/api/v1/auth/**` → auth-service (인증 불필요)
- `GET /api/v1/concerts/**` → concert-service (인증 불필요)
- `/api/v1/queue/**` → queue-service (JWT 필요)
- `/api/v1/booking/**` → booking-service (JWT 필요)
- SSE 스트림 → booking-service (인증 불필요)

### 4.3 auth-service (포트 8081)

| 구성요소 | 설명 |
|---------|------|
| **DB**: `auth_db` | `users`, `social_accounts` 테이블 |
| `User` (R2DBC) | email(UK), password(BCrypt), name, role |
| `SocialAccount` (R2DBC) | provider + providerId 유니크 |
| `JwtProvider` | JJWT 0.12.6, access/refresh 토큰 생성/검증 |
| `ReactiveTokenService` | Redis 블랙리스트(`blacklist:at:SHA256`), 화이트리스트(`whitelist:rt:userId`) |
| `AuthService` | signup, login, refresh, logout (모두 Mono 반환) |
| `AuthController` | POST signup/login/refresh/logout, HttpOnly 쿠키 |

### 4.4 concert-service (포트 8082)

| 구성요소 | 설명 |
|---------|------|
| **DB**: `concert_db` | 6개 테이블 (buildings, hall_templates, hall_seat_positions, concerts, concert_sections, concert_seats) |
| R2DBC 도메인 6개 | `Building`, `HallTemplate`, `HallSeatPosition`, `Concert`, `ConcertSection`, `ConcertSeat` |
| `ConcertCustomRepositoryImpl` | DatabaseClient 기반 커서 페이지네이션 (VIEW_COUNT/PRICE/BOOKING_START/CONCERT_DATE 정렬) |
| `ConcertService` | `Mono.zip()`으로 관계 데이터 조합 (R2DBC에 JOIN 없음) |
| `ConcertController` | 목록(커서), 상세, 좌석 조회, 좌석 상태 변경 (내부 API) |

**커서 페이지네이션 원리**:
```
WHERE (sort_column > cursorValue) OR (sort_column = cursorValue AND id > cursorId)
ORDER BY sort_column ASC, id ASC
LIMIT size + 1  -- hasNext 감지
```

### 4.5 queue-service (포트 8083)

| 구성요소 | 설명 |
|---------|------|
| **DB 없음** | 순수 Redis 기반 |
| `QueueService` | ZSet 진입(`ZADD score=timestamp`), 순위 조회(`ZRANK`), 예상시간 계산 |
| `QueueScheduler` | `Flux.interval(3초)` → 오픈 콘서트 순회 → `popMin(50명)` → active Set 이동 → 토큰 생성(10분 TTL) |
| `QueueController` | `POST /enter`, `GET /status` |

**대기열 흐름**:
```
1. 사용자 진입 → ZADD queue:{concertId} timestamp userId
2. 3초마다 스케줄러 → ZRANGE + ZREM → SADD active:{concertId}
3. 프론트엔드 3초 polling → status=ACTIVE 감지 → 좌석 선택 페이지 이동
```

**상수**: PROCESS_RATE=50, MAX_ACTIVE_USERS=100, SCHEDULER_INTERVAL=3초

### 4.6 booking-service (포트 8084) - 핵심

| 구성요소 | 설명 |
|---------|------|
| **DB**: `booking_db` | `reservations` 테이블 |
| `RedissonConfig` | `RedissonReactiveClient` 빈 |
| `SeatLockService` | **Redisson 분산 락**: `tryLock(3초 대기, 5초 리스)` → Redis hold key(`setIfAbsent`, 5분 TTL) |
| `SeatSseService` | `ConcurrentHashMap<concertId, Sinks.Many>` 기반 SSE 브로드캐스트 |
| `SeatSseController` | `GET /concerts/{id}/seats/stream` → `Flux<ServerSentEvent>` |
| `ReservationService` | 좌석 선점(PENDING, 5분 만료), 확정, 취소, 만료 스케줄러(30초 간격) |
| `BookingSagaOrchestrator` | 예약→결제→확정 Saga, 실패 시 보상 트랜잭션(환불+취소) |
| `ConcertServiceClient` | WebClient로 concert-service 좌석 상태 업데이트 |
| `PaymentServiceClient` | WebClient로 payment-service 결제 시작/확정/환불 |

**좌석 선점 흐름 (Redisson Lock)**:
```
1. RLockReactive.tryLock(3초 대기, 5초 리스)
2. Lock 획득 성공 → setIfAbsent(seat:hold:{concertId}:{seatId}, userId, 5분 TTL)
3. Lock 자동 해제 (5초 리스)
4. Reservation(PENDING) 생성, expiresAt = now + 5분
5. SSE 브로드캐스트 → 모든 구독자에게 LOCKED 상태 전파
```

**Saga 흐름**:
```
성공: 결제 시작(PENDING) → 예약 확정(CONFIRMED) → 결제 확정(COMPLETED) → 좌석 SOLD
실패: 결제 환불(REFUNDED) → 예약 취소(CANCELLED) → 좌석 AVAILABLE 복원
```

### 4.7 payment-service (포트 8085)

| 구성요소 | 설명 |
|---------|------|
| **DB**: `payment_db` | `payments`, `payment_logs` 테이블 |
| `Payment` (R2DBC) | orderId(UUID), amount, paymentMethod, paymentStatus, PG 응답 필드 |
| `PaymentLog` (R2DBC) | action, status, message (이력 추적) |
| `PaymentService` | initiate(PENDING), confirm(COMPLETED+PG_TX_ID), refund(REFUNDED) |
| `PaymentController` | 내부 API (booking-service에서 WebClient로 호출) |

---

## 5. 프론트엔드

### 5.1 frontend-user (포트 5173)

| 구분 | 내용 |
|------|------|
| **페이지 6개** | HomePage, ConcertListPage, ConcertDetailPage, QueuePage, SeatSelectionPage, PaymentPage |
| **스토어 3개** | `useAuthStore` (persist), `useQueueStore`, `useBookingStore` |
| **핵심 훅** | `useQueuePolling` (3초 polling, ACTIVE 감지 시 중단), `useSeatSSE` (EventSource, seat-update 이벤트) |
| **핵심 컴포넌트** | `SeatGrid` (행/열 그룹핑), `SeatCell` (상태별 색상), `QueueStatus` (프로그레스바) |
| **API 모듈** | auth, concert, queue, booking (axios + interceptor) |

**사용자 플로우**:
```
회원가입/로그인 → 콘서트 목록(커서 페이지네이션) → 콘서트 상세 →
대기열 진입(3초 polling) → ACTIVE 감지 → 좌석 선택(SSE 실시간) →
좌석 선점(Redisson Lock) → 결제 → 완료
```

### 5.2 frontend-admin (포트 5174)

| 구분 | 내용 |
|------|------|
| **레이아웃** | AdminLayout (사이드바 + 메인 콘텐츠) |
| **페이지 3개** | DashboardPage, ConcertListPage(테이블), ConcertFormPage(등록 폼) |

---

## 6. 데이터베이스 분리

| DB | 포트 | 테이블 | 서비스 |
|----|------|--------|--------|
| `auth_db` | 3306 | users, social_accounts | auth-service |
| `concert_db` | 3307 | buildings, hall_templates, hall_seat_positions, concerts, concert_sections, concert_seats | concert-service |
| `booking_db` | 3308 | reservations | booking-service |
| `payment_db` | 3309 | payments, payment_logs | payment-service |

---

## 7. Redis 키 패턴

| 키 | 타입 | TTL | 용도 |
|----|------|-----|------|
| `queue:{concertId}` | Sorted Set | - | 대기열 (score=timestamp) |
| `active:{concertId}` | Set | - | 활성 사용자 |
| `openConcerts` | Set | - | 오픈된 콘서트 목록 |
| `token:{concertId}:{userId}` | String | 10분 | 활성 토큰 |
| `seat:hold:{concertId}:{seatId}` | String | 5분 | 좌석 선점 (value=userId) |
| `seat:lock:{concertId}:{seatId}` | Redisson Lock | 5초 리스 | 분산 락 |
| `blacklist:at:{sha256}` | String | 토큰 잔여시간 | 로그아웃 JWT |
| `whitelist:rt:{userId}` | String | 7일 | 리프레시 토큰 |

---

## 8. 서비스 간 통신

| 호출자 → 대상 | 프로토콜 | 용도 |
|---------------|----------|------|
| Gateway → 모든 서비스 | HTTP 라우팅 | API 프록시 + JWT 검증 |
| Booking → Concert | HTTP (WebClient) | 좌석 상태 업데이트 (`PUT /seats/{id}/status`) |
| Booking → Payment | HTTP (WebClient) | 결제 시작/확정/환불 (Saga) |
| Frontend → Booking | SSE (EventSource) | 실시간 좌석 상태 스트림 |
| Frontend → Queue | HTTP Polling (3초) | 대기열 상태 확인 |

---

## 9. 빌드 및 실행 명령어

```bash
# 전체 빌드
./gradlew build -x test

# 코드 포맷
./gradlew spotlessApply

# Docker 인프라
docker-compose up -d

# 서비스 개별 기동
./gradlew :gateway:bootRun          # 8080
./gradlew :auth-service:bootRun     # 8081
./gradlew :concert-service:bootRun  # 8082
./gradlew :queue-service:bootRun    # 8083
./gradlew :booking-service:bootRun  # 8084
./gradlew :payment-service:bootRun  # 8085

# 프론트엔드
cd frontend-user && npm run dev     # 5173
cd frontend-admin && npm run dev    # 5174
```

---

## 10. 파일 통계

| 구분 | 수량 |
|------|------|
| Gradle 서브모듈 | 7개 (common, gateway, auth, concert, queue, booking, payment) |
| Java 소스 파일 | 96개 |
| Flyway 마이그레이션 | 4개 |
| TypeScript/TSX 파일 | 34개 |
| React 페이지 | 9개 (user 6 + admin 3) |
| Zustand 스토어 | 3개 |
| API 엔드포인트 | 15개 |

---

## 11. 핵심 아키텍처 결정 사항

| 결정 | 이유 |
|------|------|
| R2DBC + Flyway 이중 드라이버 | Flyway는 JDBC만 지원, 런타임은 R2DBC 논블로킹 |
| FK ID 저장 + `Mono.zip()` 조합 | R2DBC에 JPA `@ManyToOne` 관계 없음 |
| `ConcertSection` 별도 테이블 | JPA `@ElementCollection` → R2DBC에서는 별도 엔티티 |
| SSE > WebSocket | 좌석 상태는 서버→클라이언트 단방향, WebFlux 네이티브 지원 |
| Gateway JWT 검증 | 다운스트림은 `X-User-Id` 헤더만 신뢰, JWT secret 불필요 |
| Saga 패턴 (Orchestration) | booking-service가 오케스트레이터, 보상 트랜잭션 관리 |
| Redisson 분산 락 | `setIfAbsent`만으로는 race condition 가능, tryLock으로 원자성 보장 |
| 커서 기반 페이지네이션 | offset 방식 대비 대용량 데이터에서 일관된 성능 |
| 서비스별 DB 분리 | MSA 원칙 준수, 서비스 독립 배포 가능 |

---

## 12. 모놀리식(TicketBlitz) → MSA 변환 매핑

| TicketBlitz (모놀리식) | Concert Booking (MSA) |
|----------------------|----------------------|
| JPA `@Entity` | R2DBC `@Table` |
| `@ManyToOne(fetch=LAZY)` | FK ID 필드 + `Mono.zip()` |
| `@ElementCollection` (ConcertSection) | 별도 테이블 + Repository |
| QueryDSL 커서 페이지네이션 | DatabaseClient SQL 커서 페이지네이션 |
| STOMP WebSocket (양방향) | SSE (서버→클라이언트 단방향) |
| `StringRedisTemplate.setIfAbsent()` | Redisson `RLockReactive.tryLock()` + `setIfAbsent()` |
| `@Scheduled(fixedDelay=3000)` | `Flux.interval(Duration.ofSeconds(3))` |
| `SecurityFilterChain` + `JwtAuthenticationFilter` | Gateway `JwtAuthGatewayFilterFactory` |
| 단일 MySQL | MySQL x4 (서비스별 분리) |
| `RedisTemplate<String, Object>` | `ReactiveStringRedisTemplate` |
| 동기 서비스 메서드 | `Mono<T>` / `Flux<T>` 반환 |
