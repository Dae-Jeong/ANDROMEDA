---
name: test-validator
description: |
  테스트 커버리지 검증 및 문서화. 기획서 대비 테스트 커버리지를 확인합니다.
  사용 시점: /test-validate 명령 호출 시, /test-implement 완료 후
---

# Test Validator Skill

테스트 커버리지를 검증하고 문서화합니다.

## 사용법

```
/test-validate                        # 전체 검증
/test-validate {domain}               # 도메인별 검증
/test-validate --coverage             # 커버리지 리포트 포함
```

---

## 검증 항목

### 1. 요구사항 커버리지

```
┌─────────────────────────────────────────────────────────────┐
│  기획서 요구사항                                             │
│  ├─ 기능 요구사항 → 테스트 존재?                            │
│  ├─ 에러 케이스 → 테스트 존재?                              │
│  ├─ 비즈니스 규칙 → 테스트 존재?                            │
│  └─ 상태 전이 → 테스트 존재?                                │
└─────────────────────────────────────────────────────────────┘
```

### 2. 테스트 품질

```
┌─────────────────────────────────────────────────────────────┐
│  테스트 구조                                                 │
│  ├─ @Nested 클래스 구조?                                    │
│  ├─ @DisplayName 포함?                                      │
│  └─ Given-When-Then 주석?                                   │
└─────────────────────────────────────────────────────────────┘
```

### 3. 코드 커버리지

```
┌─────────────────────────────────────────────────────────────┐
│  커버리지 기준                                               │
│  ├─ Service Layer: 80% 이상                                 │
│  ├─ Repository Layer: 70% 이상                              │
│  └─ 전체: 80% 이상                                          │
└─────────────────────────────────────────────────────────────┘
```

---

## 검증 프로세스

### Phase 1: 테스트 구조 분석

```bash
# 테스트 파일 목록
find common/src/test -name "*{Domain}*Test.java"

# 테스트 클래스/메서드 추출
./gradlew :common:test --tests "*{Domain}*" --dry-run
```

**확인 사항:**
- [ ] 테스트 클래스가 Service 메서드별로 @Nested 분리?
- [ ] 모든 public 메서드에 테스트 존재?

### Phase 2: DisplayName 검증

**클래스 레벨:**
- [ ] `@DisplayName("{Domain}Service")` 형식

**Nested 클래스 레벨:**
- [ ] `@DisplayName("{method} 메서드는")` 형식

**메서드 레벨:**
- [ ] `@DisplayName("정상 입력이면 {결과}")` 형식
- [ ] `@DisplayName("{조건}면 예외가 발생한다")` 형식

### Phase 3: 커버리지 측정

```bash
# 커버리지 측정
./gradlew test jacocoTestReport

# HTML 리포트 확인
open common/build/reports/jacoco/test/html/index.html
```

### Phase 4: 누락 식별

**누락 시나리오 유형:**

| 유형 | 설명 | 예시 |
|------|------|------|
| Happy Path | 정상 케이스 | 생성 성공, 조회 성공 |
| Error Cases | 에러 케이스 | 중복, 없음, 권한 없음 |
| Edge Cases | 경계값 | 빈 입력, 최대값 |
| State Transitions | 상태 전이 | PENDING → CONFIRMED |
| Business Rules | 비즈니스 규칙 | 고유성, 참조 무결성 |

---

## 커버리지 기준

### 필수 커버리지 (80%+)

| 레이어 | 최소 | 목표 |
|--------|------|------|
| Service | 80% | 90% |
| Repository | 70% | 80% |
| Controller | 60% | 80% |

### 제외 대상

- `domain/` - JPA Entity (getter/setter)
- `dto/` - DTO 클래스
- `exception/` - 예외 클래스
- `config/` - 설정 클래스

---

## 출력 형식

```markdown
## 테스트 검증 리포트

### 대상
- 도메인: {domain}
- 테스트 파일: `common/src/test/java/.../service/{domain}/impl/{Domain}ServiceImplTest.java`

---

### 1. 요구사항 커버리지

**Service 메서드:**

| 메서드 | @Nested 클래스 | 테스트 수 | 상태 |
|--------|---------------|----------|------|
| create | Create | 3 | ✅ |
| getById | GetById | 2 | ✅ |
| getAll | GetAll | 2 | ✅ |
| update | Update | 3 | ✅ |
| delete | - | 0 | ❌ 누락 |

**비즈니스 규칙:**

| 규칙 | 테스트 | 상태 |
|------|--------|------|
| 코드 중복 불가 | duplicateCode_throwsException | ✅ |
| 삭제 시 참조 검증 | - | ❌ 누락 |

---

### 2. 테스트 품질

**@DisplayName 검증:**

| 항목 | 총 개수 | 포함 | 비율 |
|------|--------|------|------|
| @Nested 클래스 | 4 | 4 | 100% |
| 테스트 메서드 | 10 | 10 | 100% |

**Given-When-Then 검증:**

| 총 메서드 | GWT 포함 | 비율 |
|-----------|---------|------|
| 10 | 8 | 80% |

**개선 필요:**
- `getAll_returnsEmpty` - Given/When/Then 주석 누락

---

### 3. 코드 커버리지

```bash
./gradlew :common:test jacocoTestReport

-----------------------------------------------------------
Class                                  Lines    Branches
-----------------------------------------------------------
{Domain}ServiceImpl                    92%      85%
-----------------------------------------------------------
```

| 레이어 | 커버리지 | 기준 | 상태 |
|--------|---------|------|------|
| Service | 92% | 80% | ✅ |
| **전체** | **92%** | **80%** | ✅ |

---

### 4. 누락 항목

**필수 추가:**

1. **delete 메서드 테스트**
   - `delete_success`
   - `delete_notFound_throwsException`
   - `delete_hasReferences_throwsException`

**권장 추가:**

2. **GWT 주석 추가**
   - `getAll_returnsEmpty`

---

### 5. 요약

| 항목 | 상태 |
|------|------|
| 메서드 커버리지 | 4/5 (80%) ⚠️ |
| 비즈니스 규칙 | 1/2 (50%) ⚠️ |
| DisplayName 품질 | 100% ✅ |
| 코드 커버리지 | 92% ✅ |

**전체 상태:** ⚠️ 개선 필요

---

### 다음 단계

1. delete 메서드 테스트 추가
2. 참조 검증 테스트 추가
3. GWT 주석 보완

완료 후 `/test-validate` 재실행
```

---

## 개선 가이드

### GWT 주석 추가 예시

**Before:**
```java
@Test
@DisplayName("데이터 없으면 빈 목록 반환")
void getAll_returnsEmpty() {
    given({domain}Repository.findAll()).willReturn(Collections.emptyList());
    var result = {domain}Service.getAll();
    assertThat(result).isEmpty();
}
```

**After:**
```java
@Test
@DisplayName("데이터 없으면 빈 목록 반환")
void getAll_returnsEmpty() {
    // given
    given({domain}Repository.findAll()).willReturn(Collections.emptyList());

    // when
    var result = {domain}Service.getAll();

    // then
    assertThat(result).isEmpty();
}
```

---

## 관련 문서

- `docs/test.md` - 테스트 컨벤션
- `docs/e2e-test.md` - E2E 테스트 가이드
- `CLAUDE.md` - 프로젝트 가이드라인
