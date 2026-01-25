# ANDROMEDA E2E 테스트 가이드

> Testcontainers 기반 E2E 테스트 구현 패턴

---

## 1. 의존성

```kotlin
// api/build.gradle.kts
dependencies {
    // Testcontainers (Spring Boot 3.1+ 공식 지원)
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")

    // REST API 테스트
    testImplementation("io.rest-assured:rest-assured")
}
```

---

## 2. 패키지 구조

```
api/src/test/java/me/daejeong/andromeda/api/
└── e2e/
    ├── config/
    │   ├── E2ETest.java                    # 메타 어노테이션
    │   └── TestcontainersConfig.java       # 컨테이너 설정
    ├── support/
    │   ├── TestDataManager.java            # 데이터 정리/초기화
    │   └── E2EFixture.java                 # E2E 전용 Fixture
    ├── purchase/
    │   └── PurchaseInboundE2ETest.java
    ├── sales/
    │   └── SalesOutboundE2ETest.java
    └── scenario/
        └── FullSupplyChainE2ETest.java
```

---

## 3. 인프라 설정

### 3.1 Testcontainers 설정

```java
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {

    @Bean
    @ServiceConnection
    static PostgreSQLContainer<?> postgresContainer() {
        return new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("andromeda_test")
            .withUsername("test")
            .withPassword("test")
            .withReuse(true);
    }
}
```

- `@ServiceConnection`: `spring.datasource.*` 자동 설정
- `static`: 싱글톤 (전체 테스트에서 1회만 시작)
- `withReuse(true)`: 로컬 개발 시 컨테이너 재사용

### 3.2 메타 어노테이션

```java
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfig.class)
@ActiveProfiles("test")
public @interface E2ETest {
}
```

### 3.3 application-test.yml

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: false
  flyway:
    enabled: false

logging:
  level:
    org.testcontainers: WARN
    com.github.dockerjava: WARN
```

---

## 4. 테스트 데이터 관리

### 4.1 TestDataManager

E2E 테스트는 `@Transactional` 롤백이 불가능하므로 직접 데이터를 관리합니다.

```java
@Component
public class TestDataManager {

    private final JdbcTemplate jdbcTemplate;

    public TestDataManager(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 트랜잭션 데이터 삭제 (FK 역순)
     */
    @Transactional
    public void cleanUp() {
        jdbcTemplate.execute("TRUNCATE TABLE inventory_transaction CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE outbound_shipment_item CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE outbound_shipment CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE packing_task CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE picking_task CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE sales_order_allocation CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE sales_order_item CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE sales_order CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE inbound_receipt_item CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE inbound_receipt CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE purchase_order_item CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE purchase_order CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE inventory CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE lot CASCADE");
    }
}
```

### 4.2 E2EFixture

E2E 테스트 전용 Fixture. 실제 DB에 저장하고 ID를 반환합니다.

```java
@Component
public class E2EFixture {

    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    // 생성자 생략

    /**
     * 기본 마스터 데이터 생성
     */
    @Transactional
    public MasterData createMasterData() {
        var warehouse = warehouseRepository.save(Warehouse.builder()
            .code("WH-001")
            .name("테스트 창고")
            .build());

        var product = productRepository.save(Product.builder()
            .code("PROD-001")
            .name("테스트 제품")
            .baseUnitCode("EA")
            .build());

        var supplier = supplierRepository.save(Supplier.builder()
            .code("SUP-001")
            .name("테스트 공급사")
            .build());

        var customer = customerRepository.save(Customer.builder()
            .code("CUS-001")
            .name("테스트 고객")
            .build());

        return new MasterData(warehouse, product, supplier, customer);
    }

    /**
     * 재고 생성 (LOT 포함)
     */
    @Transactional
    public Inventory createInventory(Product product, Warehouse warehouse, int quantity) {
        var lot = lotRepository.save(Lot.builder()
            .lotNumber("LOT-" + System.currentTimeMillis())
            .productId(product.getId())
            .manufactureDate(LocalDate.now().minusDays(30))
            .expiryDate(LocalDate.now().plusDays(180))
            .build());

        return inventoryRepository.save(Inventory.builder()
            .productId(product.getId())
            .warehouseId(warehouse.getId())
            .lotId(lot.getId())
            .quantity(quantity)
            .reservedQuantity(0)
            .build());
    }

    public record MasterData(
        Warehouse warehouse,
        Product product,
        Supplier supplier,
        Customer customer
    ) {}
}
```

---

## 5. 테스트 패턴

### 5.1 기본 구조

```java
@E2ETest
@DisplayName("구매/입고 E2E")
class PurchaseInboundE2ETest {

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
    @DisplayName("발주 → 입고 플로우")
    class PurchaseToInboundFlow {

        @Test
        @DisplayName("발주 생성 → 승인 → 입고 검수 → 완료 시 재고가 증가한다")
        void fullFlow() {
            // given
            var master = fixture.createMasterData();

            // when & then: 단계별 실행 및 검증
        }
    }
}
```

### 5.2 플로우 테스트 패턴

상태 전이가 있는 플로우는 단계별로 실행하고 검증합니다.

```java
@Test
@DisplayName("발주 → 승인 → 입고 → 완료 전체 플로우")
void purchaseInboundFullFlow() {
    // given: 마스터 데이터
    var master = fixture.createMasterData();
    var headers = authHeaders("PURCHASER", master.warehouse().getId());

    // ========== 1단계: 발주 생성 ==========
    var createRequest = new CreatePurchaseOrderRequest(
        master.supplier().getId(),
        List.of(new PurchaseOrderItemRequest(master.product().getId(), 100, 1000)),
        LocalDate.now().plusDays(7)
    );

    var createResponse = restTemplate.exchange(
        "/api/v1/purchase-orders",
        HttpMethod.POST,
        new HttpEntity<>(createRequest, headers),
        PurchaseOrderResponse.class
    );

    assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    var orderId = createResponse.getBody().getData().id();

    // 상태 검증: PENDING
    var order = purchaseOrderRepository.findById(orderId).orElseThrow();
    assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.PENDING);

    // ========== 2단계: 발주 승인 ==========
    var approveHeaders = authHeaders("MANAGER", master.warehouse().getId());

    var approveResponse = restTemplate.exchange(
        "/api/v1/purchase-orders/{id}/approve",
        HttpMethod.POST,
        new HttpEntity<>(approveHeaders),
        PurchaseOrderResponse.class,
        orderId
    );

    assertThat(approveResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

    // 상태 검증: APPROVED
    order = purchaseOrderRepository.findById(orderId).orElseThrow();
    assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.APPROVED);

    // ========== 3단계: 입고 등록 및 검수 ==========
    var inboundRequest = new CreateInboundReceiptRequest(
        orderId,
        List.of(new InboundReceiptItemRequest(
            master.product().getId(),
            "LOT-2024-001",
            LocalDate.now().minusDays(7),
            LocalDate.now().plusYears(1),
            100,  // acceptedQuantity
            0     // rejectedQuantity
        ))
    );

    var inboundResponse = restTemplate.exchange(
        "/api/v1/inbound-receipts",
        HttpMethod.POST,
        new HttpEntity<>(inboundRequest, headers),
        InboundReceiptResponse.class
    );

    var receiptId = inboundResponse.getBody().getData().id();

    // ========== 4단계: 입고 완료 ==========
    restTemplate.exchange(
        "/api/v1/inbound-receipts/{id}/complete",
        HttpMethod.POST,
        new HttpEntity<>(headers),
        InboundReceiptResponse.class,
        receiptId
    );

    // ========== 최종 검증 ==========
    // 1. 재고 증가
    var inventory = inventoryRepository.findByProductIdAndWarehouseId(
        master.product().getId(),
        master.warehouse().getId()
    ).orElseThrow();
    assertThat(inventory.getQuantity()).isEqualTo(100);

    // 2. LOT 생성
    var lot = lotRepository.findByLotNumber("LOT-2024-001").orElseThrow();
    assertThat(lot.getProductId()).isEqualTo(master.product().getId());

    // 3. 거래 이력
    var transactions = inventoryTransactionRepository
        .findByReferenceTypeAndReferenceId(ReferenceType.INBOUND_RECEIPT, receiptId);
    assertThat(transactions).hasSize(1);
    assertThat(transactions.get(0).getType()).isEqualTo(TransactionType.IN);

    // 4. 발주 상태
    order = purchaseOrderRepository.findById(orderId).orElseThrow();
    assertThat(order.getStatus()).isEqualTo(PurchaseOrderStatus.COMPLETED);
}
```

### 5.3 예외 시나리오 패턴

```java
@Test
@DisplayName("재고 부족 시 주문 확정이 거부된다")
void confirmOrder_insufficientStock_rejected() {
    // given: 재고 50개
    var master = fixture.createMasterData();
    fixture.createInventory(master.product(), master.warehouse(), 50);

    // 주문 생성 (100개)
    var orderId = createSalesOrder(master, 100);

    // when: 주문 확정 시도
    var response = restTemplate.exchange(
        "/api/v1/sales-orders/{id}/confirm",
        HttpMethod.POST,
        new HttpEntity<>(authHeaders("SALES", master.warehouse().getId())),
        ApiErrorResponse.class,
        orderId
    );

    // then: 422 + INSUFFICIENT
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    assertThat(response.getBody().getError().getType()).isEqualTo("INSUFFICIENT");

    // 주문 상태 PENDING 유지
    var order = salesOrderRepository.findById(orderId).orElseThrow();
    assertThat(order.getStatus()).isEqualTo(SalesOrderStatus.PENDING);
}
```

### 5.4 재고 검증 패턴

```java
/**
 * 재고 수량 검증 헬퍼
 */
void assertInventory(Long productId, Long warehouseId, int quantity, int reserved) {
    var inventory = inventoryRepository
        .findByProductIdAndWarehouseId(productId, warehouseId)
        .orElseThrow();

    assertThat(inventory.getQuantity()).isEqualTo(quantity);
    assertThat(inventory.getReservedQuantity()).isEqualTo(reserved);
    assertThat(inventory.getAvailableQuantity()).isEqualTo(quantity - reserved);
}

// 사용 예
assertInventory(productId, warehouseId, 100, 30);  // 총 100, 예약 30, 가용 70
```

### 5.5 인증 헤더 헬퍼

```java
private HttpHeaders authHeaders(String role, Long warehouseId) {
    var headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("Authorization", "Bearer " + generateToken(role));
    headers.set("X-Warehouse-Id", warehouseId.toString());
    return headers;
}

private String generateToken(String role) {
    // 테스트용 JWT 생성 (실제 JwtTokenProvider 사용)
    return jwtTokenProvider.createToken(testUserId, role);
}
```

---

## 6. 시나리오 목록

### 6.1 구매/입고 (`PurchaseInboundE2ETest`)

| 시나리오 | 검증 항목 |
|---------|----------|
| 발주 → 승인 → 입고 → 완료 | 상태 전이, 재고 증가, LOT 생성, 거래 이력 |
| 부분 입고 | 발주 RECEIVING 유지, 누적 입고 |
| 불량품 처리 | 양품만 재고 반영, 불량 기록 |
| 단위 변환 (BOX → EA) | 기본 단위로 재고 반영 |

### 6.2 판매/출고 (`SalesOutboundE2ETest`)

| 시나리오 | 검증 항목 |
|---------|----------|
| 주문 → 확정 → 피킹 → 패킹 → 출고 | 상태 전이, FIFO 할당, 재고 차감 |
| 재고 부족 주문 거부 | 예외 처리, 주문 상태 유지 |
| 주문 취소 (CONFIRMED) | 예약 해제, 가용 재고 복구 |
| 복수 LOT 할당 | FIFO 순서, 분할 할당 |

### 6.3 전체 순환 (`FullSupplyChainE2ETest`)

| 시나리오 | 검증 항목 |
|---------|----------|
| 입고 → 판매 → 출고 | 입고된 LOT가 출고에 할당, 전체 재고 일관성 |

---

## 7. 테스트 실행

```bash
# E2E 테스트만 실행
./gradlew :api:test --tests "*E2ETest"

# 특정 테스트
./gradlew :api:test --tests "PurchaseInboundE2ETest"

# 로컬 컨테이너 재사용 설정
echo "testcontainers.reuse.enable=true" >> ~/.testcontainers.properties
```

---

## 8. 트러블슈팅

| 문제 | 해결 |
|------|------|
| Docker 연결 실패 | `docker info` 확인, Docker Desktop/colima 실행 |
| 테스트 간 데이터 오염 | `@BeforeEach`에서 `testData.cleanUp()` 호출 |
| 컨테이너 시작 느림 | `withReuse(true)` + `~/.testcontainers.properties` 설정 |
| 포트 충돌 | `RANDOM_PORT` 사용 (Testcontainers 자동 할당) |

---

## 버전 정보

- 버전: 1.0
- 최종 수정: 2026-01-25
