---
name: test-implementer
description: |
  TDD 방식으로 테스트와 구현을 진행합니다. RED-GREEN-REFACTOR 사이클을 따릅니다.
  사용 시점: /test-implement 명령 호출 시, /test-design 완료 후
---

# Test Implementer Skill

RED-GREEN-REFACTOR 사이클로 테스트와 구현을 진행합니다.

## 사용법

```
/test-implement                       # 설계된 테스트 구현
/test-implement {domain}              # 도메인 전체
/test-implement {domain} --e2e        # E2E 테스트 구현
```

---

## TDD 사이클

### RED → GREEN → REFACTOR

```
┌─────────────────────────────────────────────────────────────┐
│  🔴 RED: 테스트 실패 확인                                    │
│  ├─ 테스트 코드 작성                                         │
│  ├─ 테스트 실행 → 실패 확인                                  │
│  └─ 실패 이유가 "구현 없음"인지 확인                          │
└─────────────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────────────┐
│  🟢 GREEN: 최소 구현으로 통과                                │
│  ├─ 테스트를 통과시킬 최소한의 코드                          │
│  ├─ 빠르게 동작하는 코드 우선                                │
│  └─ 완벽함보다 동작이 먼저                                   │
└─────────────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────────────┐
│  🔄 REFACTOR: 코드 개선                                      │
│  ├─ 중복 제거                                                │
│  ├─ 명확한 네이밍                                            │
│  ├─ Convention 준수                                          │
│  └─ 테스트는 계속 통과 상태 유지                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 구현 순서

### ANDROMEDA 레이어 순서

```
1. Entity (필요시)
   └── common/src/main/java/.../common/domain/{domain}/{Domain}.java

2. Repository
   └── common/src/main/java/.../common/repository/{domain}/{Domain}Repository.java

3. Service DTO
   └── common/src/main/java/.../common/service/dto/{domain}/
       ├── Create{Domain}Command.java
       └── {Domain}Info.java

4. Service Interface
   └── common/src/main/java/.../common/service/{domain}/{Domain}Service.java

5. Service Implementation
   └── common/src/main/java/.../common/service/{domain}/impl/{Domain}ServiceImpl.java

6. API DTO
   └── api/src/main/java/.../api/dto/
       ├── request/{domain}/Create{Domain}Request.java
       └── response/{domain}/{Domain}Response.java

7. Controller
   └── api/src/main/java/.../api/controller/{domain}/{Domain}Controller.java
```

---

## Unit Test 구현

### 1. 테스트 파일 생성

```java
// common/src/test/java/.../common/service/{domain}/impl/{Domain}ServiceImplTest.java

@ExtendWith(MockitoExtension.class)
@DisplayName("{Domain}Service")
class {Domain}ServiceImplTest {

    @InjectMocks
    private {Domain}ServiceImpl {domain}Service;

    @Mock
    private {Domain}Repository {domain}Repository;

    @Nested
    @DisplayName("create 메서드는")
    class Create {

        @Test
        @DisplayName("정상 입력이면 {Domain}을 생성한다")
        void success() {
            // given
            var command = {Domain}Fixture.createCommand();
            given({domain}Repository.existsByCode(command.code())).willReturn(false);
            given({domain}Repository.save(any({Domain}.class)))
                .willReturn({Domain}Fixture.create{Domain}(1L, command));

            // when
            var result = {domain}Service.create(command);

            // then
            assertThat(result.code()).isEqualTo(command.code());
            then({domain}Repository).should().save(any({Domain}.class));
        }

        @Test
        @DisplayName("중복 코드면 예외가 발생한다")
        void duplicateCode_throwsException() {
            // given
            var command = {Domain}Fixture.createCommand();
            given({domain}Repository.existsByCode(command.code())).willReturn(true);

            // when & then
            assertThatThrownBy(() -> {domain}Service.create(command))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.{DOMAIN}_DUPLICATE_CODE);
        }
    }
}
```

### 2. 테스트 실행 (RED)

```bash
# 특정 테스트 실행
./gradlew :common:test --tests "*{Domain}ServiceImplTest"

# 실패 확인 - 구현이 없으므로 실패해야 함
```

### 3. 최소 구현 (GREEN)

```java
// Service Implementation
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class {Domain}ServiceImpl implements {Domain}Service {

    private final {Domain}Repository {domain}Repository;

    @Override
    @Transactional
    public {Domain}Info create(Create{Domain}Command command) {
        if ({domain}Repository.existsByCode(command.code())) {
            throw new BusinessException(ErrorCode.{DOMAIN}_DUPLICATE_CODE);
        }

        var {domain} = {Domain}.builder()
            .code(command.code())
            .name(command.name())
            .build();

        var saved = {domain}Repository.save({domain});
        return {Domain}Info.from(saved);
    }
}
```

### 4. 테스트 재실행

```bash
./gradlew :common:test --tests "*{Domain}ServiceImplTest"

# 통과 확인
```

### 5. 리팩토링 (REFACTOR)

- 중복 제거
- Convention 적용
- 타입 힌트/Javadoc 추가

```bash
# 리팩토링 후 테스트 통과 확인
./gradlew :common:test --tests "*{Domain}ServiceImplTest"
```

---

## E2E Test 구현

### 1. 테스트 파일 생성

```java
// api/src/test/java/.../api/e2e/{domain}/{Domain}E2ETest.java

@E2ETest
@DisplayName("{Domain} E2E")
class {Domain}E2ETest {

    @Autowired
    TestRestTemplate restTemplate;

    @Autowired
    TestDataManager testData;

    @Autowired
    E2EFixture fixture;

    @LocalServerPort
    int port;

    @BeforeEach
    void setUp() {
        testData.cleanUp();
    }

    @Nested
    @DisplayName("생성 플로우")
    class CreateFlow {

        @Test
        @DisplayName("정상 입력이면 {Domain}을 생성한다")
        void success() {
            // given
            var master = fixture.createMasterData();
            var request = new Create{Domain}Request(
                "CODE-001",
                "테스트"
            );

            // when
            var response = restTemplate.postForEntity(
                "/api/v1/{domains}",
                request,
                {Domain}Response.class
            );

            // then
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().getData().code()).isEqualTo("CODE-001");

            // DB 검증
            var saved = {domain}Repository.findByCode("CODE-001").orElseThrow();
            assertThat(saved.getName()).isEqualTo("테스트");
        }
    }
}
```

### 2. 플로우 테스트 패턴

```java
@Test
@DisplayName("발주 → 승인 → 입고 → 완료 전체 플로우")
void purchaseInboundFullFlow() {
    // given: 마스터 데이터
    var master = fixture.createMasterData();

    // ========== 1단계: 발주 생성 ==========
    var createRequest = new CreatePurchaseOrderRequest(...);
    var createResponse = restTemplate.postForEntity(
        "/api/v1/purchase-orders",
        createRequest,
        PurchaseOrderResponse.class
    );
    assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    var orderId = createResponse.getBody().getData().id();

    // 상태 검증: PENDING
    var order = purchaseOrderRepository.findById(orderId).orElseThrow();
    assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.PENDING);

    // ========== 2단계: 발주 승인 ==========
    var approveResponse = restTemplate.postForEntity(
        "/api/v1/purchase-orders/{id}/approve",
        null,
        PurchaseOrderResponse.class,
        orderId
    );
    assertThat(approveResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

    // 상태 검증: APPROVED
    order = purchaseOrderRepository.findById(orderId).orElseThrow();
    assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.APPROVED);

    // ========== 3단계: 입고 등록 ==========
    // ...

    // ========== 최종 검증 ==========
    // 재고, LOT, 거래이력
}
```

---

## Fixture 패턴

### Unit Test Fixture (testFixtures)

```java
// common/src/testFixtures/java/.../common/fixture/{Domain}Fixture.java

public class {Domain}Fixture {

    public static Create{Domain}Command createCommand() {
        return createCommand("CODE-001", "테스트");
    }

    public static Create{Domain}Command createCommand(String code, String name) {
        return new Create{Domain}Command(code, name);
    }

    public static {Domain} create{Domain}(Long id, Create{Domain}Command command) {
        return {Domain}.builder()
            .id(id)
            .code(command.code())
            .name(command.name())
            .build();
    }

    public static {Domain}Info create{Domain}Info() {
        return new {Domain}Info(1L, "CODE-001", "테스트");
    }
}
```

### E2E Test Fixture

```java
// api/src/test/java/.../api/e2e/support/E2EFixture.java

@Component
public class E2EFixture {

    @Transactional
    public MasterData createMasterData() {
        var warehouse = warehouseRepository.save(Warehouse.builder()
            .code("WH-001")
            .name("테스트 창고")
            .build());

        var product = productRepository.save(Product.builder()
            .code("PROD-001")
            .name("테스트 제품")
            .build());

        return new MasterData(warehouse, product, ...);
    }

    public record MasterData(
        Warehouse warehouse,
        Product product,
        // ...
    ) {}
}
```

---

## 테스트 명령어

### 기본 실행

```bash
# 전체 테스트
./gradlew test

# 모듈별 테스트
./gradlew :common:test
./gradlew :api:test

# 특정 클래스
./gradlew :common:test --tests "*{Domain}ServiceImplTest"

# 특정 메서드
./gradlew :common:test --tests "*{Domain}ServiceImplTest.create*"

# E2E 테스트만
./gradlew :api:test --tests "*E2ETest"
```

---

## 체크리스트

### RED 단계

- [ ] 테스트 파일 생성/수정
- [ ] `@Nested` 클래스 구조 구성
- [ ] `@DisplayName` 작성
- [ ] Given-When-Then 코드 작성
- [ ] 테스트 실행 → 실패 확인

### GREEN 단계

- [ ] 최소 구현 (Entity → Repository → Service)
- [ ] 테스트 실행 → 통과 확인

### REFACTOR 단계

- [ ] Convention 준수 (DTO 분리, 네이밍)
- [ ] 중복 제거
- [ ] Javadoc 추가
- [ ] 테스트 여전히 통과

---

## 출력 형식

```markdown
## TDD 구현 리포트

### 사이클 요약

| 시나리오 | RED | GREEN | REFACTOR |
|----------|-----|-------|----------|
| 정상 생성 | 실패 확인 | 통과 | 정리 |
| 중복 거부 | 실패 확인 | 통과 | 정리 |

### 생성/수정 파일

**테스트:**
- `common/src/test/java/.../service/{domain}/impl/{Domain}ServiceImplTest.java`
- `common/src/testFixtures/java/.../fixture/{Domain}Fixture.java`

**구현:**
- `common/src/main/java/.../domain/{domain}/{Domain}.java`
- `common/src/main/java/.../repository/{domain}/{Domain}Repository.java`
- `common/src/main/java/.../service/{domain}/{Domain}Service.java`
- `common/src/main/java/.../service/{domain}/impl/{Domain}ServiceImpl.java`

### 테스트 결과

```bash
./gradlew :common:test --tests "*{Domain}ServiceImplTest"

BUILD SUCCESSFUL
X tests completed
```

---

### 다음 단계

`/test-validate` 명령으로 커버리지를 검증하세요.
```

---

## 패턴 체크리스트

> 상세 체크리스트는 `docs/test.md` 섹션 8 참조

### 작성 전 확인
- [ ] 테스트 유형에 맞는 클래스 어노테이션 사용
- [ ] `@DisplayName` 패턴 준수
- [ ] `@Nested` 클래스 구조화

### 작성 중 확인
- [ ] Given-When-Then 주석 포함
- [ ] E2E 플로우 테스트는 단계 구분자 사용 (`// ========== N단계 ==========`)
- [ ] 적절한 Fixture 사용 (Unit: static 메서드, E2E: 컴포넌트)

### 작성 후 확인
- [ ] 한 테스트에서 하나의 시나리오만 검증
- [ ] DisplayName만으로 테스트 의도 파악 가능
- [ ] 검증 헬퍼 메서드로 가독성 향상 (E2E)

---

## 관련 문서

- `docs/test.md` - 테스트 컨벤션 (섹션 8: 패턴 체크리스트)
- `docs/e2e-test.md` - E2E 테스트 가이드
- `CLAUDE.md` - 프로젝트 가이드라인
