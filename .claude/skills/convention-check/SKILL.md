---
name: convention-check
description: |
  개발 중 Convention 준수 여부를 빠르게 체크합니다. code-review보다 가볍고 빠른 점검용입니다.
  사용 시점: /check 명령 호출 시, 코드 작성 중 빠른 점검 필요 시
---

# Convention Check Skill

개발 중 Convention 준수 여부를 빠르게 체크합니다.

## 사용법

```
/check                           # git diff 기반 변경 파일
/check {file.java}               # 특정 파일
/check {domain}                  # 도메인 전체
/check --type={type}             # 특정 유형만 (dto, service, controller, test)
```

---

## Quick Reference

### 1. 파일 위치 체크

```
✅ 올바른 위치
┌─────────────────────────────────────────────────────────────┐
│ api/                                                        │
│ ├── controller/{domain}/       → {Domain}Controller.java   │
│ ├── dto/request/{domain}/      → {Action}{Domain}Request   │
│ └── dto/response/{domain}/     → {Domain}Response          │
│                                                             │
│ common/                                                     │
│ ├── domain/{domain}/           → {Domain}.java (Entity)    │
│ ├── repository/{domain}/       → {Domain}Repository.java   │
│ ├── service/{domain}/          → {Domain}Service.java      │
│ ├── service/{domain}/impl/     → {Domain}ServiceImpl.java  │
│ └── service/dto/{domain}/      → {Action}{Domain}Command   │
│                                 → {Domain}Info              │
└─────────────────────────────────────────────────────────────┘

❌ 잘못된 위치
- api/dto/ 에 Command/Info DTO
- common/service/ 에 Request/Response DTO
- common/ 에 Controller
```

### 2. 네이밍 체크

| 유형 | 패턴 | 예시 |
|------|------|------|
| **API Request** | `{Action}{Domain}Request` | `CreateUserRequest`, `UpdateProductRequest` |
| **API Response** | `{Domain}Response` | `UserResponse`, `ProductDetailResponse` |
| **Service Command** | `{Action}{Domain}Command` | `CreateProductCommand`, `UpdateUserCommand` |
| **Service Info** | `{Domain}Info` | `ProductInfo`, `UserDetailInfo` |
| **Entity** | `{Domain}` | `User`, `Product`, `PurchaseOrder` |
| **Repository** | `{Domain}Repository` | `UserRepository`, `ProductRepository` |
| **Service** | `{Domain}Service` | `UserService`, `ProductService` |
| **ServiceImpl** | `{Domain}ServiceImpl` | `UserServiceImpl`, `ProductServiceImpl` |
| **Controller** | `{Domain}Controller` | `UserController`, `ProductController` |

### 3. Service 어노테이션 체크

```java
// ✅ 올바른 패턴
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)      // 클래스 레벨 (기본 읽기 전용)
public class ProductServiceImpl implements ProductService {

    @Override
    @Transactional                    // 변경 메서드만 쓰기 트랜잭션
    public ProductInfo create(CreateProductCommand command) { ... }

    @Override                         // 조회는 @Transactional 없음 (클래스 레벨 상속)
    public ProductInfo getById(Long id) { ... }
}

// ❌ 잘못된 패턴
@Service
public class ProductServiceImpl {     // @Transactional(readOnly=true) 누락

    @Transactional                    // 조회에 불필요한 @Transactional
    public ProductInfo getById(Long id) { ... }
}
```

### 4. Controller 파라미터 체크

```java
// ✅ 권장 (4개 이하)
@GetMapping
public ApiResponse<List<ProductResponse>> getProducts(
        @ModelAttribute ProductSearchCriteria criteria,   // 검색 조건
        @ModelAttribute CursorPageRequest page,           // 페이지네이션
        @Context RequestContext context) { ... }          // 인증 정보

// ⚠️ 주의 (5개 이상 - 리팩토링 검토)
@PatchMapping("/{parentId}/children/{childId}")
public ApiResponse<ChildResponse> updateChild(
        @PathVariable Long parentId,
        @PathVariable Long childId,
        @RequestBody @Valid UpdateChildRequest request,
        @Context RequestContext context,
        @RequestParam String extraParam) { ... }          // 5개 - 검토 필요
```

### 5. var 사용 체크

```java
// ✅ 사용 권장
var product = productRepository.save(entity);           // 생성자/메서드명으로 타입 명확
var command = CreateProductCommand.from(request);       // 메서드명이 타입 암시
var result = productService.getProduct(id);             // 스코프 작음

// ❌ 사용 지양
var flags = 0;                                          // 숫자 타입 모호
var list = new ArrayList<>();                           // List<Object>로 추론
var data = getData();                                   // 타입 불명확
```

### 6. 테스트 구조 체크

```java
// ✅ Unit Test
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService")                          // {Domain}Service
class ProductServiceImplTest {

    @Nested
    @DisplayName("create 메서드는")                      // {method} 메서드는
    class Create {
        @Test
        @DisplayName("정상 입력이면 제품을 생성한다")     // 정상 입력이면 {결과}
        void success() {
            // given
            // when
            // then
        }
    }
}

// ✅ E2E Test
@E2ETest
@DisplayName("구매/입고 E2E")                           // {시나리오} E2E
class PurchaseInboundE2ETest {

    @Nested
    @DisplayName("발주 → 입고 플로우")                   // {시나리오} 플로우
    class PurchaseToInboundFlow {
        @Test
        @DisplayName("발주 생성 → 승인 → 완료 시 재고가 증가한다")
        void fullFlow() {
            // given: 마스터 데이터
            // ========== 1단계: 발주 생성 ==========
            // ========== 2단계: 발주 승인 ==========
            // ========== 최종 검증 ==========
        }
    }
}
```

---

## 체크리스트

### DTO 체크

- [ ] Request/Response는 `api/dto/` 에 위치
- [ ] Command/Info는 `common/service/dto/` 에 위치
- [ ] 네이밍 패턴 준수 (`{Action}{Domain}Request`, `{Domain}Info`)
- [ ] `@Valid` 어노테이션 사용 (Controller에서)

### Service 체크

- [ ] Interface는 `common/service/{domain}/`
- [ ] Implementation은 `common/service/{domain}/impl/`
- [ ] `@Service`, `@RequiredArgsConstructor` 어노테이션
- [ ] 클래스 레벨 `@Transactional(readOnly = true)`
- [ ] 변경 메서드만 `@Transactional`
- [ ] Command 입력, Info 출력

### Controller 체크

- [ ] `api/controller/{domain}/` 에 위치
- [ ] 파라미터 4개 이하 권장
- [ ] `@Context RequestContext` 사용
- [ ] `ApiResponse<T>` 래핑
- [ ] 비즈니스 로직 없음 (Service 위임)

### Repository 체크

- [ ] `common/repository/{domain}/` 에 위치
- [ ] `JpaRepository<{Entity}, {IdType}>` 상속 (예: `JpaRepository<Product, Long>`)
- [ ] 커스텀 쿼리는 `@Query` 사용

### Entity 체크

- [ ] `common/domain/{domain}/` 에 위치
- [ ] `@Entity`, `@Table` 어노테이션
- [ ] `@Builder` 패턴 사용 권장
- [ ] Soft delete 사용 시 `deletedAt` 필드

### Test 체크

- [ ] Unit Test: `@ExtendWith(MockitoExtension.class)`
- [ ] E2E Test: `@E2ETest` 메타 어노테이션
- [ ] `@Nested` 클래스 구조
- [ ] `@DisplayName` 필수
- [ ] Given-When-Then 주석

---

## 빠른 진단

### 파일 하나 체크

```
/check ProductServiceImpl.java
```

**출력 예시:**
```markdown
## Convention Check: ProductServiceImpl.java

### 위치
✅ `common/service/product/impl/` - 올바른 위치

### 어노테이션
✅ @Service
✅ @RequiredArgsConstructor
✅ @Transactional(readOnly = true) - 클래스 레벨
⚠️ getById() - 조회 메서드에 @Transactional 있음 (불필요)

### 메서드 시그니처
✅ create(CreateProductCommand) → ProductInfo
✅ getById(Long) → ProductInfo
❌ update(UpdateProductRequest) - Request DTO 직접 사용 (Command 사용 필요)

### 요약
- ✅ Pass: 4
- ⚠️ Warning: 1
- ❌ Fail: 1
```

### 도메인 전체 체크

```
/check product
```

**출력 예시:**
```markdown
## Convention Check: product 도메인

### 파일 목록
| 파일 | 위치 | 네이밍 | 상태 |
|------|------|--------|------|
| Product.java | ✅ | ✅ | Pass |
| ProductRepository.java | ✅ | ✅ | Pass |
| ProductService.java | ✅ | ✅ | Pass |
| ProductServiceImpl.java | ✅ | ✅ | ⚠️ Warning |
| CreateProductCommand.java | ✅ | ✅ | Pass |
| ProductInfo.java | ✅ | ✅ | Pass |
| CreateProductRequest.java | ✅ | ✅ | Pass |
| ProductResponse.java | ✅ | ✅ | Pass |
| ProductController.java | ✅ | ✅ | Pass |
| ProductServiceImplTest.java | ✅ | ✅ | Pass |

### 이슈 요약
1. **ProductServiceImpl.java:45** - 조회 메서드에 불필요한 @Transactional

### 통계
- Total: 10 files
- ✅ Pass: 9
- ⚠️ Warning: 1
- ❌ Fail: 0
```

---

## 출력 형식

```markdown
## Convention Check Report

### 대상
- 범위: {file/domain/git diff}
- 파일 수: {N}

### 결과 요약
| 상태 | 개수 |
|------|------|
| ✅ Pass | {N} |
| ⚠️ Warning | {N} |
| ❌ Fail | {N} |

### 상세 이슈

#### ❌ Fail
1. **{file}:{line}** - {설명}
   - Convention: {위반 규칙}
   - 수정: {수정 방법}

#### ⚠️ Warning
1. **{file}:{line}** - {설명}
   - 권장: {권장 사항}

---

### 다음 단계
- ❌ Fail 항목 수정 후 `/check` 재실행
- 전체 리뷰 필요 시 `/review` 실행
```

---

## 관련 문서

- `CLAUDE.md` - 프로젝트 가이드라인
- `docs/convention.md` - 개발 컨벤션 상세
- `docs/test.md` - 테스트 컨벤션 (섹션 8: 패턴 체크리스트)
- `docs/e2e-test.md` - E2E 테스트 가이드
