# ANDROMEDA 테스트 컨벤션

> 테스트 작성 시 참조하는 표준 가이드

---

## 1. 테스트 원칙

### 1.1 FIRST 원칙

- **F**ast: 빠르게 실행되어야 함
- **I**ndependent: 테스트 간 독립적, 순서 무관
- **R**epeatable: 반복 실행해도 동일 결과
- **S**elf-validating: 자동으로 성공/실패 판단
- **T**imely: 프로덕션 코드와 함께 작성

### 1.2 테스트 작성 원칙

**DO:**
- 하나의 테스트는 하나의 시나리오만 검증
- 테스트 메서드명 또는 `@DisplayName`으로 의도 명확히 표현
- Given-When-Then 구조 일관성 유지
- 경계값, 예외 케이스 테스트 포함

**DON'T:**
- 테스트 간 상태 공유 (static 변수 등)
- 실행 순서에 의존하는 테스트
- 외부 시스템에 의존하는 단위 테스트
- 하나의 테스트에서 너무 많은 것을 검증

---

## 2. 테스트 유형 분류

### 2.1 범위 시각화

```mermaid
flowchart TB
    subgraph E2E["E2E Test (*E2ETest)"]
        e2eFlow["HTTP 요청 → Controller → Service → Repository → 실제 DB\n(Testcontainers)"]
    end

    subgraph Integration["Integration Test (*IntegrationTest)"]
        webmvc["@WebMvcTest\nController ← Mock"]
        datajpa["@DataJpaTest\nRepository → H2"]
        springboot["@SpringBootTest\nService → Repository → DB"]
    end

    subgraph Unit["Unit Test (*Test)"]
        service["Service\n@Mock Repository\n(Spring 컨텍스트 X)"]
        domain["Domain/Entity\n순수 Java 로직"]
    end

    E2E ~~~ Integration ~~~ Unit

    style E2E fill:#4a2020,stroke:#ff6666,color:#ffffff
    style Integration fill:#4a4a20,stroke:#ffff66,color:#ffffff
    style Unit fill:#204a20,stroke:#66ff66,color:#ffffff
```

### 2.2 판단 기준

```mermaid
flowchart TD
    A[테스트 작성] --> B{Spring 컨텍스트 띄움?}
    B -->|No| C[Unit Test<br/>*Test]
    B -->|Yes| D{실제 외부 시스템 호출?}
    D -->|No - Mock/H2| E[Integration Test<br/>*IntegrationTest]
    D -->|Yes - 실제 DB| F[E2E Test<br/>*E2ETest]

    style C fill:#204a20,stroke:#66ff66,color:#ffffff
    style E fill:#4a4a20,stroke:#ffff66,color:#ffffff
    style F fill:#4a2020,stroke:#ff6666,color:#ffffff
```

### 2.3 유형별 정의

- **Unit (`*Test`)**: Spring 컨텍스트 X, Mock 사용, 빠름
- **Integration (`*IntegrationTest`)**: Spring 컨텍스트 O, H2/Mock, 중간
- **E2E (`*E2ETest`)**: Spring 컨텍스트 O, 실제 DB (Testcontainers), 느림

**테스트 비율**: Unit > Integration > E2E (단위 테스트가 가장 많아야 함)

### 2.4 모듈별 테스트 유형

**common 모듈:**
- Service → `UserServiceTest` (Unit), `UserServiceIntegrationTest` (Integration)
- Domain → `UserTest` (Unit)
- Repository → `UserRepositoryIntegrationTest` (Integration, DB 연동 필수)

**api 모듈:**
- Controller → `UserControllerIntegrationTest` (@WebMvcTest), `UserControllerE2ETest` (E2E)

**batch 모듈:**
- Job → `InventoryCheckJobIntegrationTest` (Integration)

---

## 3. 패키지 구조

**원칙**: 프로덕션 코드 구조를 그대로 미러링

```
# common 모듈
common/src/main/java/.../common/       common/src/test/java/.../common/
├── service/                           ├── service/
│   └── user/                          │   └── user/
│       └── UserService.java           │       ├── UserServiceTest.java            # Unit
│                                      │       └── UserServiceIntegrationTest.java # Integration (필요시)
├── domain/                            ├── domain/
│   └── user/                          │   └── user/
│       └── User.java                  │       └── UserTest.java                   # Unit
└── repository/                        └── repository/
    └── user/                              └── user/
        └── UserRepository.java                └── UserRepositoryIntegrationTest.java  # Integration

# api 모듈
api/src/main/java/.../api/             api/src/test/java/.../api/
└── controller/                        └── controller/
    └── user/                              └── user/
        └── UserController.java                ├── UserControllerIntegrationTest.java  # @WebMvcTest
                                               └── UserControllerE2ETest.java          # E2E (필요시)

# batch 모듈
batch/src/main/java/.../batch/         batch/src/test/java/.../batch/
└── job/                               └── job/
    └── inventory/                         └── inventory/
        └── InventoryCheckJob.java             └── InventoryCheckJobIntegrationTest.java
```

**장점**:
- IntelliJ `Ctrl + Shift + T`로 프로덕션 ↔ 테스트 즉시 이동
- 테스트 누락 여부 직관적 파악
- 패키지 구조 고민 불필요

---

## 4. 네이밍 컨벤션

### 4.1 테스트 클래스

- Unit: `{대상}Test` → `UserServiceTest`, `UserTest`
- Integration: `{대상}IntegrationTest` → `UserRepositoryIntegrationTest`
- E2E: `{대상}E2ETest` → `UserControllerE2ETest`

### 4.2 테스트 메서드

**패턴**: `@DisplayName` 활용 권장 (한글로 의도 명확히 표현)

```java
// 권장: @DisplayName 사용
@Test
@DisplayName("이메일이 중복되면 예외가 발생한다")
void duplicateEmail_throwsException() { }

// 대안: 메서드명으로 표현
@Test
void createUser_duplicateEmail_throwsException() { }
```

### 4.3 @Nested 활용

메서드별로 테스트를 그룹화할 때 사용:

```java
@DisplayName("UserService")
class UserServiceTest {

    @Nested
    @DisplayName("createUser 메서드는")
    class CreateUser {

        @Test
        @DisplayName("정상 입력이면 사용자를 생성한다")
        void success() { }

        @Test
        @DisplayName("이메일이 중복되면 예외가 발생한다")
        void duplicateEmail_throwsException() { }
    }

    @Nested
    @DisplayName("getUser 메서드는")
    class GetUser {

        @Test
        @DisplayName("존재하는 ID면 사용자를 반환한다")
        void success() { }

        @Test
        @DisplayName("존재하지 않는 ID면 예외가 발생한다")
        void notFound_throwsException() { }
    }
}
```

---

## 5. 테스트 라이브러리 스택

### 5.1 핵심 라이브러리

- **JUnit 6**: 테스트 프레임워크 - [docs.junit.org](https://docs.junit.org/6.1.0/user-guide/)
- **Mockito**: Mock 객체 생성 - [site.mockito.org](https://site.mockito.org/)
- **AssertJ**: Fluent Assertion - [assertj.github.io/doc](https://assertj.github.io/doc/)

> **JUnit 6 요구사항**: Java 17+, Kotlin 2.2+ (우리 프로젝트: Java 21 사용 중)

### 5.2 Spring 테스트 어노테이션

- `@ExtendWith(MockitoExtension.class)`: Mockito 활성화 (Unit)
- `@WebMvcTest`: Controller 슬라이스 (Integration)
- `@DataJpaTest`: Repository 슬라이스 (Integration)
- `@SpringBootTest`: 전체 컨텍스트 (Integration, E2E)

### 5.3 인프라 테스트

- **Testcontainers**: 실제 DB 컨테이너 - [testcontainers.com](https://testcontainers.com/)
- **H2**: 인메모리 DB

> **E2E 테스트 상세 가이드**: [e2e-test.md](./e2e-test.md) 참조

### 5.4 추가 라이브러리 (필요 시 도입)

아래 라이브러리들은 현재 미도입 상태이며, 해당 도메인 개발 시 도입을 검토한다.

- **WireMock**: 외부 API Mock 서버 (공급업체/배송 API 연동 시) - [wiremock.org](https://wiremock.org/)
- **Awaitility**: 비동기 로직 테스트 (WebSocket, SSE, 이벤트 처리 시) - [github.com/awaitility](https://github.com/awaitility/awaitility)
- **ArchUnit**: 아키텍처 규칙 검증 (모듈 간 의존성 강제 필요 시) - [archunit.org](https://www.archunit.org/)
- **Fixture Monkey**: 테스트 데이터 자동 생성 (Fixture 작성 비용 증가 시) - [naver.github.io/fixture-monkey](https://naver.github.io/fixture-monkey/)

---

## 6. 테스트 패턴

### 6.1 Given-When-Then (BDD 스타일)

모든 테스트는 Given-When-Then 구조를 따른다:

```java
@Test
@DisplayName("정상 입력이면 사용자를 생성한다")
void createUser_success() {
    // given - 테스트 준비
    CreateUserRequest request = new CreateUserRequest("john", "john@example.com");
    given(userRepository.existsByEmail(request.email())).willReturn(false);
    given(userRepository.save(any(User.class))).willReturn(createUser(1L, request));

    // when - 테스트 실행
    UserResponse result = userService.createUser(request);

    // then - 결과 검증
    assertThat(result.username()).isEqualTo("john");
    assertThat(result.email()).isEqualTo("john@example.com");
    then(userRepository).should().save(any(User.class));
}
```

### 6.2 단위 테스트 (Service)

```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Test
    @DisplayName("존재하지 않는 사용자 조회 시 예외가 발생한다")
    void getUser_notFound_throwsException() {
        // given
        Long userId = 1L;
        given(userRepository.findById(userId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.getUser(userId))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.USER_NOT_FOUND);
    }
}
```

### 6.3 Controller 테스트 (@WebMvcTest)

```java
@WebMvcTest(UserController.class)
class UserControllerIntegrationTest extends ControllerTestSupport {

    @MockitoBean
    private UserService userService;

    @Test
    @DisplayName("사용자 생성 성공")
    void createUser_success() throws Exception {
        // given
        CreateUserRequest request = new CreateUserRequest("john", "john@example.com");
        UserResponse response = new UserResponse(1L, "john", "john@example.com");
        given(userService.createUser(any())).willReturn(response);

        // when & then
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.username").value("john"));
    }

    @Test
    @DisplayName("필수 필드 누락 시 400 에러")
    void createUser_missingField_returns400() throws Exception {
        // given
        String invalidRequest = "{}";

        // when & then
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.type").value("VALIDATION_ERROR"));
    }
}
```

### 6.4 Repository 테스트 (@DataJpaTest)

```java
@DataJpaTest
class UserRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("이메일로 사용자 존재 여부를 확인한다")
    void existsByEmail() {
        // given
        User user = User.builder()
            .username("john")
            .email("john@example.com")
            .build();
        userRepository.save(user);

        // when
        boolean exists = userRepository.existsByEmail("john@example.com");

        // then
        assertThat(exists).isTrue();
    }
}
```

---

## 7. 테스트 지원 클래스

### 7.1 ControllerTestSupport

Controller 테스트의 공통 설정:

```java
// api/src/test/java/.../support/ControllerTestSupport.java
public abstract class ControllerTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;
}
```

### 7.2 IntegrationTestSupport

통합 테스트의 공통 설정:

```java
// common/src/test/java/.../support/IntegrationTestSupport.java
@SpringBootTest
@Transactional
public abstract class IntegrationTestSupport {

    @Autowired
    protected EntityManager em;

    protected void flushAndClear() {
        em.flush();
        em.clear();
    }
}
```

### 7.3 Test Fixtures

테스트 데이터 생성 유틸 (common 모듈의 testFixtures):

```java
// common/src/testFixtures/java/.../fixture/UserFixture.java
public class UserFixture {

    public static User createUser() {
        return createUser(1L, "testuser", "test@example.com");
    }

    public static User createUser(Long id, String username, String email) {
        return User.builder()
            .id(id)
            .username(username)
            .email(email)
            .build();
    }

    public static CreateUserRequest createUserRequest() {
        return new CreateUserRequest("testuser", "test@example.com");
    }
}
```

**사용법** (다른 모듈에서):
```kotlin
// api/build.gradle.kts
dependencies {
    testImplementation(testFixtures(project(":common")))
}
```

---

## 8. 테스트 패턴 체크리스트

Unit Test와 E2E Test 모두 동일한 컨벤션을 따르되, 테스트 특성에 맞게 적용합니다.

### 8.1 공통 체크리스트

| 항목 | Unit Test | E2E Test |
|------|-----------|----------|
| 클래스 `@DisplayName` | `"{Domain}Service"` | `"{Domain} E2E"` 또는 `"구매/입고 E2E"` |
| `@Nested` 클래스명 | PascalCase (`CreateUser`) | PascalCase (`PurchaseToInboundFlow`) |
| `@Nested` DisplayName | `"{method} 메서드는"` | `"{시나리오} 플로우"` |
| 메서드 DisplayName | `"정상 입력이면 {결과}"` | `"{단계} 시 {결과}"` |
| Given-When-Then | `// given`, `// when`, `// then` | `// given` + 단계 구분자 |

### 8.2 클래스 구조 패턴

**Unit Test:**
```java
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService")              // {Domain}Service
class ProductServiceTest {

    @Nested
    @DisplayName("create 메서드는")          // {method} 메서드는
    class Create {
        @Test
        @DisplayName("정상 입력이면 제품을 생성한다")  // 정상 입력이면 {결과}
        void success() { }

        @Test
        @DisplayName("중복 코드면 예외가 발생한다")    // {조건}면 예외가 발생한다
        void duplicateCode_throwsException() { }
    }
}
```

**E2E Test:**
```java
@E2ETest
@DisplayName("구매/입고 E2E")               // {도메인} E2E 또는 {시나리오} E2E
class PurchaseInboundE2ETest {

    @Nested
    @DisplayName("발주 → 입고 플로우")       // {시나리오} 플로우
    class PurchaseToInboundFlow {
        @Test
        @DisplayName("발주 생성 → 승인 → 완료 시 재고가 증가한다")  // {단계} 시 {결과}
        void fullFlow() { }

        @Test
        @DisplayName("부분 입고 시 발주가 RECEIVING 상태를 유지한다")
        void partialInbound_remainsReceiving() { }
    }
}
```

### 8.3 Given-When-Then 패턴

**Unit Test:**
```java
@Test
void success() {
    // given
    var command = ProductFixture.createCommand();
    given(productRepository.existsByCode(command.code())).willReturn(false);

    // when
    var result = productService.create(command);

    // then
    assertThat(result.code()).isEqualTo(command.code());
}
```

**E2E Test (단일 동작):**
```java
@Test
void createProduct_success() {
    // given
    var master = fixture.createMasterData();
    var request = new CreateProductRequest("PROD-001", "테스트");

    // when
    var response = restTemplate.postForEntity("/api/v1/products", request, ProductResponse.class);

    // then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody().getData().code()).isEqualTo("PROD-001");
}
```

**E2E Test (플로우 테스트):**
```java
@Test
void purchaseInboundFullFlow() {
    // given: 마스터 데이터
    var master = fixture.createMasterData();

    // ========== 1단계: 발주 생성 ==========
    var createRequest = new CreatePurchaseOrderRequest(...);
    var createResponse = restTemplate.postForEntity(...);
    assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    var orderId = createResponse.getBody().getData().id();

    // 상태 검증
    assertThat(purchaseOrderRepository.findById(orderId).orElseThrow().getStatus())
        .isEqualTo(PurchaseOrderStatus.PENDING);

    // ========== 2단계: 발주 승인 ==========
    var approveResponse = restTemplate.postForEntity(...);
    assertThat(approveResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

    // 상태 검증
    assertThat(purchaseOrderRepository.findById(orderId).orElseThrow().getStatus())
        .isEqualTo(PurchaseOrderStatus.APPROVED);

    // ========== 최종 검증 ==========
    assertInventory(master.product().getId(), master.warehouse().getId(), 100, 0);
}
```

### 8.4 Fixture 사용 패턴

**Unit Test (testFixtures 모듈):**
```java
// common/src/testFixtures/java/.../fixture/ProductFixture.java
public class ProductFixture {
    public static CreateProductCommand createCommand() {
        return new CreateProductCommand("PROD-001", "테스트");
    }

    public static Product createProduct(Long id, CreateProductCommand command) {
        return Product.builder()
            .id(id)
            .code(command.code())
            .name(command.name())
            .build();
    }
}

// 테스트에서 사용
var command = ProductFixture.createCommand();
given(productRepository.save(any())).willReturn(ProductFixture.createProduct(1L, command));
```

**E2E Test (E2EFixture 컴포넌트):**
```java
// api/src/test/java/.../e2e/support/E2EFixture.java
@Component
public class E2EFixture {
    @Transactional
    public MasterData createMasterData() {
        // 실제 DB 저장
        var warehouse = warehouseRepository.save(Warehouse.builder()...);
        var product = productRepository.save(Product.builder()...);
        return new MasterData(warehouse, product, ...);
    }
}

// 테스트에서 사용
var master = fixture.createMasterData();
var request = new CreatePurchaseOrderRequest(master.supplier().getId(), ...);
```

### 8.5 검증 헬퍼 패턴

**Unit Test:**
```java
// 직접 검증
assertThat(result.code()).isEqualTo(command.code());
assertThatThrownBy(() -> service.create(command))
    .isInstanceOf(BusinessException.class)
    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DUPLICATE_CODE);
```

**E2E Test:**
```java
// 검증 헬퍼 메서드 사용
void assertInventory(Long productId, Long warehouseId, int quantity, int reserved) {
    var inventory = inventoryRepository
        .findByProductIdAndWarehouseId(productId, warehouseId)
        .orElseThrow();
    assertThat(inventory.getQuantity()).isEqualTo(quantity);
    assertThat(inventory.getReservedQuantity()).isEqualTo(reserved);
}

// 사용
assertInventory(productId, warehouseId, 100, 30);
```

### 8.6 체크리스트 요약

**작성 전 확인:**
- [ ] 테스트 유형에 맞는 클래스 어노테이션 사용
- [ ] `@DisplayName` 패턴 준수
- [ ] `@Nested` 클래스 구조화

**작성 중 확인:**
- [ ] Given-When-Then 주석 포함
- [ ] E2E 플로우 테스트는 단계 구분자 사용 (`// ========== N단계 ==========`)
- [ ] 적절한 Fixture 사용 (Unit: static 메서드, E2E: 컴포넌트)

**작성 후 확인:**
- [ ] 한 테스트에서 하나의 시나리오만 검증
- [ ] DisplayName만으로 테스트 의도 파악 가능
- [ ] 검증 헬퍼 메서드로 가독성 향상 (E2E)

---

## 9. 테스트 실행

```bash
# 전체 테스트
./gradlew test

# 특정 모듈 테스트
./gradlew :api:test
./gradlew :common:test

# 특정 테스트 클래스
./gradlew test --tests "UserServiceTest"

# 특정 테스트 메서드
./gradlew test --tests "UserServiceTest.createUser_success"

# E2E 테스트만
./gradlew :api:test --tests "*E2ETest"

# 테스트 리포트 생성
./gradlew test jacocoTestReport
```
