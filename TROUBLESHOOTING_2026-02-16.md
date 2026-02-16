# Troubleshooting Log - 2026년 2월 16일

이 문서는 Gemini CLI 에이전트와 사용자 간의 상호 작용 중 발생한 문제들과 해결 과정을 기록합니다.

## 1. 초기 프로젝트 분석 및 개선 제안

**요청:** 프로젝트 분석, 누락된 기능, 우선순위 작업 제안 (대용량 트래픽 설계 전문가 관점)

**분석 및 제안:**
*   **강점**: MSA 구조, Reactive Stack (WebFlux, R2DBC), Redisson 분산 락, Saga 패턴, Redis 활용 등 견고한 아키텍처 및 기술 스택.
*   **개선 필요 영역 (우선순위 순):**
    1.  **Observability (모니터링, 로깅, 트레이싱)**: 가장 시급. ELK/EFK, Prometheus/Grafana, Distributed Tracing (Zipkin) 도입.
    2.  **Resilience (회복탄력성)**: Circuit Breaker (Resilience4j) 도입.
    3.  **Scalability (확장성)**: 캐싱 전략 강화, Rate Limiting 도입.
    4.  **Security (보안)**: 내부 API 보호, Rate Limiting.
    5.  **Testing Strategy (테스트 전략)**: 단위, 통합, 계약, E2E, 성능 테스트.

## 2. 구현 진행 및 발생 문제

### 2.1. 중앙 집중식 로깅 (Logstash Logback Encoder) 및 분산 트레이싱 (Micrometer Tracing + Zipkin) 구현

**계획:**
*   각 서비스 `build.gradle`에 `micrometer-tracing-bridge-brave`, `zipkin-reporter-brave`, `net.logstash.logback:logstash-logback-encoder` 의존성 추가.
*   각 서비스 `src/main/resources`에 `logback-spring.xml` 생성 (JSON 형식 로깅).
*   `docker-compose.yml`에 `zipkin` 서비스 추가 및 서비스 환경변수 설정.
*   각 서비스 `application.yml`에 `spring.zipkin.base-url` 설정.

**발생 문제 및 해결:**
*   **문제 1: `booking-service/build.gradle` 빌드 실패 (`Unexpected character: '#'`)**
    *   **원인**: `io.github.resilience4j:resilience4j-micrometer` 의존성 옆에 ` # Optional: for metrics integration`와 같이 인라인 주석(`#`)이 Gradle Groovy DSL에서 허용되지 않는 위치에 사용됨.
    *   **해결**: 해당 주석 제거.
*   **문제 2: `gateway:spotlessJavaCheck FAILED`**
    *   **원인**: `gateway/src/main/java/com/concertbooking/gateway/GatewayApplication.java` 파일에 코드 스타일 위반이 발생.
    *   **해결**: `./gradlew :gateway:spotlessApply` 명령어를 실행하여 코드 스타일 자동 수정.
*   **문제 3: `booking-service` 종속성 해결 실패 (`Could not find org.springframework.cloud:...`)**
    *   **원인**: `booking-service/build.gradle`에 Spring Cloud 관련 종속성(Resilience4j)을 선언했으나, `dependencyManagement` 블록에 Spring Cloud BOM (`spring-cloud-dependencies`)이 누락됨.
    *   **해결**: `gateway/build.gradle`을 참고하여 `booking-service/build.gradle`에 `ext` 블록과 `dependencyManagement` 블록을 추가하여 Spring Cloud BOM import.
*   **문제 4: Docker 이미지 빌드 실패 (`openjdk:21-jdk-slim: not found`)**
    *   **원인**: `Dockerfile`에서 사용된 `openjdk:21-jdk-slim` 이미지가 Docker Hub에서 deprecated되어 찾을 수 없음.
    *   **해결**: 모든 `Dockerfile`의 FROM 이미지를 `eclipse-temurin:21-jdk-jammy`로 변경.
*   **문제 5: Spring Boot 서비스 시작 실패 (`logback-spring.xml` XML 파싱 에러)**
    *   **원인**: 모든 서비스의 `logback-spring.xml` 파일에 `<stackTrace>stack_trace</stackTrace>` 엘리먼트가 XML 파싱 오류를 발생시킴. (line 23, column 42).
    *   **해결**: 모든 서비스의 `src/main/resources/logback-spring.xml` 파일을 제거하여 Spring Boot의 기본 로깅 설정을 사용하도록 변경. (추후 구조화된 로깅 재설정 필요)
    *   **원결과**: `rm` 명령 후에도 Docker 이미지 재빌드 시 기존 문제가 있는 파일이 계속 포함되는 문제 발생.
    *   **진정한 해결**: `docker compose down`으로 모든 컨테이너 중지/제거 후, `docker rmi`로 기존 서비스 이미지들 삭제. 이후 `gradlew clean` 및 `gradlew build`로 JAR 재빌드 후 `docker compose up --build --no-cache -d` 명령으로 캐시 없이 완전히 재빌드 및 재시작. (`--no-cache`는 `docker compose build --no-cache` 후 `docker compose up -d`로 분리 실행해야 함을 인지).

### 2.2. 메트릭 및 모니터링 (Prometheus, Grafana) 구현

**계획:**
*   각 서비스 `build.gradle`에 `micrometer-registry-prometheus` 의존성 추가.
*   각 서비스 `application.yml`에 `management.endpoints.web.exposure.include=health,prometheus` 설정.
*   `docker-compose.yml`에 `prometheus`, `grafana` 서비스 추가.
*   `prometheus/prometheus.yml`, `grafana/provisioning/datasources/datasource.yml` 파일 생성.
*   각 서비스의 `Dockerfile` 생성 (기존 빌드 스크립트에서 자동화되지 않음).

**발생 문제 및 해결:**
*   위 `logback-spring.xml` 문제로 인해 서비스 기동 실패 이슈가 우선적으로 발생함.
*   `Dockerfile`의 기본 이미지 문제 (`openjdk:21-jdk-slim` -> `eclipse-temurin:21-jdk-jammy`) 해결.

### 2.3. 회로 차단기 (Resilience4j) 구현

**계획:**
*   `booking-service/build.gradle`에 `spring-cloud-starter-circuitbreaker-reactor-resilience4j`, `resilience4j-micrometer` 의존성 추가.
*   `booking-service/application.yml`에 Resilience4j 설정 추가.
*   (코드 수정 필요) `booking-service` 내 WebClient 호출에 Circuit Breaker 적용.

**발생 문제 및 해결:**
*   `booking-service/build.gradle`에 Spring Cloud BOM 누락 문제 해결.

### 2.4. 캐싱 전략 (Spring Cache + Redis) 강화

**계획:**
*   `concert-service/application.yml`에 Spring Cache 설정 추가 (type: redis).
*   `concert-service/build.gradle`에 `spring-boot-starter-cache` 의존성 추가.
*   (코드 수정 필요) `concert-service` 메인 애플리케이션 클래스에 `@EnableCaching`, 서비스 메서드에 `@Cacheable`, `@CacheEvict` 적용.

**발생 문제 및 해결:**
*   없음.

### 2.5. 게이트웨이에 Rate Limiting 구현

**계획:**
*   `gateway/application.yml`에 `RequestRateLimiter` 필터 설정.
*   `GatewayApplication.java`에 `KeyResolver` 빈 정의.

**발생 문제 및 해결:**
*   **문제 1: `gateway` 서비스 `Connection refused: localhost/...`**
    *   **원인**: `gateway/application.yml`의 `routes` 섹션에서 `uri`가 Docker Compose 네트워크 내부의 서비스 이름(`http://auth-service:8081` 등)이 아닌 `localhost`로 설정되어 있었음.
    *   **해결**: `gateway/application.yml`의 모든 `uri: http://localhost:PORT`를 `uri: http://SERVICE_NAME:PORT`로 변경.
    *   **재발 문제**: `application.yml` 변경이 Docker 이미지 빌드에 반영되지 않음 (Gradle 빌드 캐시 문제).
    *   **재해결**: `gradlew :gateway:clean`, `gradlew :gateway:build -x test` 후 `docker compose up --build gateway -d`로 게이트웨이만 재빌드 및 재시작.
*   **문제 2: 루트 경로 (`http://localhost:8080`) 접근 시 `500 Server Error` (`java.lang.UnsupportedOperationException` from `DedupeResponseHeaderGatewayFilterFactory`)**
    *   **원인**: `default-filters`에 포함된 `DedupeResponseHeader` 필터가 `RedirectTo` 필터에 의해 이미 커밋된 응답 헤더를 수정하려 시도하여 `UnsupportedOperationException` 발생.
    *   **해결**: `gateway/application.yml`의 `default-filters`에서 `DedupeResponseHeader` 필터 제거. (리다이렉트에는 해당 필터가 불필요하며, 다른 라우트에서 필요한 경우 해당 라우트에 개별적으로 적용해야 함).

## 3. 현재 상태 (2026-02-16)

*   모든 Gradle 프로젝트 성공적으로 빌드.
*   모든 Docker 이미지가 `eclipse-temurin:21-jdk-jammy` 기반으로 캐시 없이 재빌드됨.
*   모든 서비스 컨테이너가 성공적으로 기동됨 (MySQL, Redis, Zipkin, Prometheus, Grafana, 모든 Spring Boot 마이크로서비스).
*   `http://localhost:8080`로 접근 시 `http://localhost:8080/api/v1/concerts`로 **정상적으로 리디렉션됨.**
*   `http://localhost:8080/api/v1/concerts`로 직접 접근 시 `{"success":true,"data":{"concerts":[],"hasNext":false,"nextCursorId":null,"nextCursorValue":null}}`를 반환하며 **정상적으로 작동함.** (DB에 데이터가 없으므로 빈 목록 반환은 예상된 동작).
*   Zipkin (http://localhost:9411), Prometheus (http://localhost:9090), Grafana (http://localhost:3000, admin/admin) 모두 접속 가능.

## 4. 해결되지 않은 문제 (다음 디버깅 필요)

*   **500 에러 (`{"code":"G002","message":"내부 서버 오류가 발생했습니다"}`)**: 특정 API 엔드포인트에서 500 에러와 함께 이 커스텀 JSON 응답이 발생하는 문제.
    *   **현재 문제**: 해당 오류 발생 시 로그가 출력되지 않아 원인 파악이 어려움.
    *   **다음 단계**: 오류가 발생하는 **API 엔드포인트와 요청 바디(POST/PUT의 경우)를 특정**해야 함. 이후 해당 서비스의 로그 레벨을 `DEBUG`로 높이거나, 예외 핸들러가 상세 로그를 출력하도록 수정하여 문제의 근본 원인을 파악해야 함.

---
