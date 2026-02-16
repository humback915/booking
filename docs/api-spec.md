# API Specification

Base URL: `http://localhost:8080/api/v1`

## Auth Service (port 8081)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/auth/signup` | No | 회원가입 |
| POST | `/auth/login` | No | 로그인 (JWT 발급) |
| POST | `/auth/refresh` | Cookie | 토큰 갱신 |
| POST | `/auth/logout` | Bearer | 로그아웃 |

### POST /auth/signup
```json
Request: { "email": "user@test.com", "password": "12345678", "name": "홍길동" }
Response: { "success": true, "message": "회원가입이 완료되었습니다" }
```

### POST /auth/login
```json
Request: { "email": "user@test.com", "password": "12345678" }
Response: { "success": true, "data": { "accessToken": "...", "userId": 1, "name": "홍길동", "role": "USER" } }
Set-Cookie: refreshToken=...; HttpOnly
```

---

## Concert Service (port 8082)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/concerts` | No | 콘서트 목록 (커서 페이지네이션) |
| GET | `/concerts/{id}` | No | 콘서트 상세 |
| GET | `/concerts/{id}/seats` | No | 좌석 목록 |
| PUT | `/concerts/seats/{seatId}/status` | Internal | 좌석 상태 변경 |

### GET /concerts
```
Query: keyword, genre, status, cursorId, cursorValue, sortType, ascending, size
Response: { "success": true, "data": { "concerts": [...], "hasNext": true, "nextCursorId": 10, "nextCursorValue": "..." } }
```

---

## Queue Service (port 8083)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/queue/{concertId}/enter` | Bearer | 대기열 진입 |
| GET | `/queue/{concertId}/status` | Bearer | 대기열 상태 조회 |

### GET /queue/{concertId}/status
```json
Response: { "success": true, "data": { "status": "WAITING", "rank": 5, "totalWaiting": 100, "estimatedWaitSeconds": 6 } }
```

---

## Booking Service (port 8084)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/booking/concerts/{id}/seats/{seatId}/hold` | Bearer | 좌석 선점 (Redisson Lock) |
| POST | `/booking/concerts/{id}/seats/{seatId}/release` | Bearer | 좌석 해제 |
| GET | `/booking/concerts/{id}/seats/stream` | No (SSE) | 실시간 좌석 상태 스트림 |
| POST | `/booking/confirm` | Bearer | 예약 확정 (Saga) |
| POST | `/booking/reservations/{id}/cancel` | Bearer | 예약 취소 |

### POST /booking/concerts/{id}/seats/{seatId}/hold
```json
Request: { "price": 110000 }
Response: { "success": true, "data": { "reservationId": 1, "seatId": 5, "status": "LOCKED", "expiresAt": "2024-..." } }
```

### GET /booking/concerts/{id}/seats/stream (SSE)
```
event: seat-update
data: { "seatId": 5, "status": "LOCKED", "userId": 1, "action": "HOLD" }
```

---

## Payment Service (port 8085)

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/payments/initiate` | Internal | 결제 시작 |
| POST | `/payments/{id}/confirm` | Internal | 결제 확정 |
| POST | `/payments/{id}/refund` | Internal | 환불 |

---

## Gateway Headers

인증이 필요한 요청은 Gateway에서 JWT를 검증한 후 다운스트림 서비스로 전달:

- `X-User-Id`: 사용자 ID
- `X-User-Role`: 사용자 권한 (ROLE_USER / ROLE_ADMIN)
