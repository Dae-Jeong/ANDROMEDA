---
name: code-review
description: |
  ANDROMEDA 프로젝트의 Convention 준수 여부를 검토하고 수정 계획을 수립합니다.
  사용 시점: /review 명령 호출 시, PR 생성 전 코드 품질 검토 시, 새 도메인 구현 후 리뷰 요청 시
---

# Code Review Skill

## 사용법

```
/review                           # git diff 기반 변경 파일
/review path/to/file.java         # 특정 파일
/review {domain}                  # 도메인 전체
```

---

## 4단계 리뷰 프로세스

### Phase 1: 맥락 파악

- [ ] 변경 범위 확인 (**400줄 초과 시 분할 권장**)
- [ ] 관련 도메인 파악
- [ ] 기존 코드 패턴 확인
- [ ] 변경 목적 이해 (새 기능, 버그 수정, 리팩토링)

### Phase 2: 높은 수준 검토

**아키텍처 & 설계**
- [ ] DTO 분리 패턴 준수 (Request/Response, Command/Info)
- [ ] 패키지 구조 적절성
- [ ] 의존성 방향 (Controller → Service → Repository)

**모듈 경계**
- [ ] api 모듈: Controller, API DTO만
- [ ] common 모듈: Service, Domain, Repository, Service DTO
- [ ] 역방향 의존성 없음

### Phase 3: 줄 단위 검토

**Convention 위반**
- [ ] DTO 네이밍 (`Create{Domain}Request`, `{Domain}Info`)
- [ ] 메서드 네이밍 (CRUD 패턴)
- [ ] 패키지 위치

**Java 특화 패턴**
- [ ] `var` 사용 적절성 (타입 명확할 때만)
- [ ] `@Transactional` 위치 (Service Implementation)
- [ ] Builder 패턴 사용
- [ ] Optional 처리

**보안 & 성능**
- [ ] N+1 쿼리 문제
- [ ] 민감 데이터 노출
- [ ] 적절한 예외 처리

### Phase 4: 요약

- [ ] 심각도별 이슈 분류
- [ ] 수정 우선순위 결정
- [ ] 긍정적 피드백 포함

---

## 체크리스트

### 1. DTO 분리 패턴 (`CLAUDE.md`)

**API DTO (api 모듈)**
- [ ] Request: `{Action}{Domain}Request`
- [ ] Response: `{Domain}Response` 또는 `{Domain}{Detail}Response`

**Service DTO (common 모듈)**
- [ ] Command: `{Action}{Domain}Command`
- [ ] Info: `{Domain}Info` 또는 `{Domain}{Detail}Info`

**변환 메서드**
- [ ] Controller에서 Request → Command 변환
- [ ] Controller에서 Info → Response 변환
- [ ] Service에서 Entity ↔ Info 변환

### 2. 패키지 구조 (`CLAUDE.md`)

```
api/
├── controller/{domain}/          # REST Controllers
├── dto/request/{domain}/         # API Request DTO
└── dto/response/{domain}/        # API Response DTO

common/
├── domain/{domain}/              # JPA Entities
├── repository/{domain}/          # Spring Data JPA
├── service/{domain}/             # Service Interface & Impl
└── service/dto/{domain}/         # Service DTO (Command/Info)
```

### 3. Service 규칙

**Interface**
- [ ] common 모듈에 위치
- [ ] Service DTO 사용 (Command/Info)
- [ ] 비즈니스 로직 정의

**Implementation**
- [ ] `@Service` 어노테이션
- [ ] `@Transactional(readOnly = true)` 클래스 레벨
- [ ] `@Transactional` 변경 메서드에만
- [ ] `@RequiredArgsConstructor` 의존성 주입

### 4. Repository 규칙

- [ ] Spring Data JPA 인터페이스 상속
- [ ] 필요시 `@Query` 사용
- [ ] 메서드 네이밍 규칙 준수

### 5. 테스트 규칙 (`docs/test.md`)

- [ ] `@Nested` 클래스 구조
- [ ] `@DisplayName` 포함
- [ ] Given-When-Then 주석
- [ ] Fixture 사용 (testFixtures)

---

## 심각도 분류

| 레벨 | 의미 | 예시 |
|------|------|------|
| 🔴 **blocking** | 필수 수정, 머지 불가 | 컴파일 에러, 보안 취약점 |
| 🟡 **important** | 강력 권장 | Convention 위반, 네이밍 불일치 |
| 🟢 **nit** | 선택 사항 | 코드 스타일, 주석 |
| 💡 **suggestion** | 대안 제시 | 더 나은 방법 제안 |
| 🎉 **praise** | 칭찬 | 잘 작성된 코드 |

---

## 출력 형식

```markdown
## Code Review Report

### 맥락
- 대상: {파일/도메인}
- 변경 규모: {N}줄 (적정 / ⚠️ 분할 권장)
- 변경 유형: {새 기능 / 버그 수정 / 리팩토링}

### 요약
- 🔴 Blocking: {N}개
- 🟡 Important: {N}개
- 🟢 Nit: {N}개

---

### 🔴 Blocking Issues

#### [B-001] {제목}
- **파일**: `path:line`
- **문제**: {설명}
- **Convention**: {위반한 규칙} (`CLAUDE.md` 또는 `docs/test.md`)
- **해결방안**:
  ```java
  // Before
  ...
  // After
  ...
  ```

---

### 🟡 Important Issues

#### [I-001] {제목}
- **파일**: `path:line`
- **해결방안**: {설명}

---

### 🟢 Nits

#### [N-001] {제목}
- **파일**: `path:line`
- **제안**: {설명}

---

### 🎉 잘된 점
- {긍정적 피드백 1}
- {긍정적 피드백 2}

---

### 다음 단계
이슈 수정 후 `/review` 재실행
```

---

## 자주 발생하는 이슈

### 1. DTO 위치 오류

```java
// ❌ api 모듈에 Command DTO
api/dto/request/product/CreateProductCommand.java

// ✅ common 모듈에 Command DTO
common/service/dto/product/CreateProductCommand.java
```

### 2. 의존성 방향 위반

```java
// ❌ Service가 Request DTO 참조
public ProductInfo create(CreateProductRequest request) { }

// ✅ Service는 Command DTO만 참조
public ProductInfo create(CreateProductCommand command) { }
```

### 3. @Transactional 누락

```java
// ❌ 변경 메서드에 @Transactional 없음
public ProductInfo create(CreateProductCommand command) {
    return productRepository.save(...);
}

// ✅ 변경 메서드에 @Transactional
@Transactional
public ProductInfo create(CreateProductCommand command) {
    return productRepository.save(...);
}
```

### 4. var 남용

```java
// ❌ 타입이 불명확
var data = getData();

// ✅ 타입이 명확
var product = productRepository.save(entity);
var command = CreateProductCommand.from(request);
```

---

## 관련 문서

- `CLAUDE.md` - 프로젝트 가이드라인, DTO 규칙
- `docs/test.md` - 테스트 컨벤션
- `docs/e2e-test.md` - E2E 테스트 가이드
