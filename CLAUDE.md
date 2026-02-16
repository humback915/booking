# CLAUDE.md

## 프로젝트 개요

Concert Booking MSA - 대용량 콘서트 좌석 예매 시스템. MSA 기반으로 10만 동시접속, 1만 TPS 대기열 처리, Redisson 분산 락 좌석 선점을 목표로 설계.

## 기술 스택

- **Backend**: Java 21, Spring Boot 3.4.1, WebFlux, R2DBC (MySQL), Redis, Redisson
- **Frontend**: React + TypeScript + Zustand + TailwindCSS (Vite)
- **인프라**: Docker Compose (MySQL x4 + Redis), Spring Cloud Gateway

## 빌드 및 실행

```bash
# 백엔드 빌드
./gradlew build -x test                    # 전체 빌드 (테스트 제외)
./gradlew :auth-service:build -x test      # 특정 서비스 빌드
./gradlew spotlessApply                    # 코드 포맷 자동 수정
./gradlew spotlessCheck                    # 코드 포맷 검사

# 인프라
docker-compose up -d                       # MySQL x4 + Redis 기동

# 서비스 개별 기동
./gradlew :auth-service:bootRun            # 인증 서비스 (8081)
./gradlew :concert-service:bootRun         # 콘서트 서비스 (8082)
./gradlew :queue-service:bootRun           # 대기열 서비스 (8083)
./gradlew :booking-service:bootRun         # 예약 서비스 (8084)
./gradlew :payment-service:bootRun         # 결제 서비스 (8085)
./gradlew :gateway:bootRun                 # Gateway (8080)

# 프론트엔드
cd frontend-user && npm run dev            # 사용자 앱 (5173)
cd frontend-admin && npm run dev           # 관리자 앱 (5174)
```

## MSA 모듈 구조

| 모듈 | 포트 | 역할 |
|------|------|------|
| `common` | (라이브러리) | 공유 DTO, enum, 예외, Redis 키 유틸 |
| `gateway` | 8080 | API 라우팅, JWT 검증, CORS |
| `auth-service` | 8081 | 회원가입/로그인, JWT 발급, Redis 토큰 관리 |
| `concert-service` | 8082 | 콘서트 CRUD, 좌석 관리, 커서 페이지네이션 |
| `queue-service` | 8083 | Redis Sorted Set 대기열, 스케줄러 활성화 |
| `booking-service` | 8084 | Redisson 분산 락 좌석 선점, 예약, SSE, Saga |
| `payment-service` | 8085 | 결제 처리, Saga 참여자 |
| `frontend-user` | 5173 | 사용자 React 앱 |
| `frontend-admin` | 5174 | 관리자 React 앱 |

## 아키텍처 핵심 결정

1. **R2DBC + Flyway 이중 드라이버**: Flyway는 JDBC로 마이그레이션, 런타임은 R2DBC
2. **R2DBC 관계 없음**: FK ID 저장 후 `Mono.zip()`으로 조합
3. **SSE > WebSocket**: 좌석 상태 브로드캐스트에 SSE 사용 (WebFlux 네이티브)
4. **Gateway JWT 검증**: 다운스트림은 `X-User-Id` 헤더 신뢰
5. **Saga 패턴**: booking-service가 오케스트레이터, payment-service가 참여자
6. **Redisson 분산 락**: tryLock(3초 대기, 5초 리스) → Redis hold key(5분 TTL)

## 코드 스타일

Spotless: Google Java Format, 미사용 import 제거, 후행 공백 제거. 커밋 전 `./gradlew spotlessApply` 실행.

## 데이터베이스

- auth_db (3306): users, social_accounts
- concert_db (3307): buildings, hall_templates, hall_seat_positions, concerts, concert_sections, concert_seats
- booking_db (3308): reservations
- payment_db (3309): payments, payment_logs

## Redis 키 패턴

- `queue:{concertId}` - 대기열 Sorted Set (score=timestamp)
- `active:{concertId}` - 활성 사용자 Set
- `token:{concertId}:{userId}` - 활성 토큰 (10분 TTL)
- `seat:hold:{concertId}:{seatId}` - 좌석 선점 (5분 TTL)
- `seat:lock:{concertId}:{seatId}` - Redisson 분산 락
- `blacklist:at:{sha256}` - 로그아웃 JWT 블랙리스트
- `whitelist:rt:{userId}` - 리프레시 토큰 화이트리스트
