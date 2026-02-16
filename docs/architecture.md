# Architecture

## MSA 구조

```
                    ┌──────────────┐
                    │   Frontend   │
                    │  User :5173  │
                    │  Admin :5174 │
                    └──────┬───────┘
                           │
                    ┌──────▼───────┐
                    │   Gateway    │
                    │    :8080     │
                    │  JWT 검증    │
                    │  라우팅/CORS  │
                    └──────┬───────┘
                           │
          ┌────────────────┼────────────────┐
          │                │                │
   ┌──────▼──────┐  ┌─────▼──────┐  ┌──────▼──────┐
   │ Auth Service │  │  Concert   │  │   Queue     │
   │    :8081     │  │  Service   │  │  Service    │
   │  회원/JWT    │  │   :8082    │  │   :8083     │
   │  Redis 토큰  │  │  CRUD/검색  │  │  대기열/스케줄│
   └──────┬───────┘  └─────┬──────┘  └──────┬──────┘
          │                │                │
          │         ┌──────▼──────┐         │
          │         │  Booking    │         │
          │         │  Service    │◄────────┘
          │         │   :8084     │
          │         │  분산 락/SSE │
          │         │  Saga 오케스 │
          │         └──────┬──────┘
          │                │
          │         ┌──────▼──────┐
          │         │  Payment    │
          │         │  Service    │
          │         │   :8085     │
          │         │  결제/환불   │
          └─────────┴──────┬──────┘
                           │
                    ┌──────▼───────┐
                    │    Redis     │
                    │    :6379     │
                    │  대기열/토큰  │
                    │  좌석 선점   │
                    └──────────────┘
```

## 서비스 간 통신

| 호출자 | 대상 | 프로토콜 | 용도 |
|--------|------|----------|------|
| Gateway | 모든 서비스 | HTTP | API 라우팅 |
| Booking → Concert | HTTP (WebClient) | 좌석 상태 업데이트 |
| Booking → Payment | HTTP (WebClient) | 결제 시작/확정/환불 (Saga) |
| Frontend → Booking | SSE | 실시간 좌석 상태 스트림 |
| Frontend → Queue | HTTP Polling | 대기열 상태 확인 (3초) |

## 기술 스택

- **Backend**: Java 21, Spring Boot 3.4.1, WebFlux, R2DBC
- **Database**: MySQL 8.0 (4개 DB 분리)
- **Cache/Queue**: Redis 7.2 (대기열, 토큰, 좌석 선점)
- **분산 락**: Redisson Reactive
- **Frontend**: React + TypeScript + TailwindCSS + Zustand
- **Gateway**: Spring Cloud Gateway 2024.0.0
