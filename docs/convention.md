# ANDROMEDA 개발 컨벤션

> 버전과 무관한 공통 개발 표준

## 1. API Response 표준

### 1.1 정상 응답

**HTTP Status**: 2xx

```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "admin",
    "name": "홍길동"
  }
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| `success` | boolean | 항상 `true` |
| `data` | object \| array | 응답 데이터 |

**목록 조회 (페이지네이션 포함)**:
```json
{
  "success": true,
  "data": [
    { "id": 1, "name": "제품A" },
    { "id": 2, "name": "제품B" }
  ],
  "pagination": {
    "nextCursor": "eyJpZCI6Mn0=",
    "hasMore": true,
    "limit": 20
  }
}
```

### 1.2 에러 응답

**HTTP Status**: 4xx, 5xx

```json
{
  "success": false,
  "error": {
    "code": "AUTH_001",
    "type": "INVALID_CREDENTIALS",
    "message": "아이디 또는 비밀번호가 올바르지 않습니다."
  }
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| `success` | boolean | 항상 `false` |
| `error.code` | string | 에러 식별 코드 (로그 추적용) |
| `error.type` | string | 에러 유형 (프론트엔드 분기용) |
| `error.message` | string | 사용자 표시 메시지 |
| `error.details` | array | (선택) Validation 에러 상세 |

### 1.3 Validation 에러 응답

**HTTP Status**: 400 Bad Request

```json
{
  "success": false,
  "error": {
    "code": "COMMON_001",
    "type": "VALIDATION_ERROR",
    "message": "입력값이 올바르지 않습니다.",
    "details": [
      { "field": "email", "message": "이메일 형식이 올바르지 않습니다." },
      { "field": "phone", "message": "전화번호는 필수입니다." },
      { "field": "username", "message": "사용자 아이디는 4자 이상이어야 합니다." }
    ]
  }
}
```

**중요**: Validation은 모든 필드를 검증한 후 에러 목록을 한 번에 반환 (첫 에러에서 중단하지 않음)

### 1.4 프론트엔드 처리 예시

```javascript
// 글로벌 에러 핸들러
function handleError(error) {
  const { code, type, message, details } = error;

  // 1단계: type 기반 공통 처리 (6개)
  if (type === 'VALIDATION_ERROR') {
    return details.forEach(d => setFieldError(d.field, d.message));
  }
  if (type === 'TOKEN_EXPIRED') return refreshAndRetry();
  if (type === 'TOKEN_INVALID') return logout();
  if (type === 'SESSION_EXISTS') return showForceLogoutModal();
  if (type === 'ACCESS_DENIED') return router.push('/unauthorized');
  if (type === 'ACCOUNT_LOCKED') return showAccountLockedModal();

  // 2단계: code 기반 특수 처리 (기획 요청에 따라 추가)
  if (code === 'USER_003') return showLoginSuggestModal();  // 이메일 중복 → 로그인 유도
  // if (code === 'PRODUCT_002') return showAutoGenerateButton();
  // ... 필요시 추가

  // 3단계: 기본 처리 (토스트)
  return showToast(message);
}

// API 클라이언트
async function apiCall(url, options) {
  const response = await fetch(url, options);
  const result = await response.json();

  if (result.success) {
    return result.data;
  } else {
    handleError(result.error);
    throw new ApiError(result.error);
  }
}
```

**프론트-백엔드 계약**:

| 우선순위 | 분기 기준 | 용도 | 관리 주체 |
|----------|----------|------|-----------|
| 1 | `type` | 공통 UI 패턴 (6개 고정) | 백엔드 |
| 2 | `code` | 기획별 특수 처리 | 프론트-백엔드 협의 |
| 3 | `details` | 추가 데이터 전달 | 백엔드 |
| 4 | `message` | 기본 토스트 표시 | 백엔드 |

**원칙**:
1. `type`으로 최대한 커버 (6개 특수 처리)
2. 기획상 세부 분기 필요시 `code`로 분기
3. `details`는 데이터 전달용 (분기 기준으로 사용 X)
4. `message`는 항상 사용자에게 보여줄 수 있는 문구

---

## 2. 에러 코드 체계

### 2.1 code와 type의 역할

| 필드 | 역할 | 형식 | 사용처 |
|------|------|------|--------|
| `code` | 도메인 식별 + 로그 추적 | `{DOMAIN}_{NUM}` | 백엔드 로그, CS 문의 |
| `type` | 프론트엔드 분기 처리 | `{ACTION}_{REASON}` | 프론트엔드 UI 분기 |

**설계 원칙**:
- `code`: 도메인별 고유 식별자 (어디서 발생했는지)
- `type`: 에러 종류 (어떻게 처리할지) - 도메인 간 재사용

```json
// 같은 type, 다른 도메인
{ "code": "USER_001",    "type": "NOT_FOUND", "message": "사용자를 찾을 수 없습니다." }
{ "code": "PRODUCT_001", "type": "NOT_FOUND", "message": "제품을 찾을 수 없습니다." }
{ "code": "ORDER_001",   "type": "NOT_FOUND", "message": "주문을 찾을 수 없습니다." }
```

### 2.2 code 형식

```
{도메인}_{순번}
```

- **도메인**: 대문자 영문 (AUTH, USER, PRODUCT 등)
- **순번**: 3자리 숫자 (001, 002, ...)

### 2.3 공통 type 목록 (재사용)

| type | 설명 | 프론트 처리 |
|------|------|------------|
| `NOT_FOUND` | 리소스 없음 | 토스트 |
| `DUPLICATE` | 중복 | 토스트 (필드 하이라이트) |
| `INVALID_TRANSITION` | 상태 변경 불가 | 토스트 |
| `INSUFFICIENT` | 부족 (재고 등) | 토스트 |
| `EXPIRED` | 만료 (LOT 등) | 토스트 |
| `INVALID_REQUEST` | 잘못된 요청 | 토스트 |

### 2.4 특수 처리 type (프론트엔드 필수 분기)

프론트엔드가 **반드시 특수 처리**해야 하는 type 목록:

| type | 프론트 처리 | 설명 |
|------|------------|------|
| `VALIDATION_ERROR` | 필드별 에러 표시 | details 배열 순회 |
| `TOKEN_EXPIRED` | 토큰 자동 갱신 후 재시도 | 401 |
| `TOKEN_INVALID` | 로그아웃 + 로그인 페이지 이동 | 401 |
| `SESSION_EXISTS` | 확인 모달 (강제 로그아웃 옵션) | 409 |
| `ACCESS_DENIED` | 권한 없음 페이지 이동 | 403 |
| `ACCOUNT_LOCKED` | 안내 모달 | 401 |

**나머지 type**: `showToast(error.message)`로 통일 처리

### 2.5 도메인별 에러 코드

#### 공통 (COMMON)

| 코드 | type | HTTP | 설명 |
|------|------|------|------|
| `COMMON_001` | `VALIDATION_ERROR` | 400 | 입력값 검증 실패 |
| `COMMON_002` | `INVALID_REQUEST` | 400 | 잘못된 요청 형식 |
| `COMMON_003` | `NOT_FOUND` | 404 | 리소스 없음 |
| `COMMON_004` | `METHOD_NOT_ALLOWED` | 405 | 허용되지 않은 HTTP 메서드 |
| `COMMON_005` | `DUPLICATE` | 409 | 리소스 충돌 |
| `COMMON_006` | `RATE_LIMIT_EXCEEDED` | 429 | 요청 한도 초과 |

#### 인증/인가 (AUTH)

| 코드 | type | HTTP | 설명 |
|------|------|------|------|
| `AUTH_001` | `INVALID_CREDENTIALS` | 401 | 아이디/비밀번호 불일치 |
| `AUTH_002` | `TOKEN_EXPIRED` | 401 | 토큰 만료 |
| `AUTH_003` | `TOKEN_INVALID` | 401 | 유효하지 않은 토큰 |
| `AUTH_004` | `SESSION_EXISTS` | 409 | 기존 세션 존재 (중복 로그인) |
| `AUTH_005` | `ACCOUNT_LOCKED` | 401 | 계정 잠금 (로그인 실패 초과) |
| `AUTH_006` | `ACCESS_DENIED` | 403 | 권한 없음 |
| `AUTH_007` | `ACCESS_DENIED` | 403 | 창고 접근 권한 없음 |
| `AUTH_008` | `INVALID_REQUEST` | 400 | X-Warehouse-Id 헤더 누락 |

#### 사용자 (USER)

| 코드 | type | HTTP | 설명 |
|------|------|------|------|
| `USER_001` | `NOT_FOUND` | 404 | 사용자 없음 |
| `USER_002` | `DUPLICATE` | 409 | 사용자 아이디 중복 |
| `USER_003` | `DUPLICATE` | 409 | 이메일 중복 |
| `USER_004` | `INVALID_REQUEST` | 400 | 현재 비밀번호 불일치 |
| `USER_005` | `INVALID_REQUEST` | 400 | 새 비밀번호가 기존과 동일 |

#### 제품 (PRODUCT)

| 코드 | type | HTTP | 설명 |
|------|------|------|------|
| `PRODUCT_001` | `NOT_FOUND` | 404 | 제품 없음 |
| `PRODUCT_002` | `DUPLICATE` | 409 | 제품 코드 중복 |
| `PRODUCT_003` | `DUPLICATE` | 409 | 바코드 중복 |
| `PRODUCT_004` | `NOT_FOUND` | 404 | 단위 없음 |
| `PRODUCT_005` | `NOT_FOUND` | 404 | 카테고리 없음 |

#### 재고 (INVENTORY)

| 코드 | type | HTTP | 설명 |
|------|------|------|------|
| `INVENTORY_001` | `INSUFFICIENT` | 422 | 재고 부족 |
| `INVENTORY_002` | `INSUFFICIENT` | 422 | 가용 재고 부족 (예약 고려) |
| `INVENTORY_003` | `NOT_FOUND` | 404 | LOT 없음 |
| `INVENTORY_004` | `EXPIRED` | 422 | 유통기한 만료 LOT |
| `INVENTORY_005` | `NOT_FOUND` | 404 | 로케이션 없음 |
| `INVENTORY_006` | `NOT_FOUND` | 404 | 창고 없음 |

#### 발주/입고 (PURCHASE, INBOUND)

| 코드 | type | HTTP | 설명 |
|------|------|------|------|
| `PURCHASE_001` | `NOT_FOUND` | 404 | 발주서 없음 |
| `PURCHASE_002` | `INVALID_TRANSITION` | 422 | 상태 전이 불가 |
| `PURCHASE_003` | `DUPLICATE` | 409 | 이미 승인됨 |
| `PURCHASE_004` | `INVALID_REQUEST` | 422 | 승인 필요 |
| `INBOUND_001` | `NOT_FOUND` | 404 | 입고 없음 |
| `INBOUND_002` | `INVALID_REQUEST` | 422 | 검수 필요 |

#### 판매/출고 (SALES, OUTBOUND)

| 코드 | type | HTTP | 설명 |
|------|------|------|------|
| `SALES_001` | `NOT_FOUND` | 404 | 판매 주문 없음 |
| `SALES_002` | `INVALID_TRANSITION` | 422 | 상태 전이 불가 |
| `SALES_003` | `DUPLICATE` | 409 | 이미 확정됨 |
| `SALES_004` | `INVALID_TRANSITION` | 422 | 취소 불가 상태 |
| `OUTBOUND_001` | `NOT_FOUND` | 404 | 출고 없음 |
| `OUTBOUND_002` | `INVALID_REQUEST` | 422 | 피킹 미완료 |

#### 시스템 (SYSTEM)

| 코드 | type | HTTP | 설명 |
|------|------|------|------|
| `SYSTEM_001` | `INTERNAL_ERROR` | 500 | 데이터베이스 오류 |
| `SYSTEM_002` | `INTERNAL_ERROR` | 502 | 외부 API 오류 |
| `SYSTEM_003` | `INTERNAL_ERROR` | 500 | 내부 서버 오류 |
| `SYSTEM_004` | `SERVICE_UNAVAILABLE` | 503 | 서비스 이용 불가 |

---

## 3. 로그 표준

### 3.1 로그 레벨 기준

| HTTP Status | 로그 레벨 | 분류 | 설명 |
|-------------|----------|------|------|
| 2xx | `INFO` | 정상 | 요청 성공 |
| 400 | `WARN` | 비즈니스 | Validation 에러 |
| 401 | `WARN` | 비즈니스 | 인증 실패 |
| 403 | `WARN` | 비즈니스 | 권한 없음 |
| 404 | `WARN` | 비즈니스 | 리소스 없음 |
| 409 | `WARN` | 비즈니스 | 충돌 |
| 422 | `WARN` | 비즈니스 | 비즈니스 룰 위반 |
| 5xx | `ERROR` | 시스템 | 서버 오류 |

**기준**:
- `INFO`: 정상 처리
- `WARN`: 클라이언트 잘못 (비즈니스 예외)
- `ERROR`: 서버 잘못 (시스템 예외) - 알림 필요

### 3.2 정상 로그 구조 (INFO)

```json
{
  "@timestamp": "2024-12-21T10:30:00.123Z",
  "level": "INFO",
  "logger": "com.andromeda.api.AccessLog",
  "request_id": "abc123-def456",
  "event": "REQUEST_SUCCESS",
  "user_id": 1,
  "warehouse_id": 1,
  "path": "/api/v1/products",
  "method": "GET",
  "status": 200,
  "duration_ms": 45,
  "ip": "192.168.1.1",
  "user_agent": "Mozilla/5.0..."
}
```

### 3.3 비즈니스 에러 로그 구조 (WARN)

```json
{
  "@timestamp": "2024-12-21T10:30:00.123Z",
  "level": "WARN",
  "logger": "com.andromeda.api.ErrorLog",
  "request_id": "abc123-def456",
  "event": "BUSINESS_ERROR",
  "code": "AUTH_001",
  "type": "INVALID_CREDENTIALS",
  "message": "아이디 또는 비밀번호가 올바르지 않습니다.",
  "user_id": null,
  "warehouse_id": null,
  "path": "/api/v1/auth/login",
  "method": "POST",
  "status": 401,
  "duration_ms": 30,
  "ip": "192.168.1.1",
  "user_agent": "Mozilla/5.0..."
}
```

### 3.4 시스템 에러 로그 구조 (ERROR)

```json
{
  "@timestamp": "2024-12-21T10:30:00.123Z",
  "level": "ERROR",
  "logger": "com.andromeda.api.ErrorLog",
  "request_id": "abc123-def456",
  "event": "SYSTEM_ERROR",
  "code": "SYSTEM_001",
  "type": "DATABASE_ERROR",
  "message": "데이터베이스 연결에 실패했습니다.",
  "user_id": 1,
  "warehouse_id": 1,
  "path": "/api/v1/products",
  "method": "GET",
  "status": 500,
  "duration_ms": 5000,
  "ip": "192.168.1.1",
  "user_agent": "Mozilla/5.0...",
  "stack_trace": "java.sql.SQLException: Connection refused\n\tat com.andromeda..."
}
```

### 3.5 로그 필드 설명

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `@timestamp` | string | O | ISO 8601 형식 시각 |
| `level` | string | O | 로그 레벨 (INFO, WARN, ERROR) |
| `logger` | string | O | 로거 이름 |
| `request_id` | string | O | 요청 추적 ID (UUID) |
| `event` | string | O | 이벤트 유형 (REQUEST_SUCCESS, BUSINESS_ERROR, SYSTEM_ERROR) |
| `code` | string | △ | 에러 코드 (에러 시) |
| `type` | string | △ | 에러 타입 (에러 시) |
| `message` | string | △ | 에러 메시지 (에러 시) |
| `user_id` | number | △ | 사용자 ID (인증 후) |
| `warehouse_id` | number | △ | 창고 ID (선택 후) |
| `path` | string | O | 요청 경로 |
| `method` | string | O | HTTP 메서드 |
| `status` | number | O | HTTP 상태 코드 |
| `duration_ms` | number | O | 처리 시간 (밀리초) |
| `ip` | string | O | 클라이언트 IP |
| `user_agent` | string | X | 브라우저 정보 |
| `stack_trace` | string | △ | 스택 트레이스 (시스템 에러 시) |

### 3.6 민감 정보 처리

**마스킹 대상**:
- `password`: 로그에 절대 포함하지 않음
- `accessToken`, `refreshToken`: 앞 10자만 표시 (`eyJhbGciOi...`)
- `email`: 부분 마스킹 (`ho***@example.com`)
- `phone`: 부분 마스킹 (`010-****-5678`)

**Request Body 로깅**:
```json
{
  "request_body": {
    "username": "admin",
    "password": "[REDACTED]"
  }
}
```

---

## 4. Gradle 빌드 컨벤션

### 4.1 프로젝트 구조

```
andromeda/
├── gradle/
│   └── libs.versions.toml       # 의존성 버전 중앙 관리
├── gradle.properties            # 빌드 최적화 설정
├── settings.gradle.kts          # 모듈 정의, 저장소 중앙화
├── build.gradle.kts             # 루트 프로젝트 (최소 설정)
├── buildSrc/
│   ├── settings.gradle.kts      # Version Catalog 연동
│   ├── build.gradle.kts         # Convention Plugin 의존성
│   └── src/main/kotlin/
│       ├── andromeda.java-common.gradle.kts      # Java 공통 설정
│       ├── andromeda.spring-library.gradle.kts   # 라이브러리 모듈
│       └── andromeda.spring-boot-app.gradle.kts  # 애플리케이션 모듈
├── common/                      # 공통 모듈 (라이브러리)
├── api/                         # API 모듈 (애플리케이션)
└── batch/                       # Batch 모듈 (애플리케이션)
```

### 4.2 Convention Plugin 역할

| 플러그인 | 적용 대상 | 역할 |
|----------|----------|------|
| `andromeda.java-common` | 전체 모듈 | Java 21, Spotless, 공통 의존성, 테스트 설정 |
| `andromeda.spring-library` | common | 라이브러리 모듈 설정 (jar 생성) |
| `andromeda.spring-boot-app` | api, batch | 애플리케이션 모듈 설정 (bootJar 생성) |

**원칙**:
- 각 모듈의 `build.gradle.kts`는 **모듈 특화 의존성만** 선언
- 공통 설정은 Convention Plugin에서 관리

### 4.3 의존성 버전 관리

#### 버전 관리 주체

| 구분 | 예시 | 관리 주체 |
|------|------|----------|
| Spring 생태계 | spring-boot-starter-*, jackson, lombok, postgresql | **Spring Boot BOM** |
| 외부 라이브러리 | jjwt, querydsl, mapstruct | **libs.versions.toml** |
| Gradle 플러그인 | spring-boot, spotless | **libs.versions.toml** |

#### libs.versions.toml 구조

```toml
[versions]
# 플러그인 버전 (직접 관리)
spring-boot = "4.0.1"
spring-dependency-management = "1.1.7"
spotless = "8.1.0"

# BOM 미포함 라이브러리 (직접 관리)
jjwt = "0.12.3"

# BOM 포함 라이브러리는 버전 생략

[libraries]
# Spring Boot BOM
spring-boot-dependencies = { module = "org.springframework.boot:spring-boot-dependencies", version.ref = "spring-boot" }

# BOM 관리 (버전 생략)
spring-boot-starter-web = { module = "org.springframework.boot:spring-boot-starter-web" }
lombok = { module = "org.projectlombok:lombok" }
postgresql = { module = "org.postgresql:postgresql" }

# BOM 미포함 (버전 명시)
jjwt-api = { module = "io.jsonwebtoken:jjwt-api", version.ref = "jjwt" }

[plugins]
spring-boot = { id = "org.springframework.boot", version.ref = "spring-boot" }
spotless = { id = "com.diffplug.spotless", version.ref = "spotless" }
```

**원칙**:
- BOM에서 관리되는 라이브러리는 **버전 생략**
- BOM에 없는 라이브러리만 **버전 명시**
- [Spring Boot BOM 목록](https://docs.spring.io/spring-boot/appendix/dependency-versions/coordinates.html) 참조

### 4.4 빌드 최적화 설정

#### gradle.properties

```properties
# 빌드 성능
org.gradle.caching=true                    # 빌드 캐시 활성화
org.gradle.parallel=true                   # 병렬 빌드
org.gradle.configuration-cache=true        # Configuration Cache (Gradle 9+)

# JVM 설정
org.gradle.jvmargs=-Xmx2g -XX:+HeapDumpOnOutOfMemoryError

# 인코딩
systemProp.file.encoding=UTF-8
```

### 4.5 의존성 안정성 (Dependency Locking)

Dependency Locking을 사용하여 빌드 재현성을 보장합니다.

```kotlin
// andromeda.java-common.gradle.kts
dependencyLocking {
    lockAllConfigurations()
}
```

```bash
# 락 파일 생성/업데이트
./gradlew dependencies --write-locks

# 특정 라이브러리만 업데이트
./gradlew dependencies --update-locks org.springframework.boot:*
```

**락 파일 위치**: `{module}/gradle.lockfile`
**Git 관리**: ✅ 커밋 (빌드 재현성 100% 보장)

> **참고**: Dependency Locking 사용 시 `failOnDynamicVersions()`, `failOnChangingVersions()`는 불필요 (중복 기능, 충돌 발생)

### 4.6 코드 포맷터

#### Spotless + google-java-format

```kotlin
// andromeda.java-common.gradle.kts
spotless {
    java {
        googleJavaFormat()           # Google Java Style
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}
```

```bash
# 포맷 체크
./gradlew spotlessCheck

# 자동 포맷 적용
./gradlew spotlessApply
```

**원칙**: 커밋 전 `spotlessApply` 실행 (또는 pre-commit hook 설정)

### 4.7 테스트 설정

#### Test Fixtures (테스트 유틸 공유)

```kotlin
// common/build.gradle.kts
plugins {
    id("java-test-fixtures")
}
```

```
common/
├── src/main/java/           # 프로덕션 코드
├── src/test/java/           # 단위 테스트
└── src/testFixtures/java/   # 테스트 유틸 (다른 모듈에서 재사용)
    └── me/daejeong/andromeda/common/fixture/
        └── TestDataFactory.java
```

```kotlin
// api/build.gradle.kts
dependencies {
    testImplementation(testFixtures(project(":common")))
}
```

**용도**: 테스트용 Fixture, Builder, Factory 클래스 공유

### 4.8 모듈별 build.gradle.kts 예시

#### common (라이브러리)

```kotlin
plugins {
    id("andromeda.spring-library")
    `java-test-fixtures`
}

dependencies {
    // 모듈 특화 의존성만 선언
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.validation)
}
```

#### api (애플리케이션)

```kotlin
plugins {
    id("andromeda.spring-boot-app")
}

dependencies {
    // 모듈 특화 의존성만 선언
    implementation(project(":common"))
    testImplementation(testFixtures(project(":common")))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.security)

    // BOM 미포함 (버전 명시됨)
    implementation(libs.jjwt.api)
    runtimeOnly(libs.jjwt.impl)
    runtimeOnly(libs.jjwt.jackson)

    runtimeOnly(libs.postgresql)
}
```

> **참고**: bootJar/archiveFileName 설정 불필요 - Docker 배포 사용 (§4.10 참조)

### 4.9 주요 Gradle 명령어

| 명령어 | 설명 |
|--------|------|
| `./gradlew build` | 전체 빌드 |
| `./gradlew :api:bootRun` | API 서버 실행 |
| `./gradlew test` | 전체 테스트 |
| `./gradlew spotlessApply` | 코드 포맷 적용 |
| `./gradlew dependencies` | 의존성 트리 출력 |
| `./gradlew dependencies --write-locks` | 의존성 락 파일 생성 |
| `./gradlew dependencyUpdates` | 업데이트 가능한 의존성 확인 (플러그인 필요) |

### 4.10 Docker 배포

#### bootBuildImage 사용

Spring Boot Gradle 플러그인의 `bootBuildImage`를 사용하여 OCI 호환 Docker 이미지를 생성합니다.

```bash
# Docker 이미지 빌드
./gradlew :api:bootBuildImage

# 이미지 이름 지정
./gradlew :api:bootBuildImage --imageName=myregistry/andromeda-api:1.0.0
```

**장점**:
- Dockerfile 작성 불필요 (Buildpacks 자동 생성)
- 레이어 최적화 (의존성/애플리케이션 분리)
- 보안 패치 자동 적용 (기본 이미지)
- Cloud Native Buildpacks 표준 준수

#### 커스텀 설정 (선택)

```kotlin
// build.gradle.kts (필요시에만)
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootBuildImage>("bootBuildImage") {
    imageName.set("myregistry/andromeda-api")
    environment.set(mapOf(
        "BP_JVM_VERSION" to "21"
    ))
}
```

**원칙**:
- JAR 배포 대신 Docker 이미지 배포 사용
- `bootJar`/`archiveFileName` 별도 설정 불필요
- CI/CD에서 `bootBuildImage` → 레지스트리 푸시 → 배포

---

## 버전 정보
- 버전: 1.4
- 상태: Docker 배포 방식 추가
- 최종 수정: 2026-01-10
- 변경 이력:
  - v1.4: Docker 배포 방식 추가 (bootBuildImage), Dependency Locking 문서 정리
  - v1.3: Gradle 빌드 컨벤션 추가 (Convention Plugin, 의존성 관리, 빌드 최적화)
  - v1.2: 프론트엔드 에러 처리 계층 정리 (type → code → details → message)
  - v1.1: code/type 역할 분리, 공통 type 재사용 체계, 프론트엔드 처리 가이드 추가
  - v1.0: API Response 표준, 에러 코드 체계, 로그 표준 정의
