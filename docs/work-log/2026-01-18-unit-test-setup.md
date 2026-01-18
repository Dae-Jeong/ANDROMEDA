# Unit Test 작성 작업 로그

**작업일**: 2026-01-18
**작업자**: Claude Opus 4.5

---

## 1. 작업 개요

핵심 비즈니스 도메인 5개에 대한 Mock Service Unit 테스트 작성

### 대상 도메인 (우선순위 순)
1. **inventory** - 재고 관리 (핵심)
2. **purchase** - 발주 관리
3. **sales** - 판매 주문 관리
4. **inbound** - 입고 관리
5. **outbound** - 출고 관리

---

## 2. 생성된 테스트 파일

### 2.1 inventory 도메인 (6개)

| 테스트 파일 | 대상 서비스 | 테스트 수 |
|------------|------------|----------|
| `MockInventoryServiceTest.java` | MockInventoryService | 10개 |
| `MockWarehouseServiceTest.java` | MockWarehouseService | 8개 |
| `MockLocationServiceTest.java` | MockLocationService | 9개 |
| `MockLotServiceTest.java` | MockLotService | 11개 |
| `MockStockLevelServiceTest.java` | MockStockLevelService | 10개 |
| `MockInventoryTransactionServiceTest.java` | MockInventoryTransactionService | 9개 |

### 2.2 purchase 도메인 (3개)

| 테스트 파일 | 대상 서비스 | 테스트 수 |
|------------|------------|----------|
| `MockPurchaseOrderServiceTest.java` | MockPurchaseOrderService | 16개 |
| `MockPurchaseOrderItemServiceTest.java` | MockPurchaseOrderItemService | 12개 |
| `MockPurchaseSuggestionServiceTest.java` | MockPurchaseSuggestionService | 12개 |

### 2.3 sales 도메인 (3개)

| 테스트 파일 | 대상 서비스 | 테스트 수 |
|------------|------------|----------|
| `MockSalesOrderServiceTest.java` | MockSalesOrderService | 15개 |
| `MockSalesOrderItemServiceTest.java` | MockSalesOrderItemService | 12개 |
| `MockSalesOrderAllocationServiceTest.java` | MockSalesOrderAllocationService | 8개 |

### 2.4 inbound 도메인 (2개)

| 테스트 파일 | 대상 서비스 | 테스트 수 |
|------------|------------|----------|
| `MockInboundReceiptServiceTest.java` | MockInboundReceiptService | 14개 |
| `MockInboundReceiptItemServiceTest.java` | MockInboundReceiptItemService | 15개 |

### 2.5 outbound 도메인 (4개)

| 테스트 파일 | 대상 서비스 | 테스트 수 |
|------------|------------|----------|
| `MockOutboundShipmentServiceTest.java` | MockOutboundShipmentService | 12개 |
| `MockOutboundShipmentItemServiceTest.java` | MockOutboundShipmentItemService | 8개 |
| `MockPickingTaskServiceTest.java` | MockPickingTaskService | 12개 |
| `MockPackingTaskServiceTest.java` | MockPackingTaskService | 10개 |

---

## 3. 테스트 파일 위치

```
api/src/test/java/me/daejeong/andromeda/api/mock/
├── inventory/
│   ├── MockInventoryServiceTest.java
│   ├── MockWarehouseServiceTest.java
│   ├── MockLocationServiceTest.java
│   ├── MockLotServiceTest.java
│   ├── MockStockLevelServiceTest.java
│   └── MockInventoryTransactionServiceTest.java
├── purchase/
│   ├── MockPurchaseOrderServiceTest.java
│   ├── MockPurchaseOrderItemServiceTest.java
│   └── MockPurchaseSuggestionServiceTest.java
├── sales/
│   ├── MockSalesOrderServiceTest.java
│   ├── MockSalesOrderItemServiceTest.java
│   └── MockSalesOrderAllocationServiceTest.java
├── inbound/
│   ├── MockInboundReceiptServiceTest.java
│   └── MockInboundReceiptItemServiceTest.java
└── outbound/
    ├── MockOutboundShipmentServiceTest.java
    ├── MockOutboundShipmentItemServiceTest.java
    ├── MockPickingTaskServiceTest.java
    └── MockPackingTaskServiceTest.java
```

---

## 4. 적용된 테스트 컨벤션

`docs/test.md` 기준 준수

### 4.1 네이밍
- 클래스: `Mock{Service}Test`
- 메서드: `@DisplayName`으로 한글 의도 표현

### 4.2 구조
```java
@DisplayName("MockInventoryService")
class MockInventoryServiceTest {

  private MockInventoryService inventoryService;
  private ServiceContext context;
  private PageRequest pageRequest;

  @BeforeEach
  void setUp() {
    inventoryService = new MockInventoryService();
    context = ServiceContext.of(1L, 1L);
    pageRequest = PageRequest.of(null, 20, null);
  }

  @Nested
  @DisplayName("getInventory 메서드는")
  class GetInventory {

    @Test
    @DisplayName("전체 재고 목록을 반환한다")
    void returnsAllInventory() {
      // given
      var condition = InventorySearchCondition.builder().build();

      // when
      List<InventoryInfo> result = inventoryService.getInventory(condition, pageRequest, context);

      // then
      assertThat(result).isNotEmpty();
    }
  }
}
```

### 4.3 라이브러리
- JUnit 5 (`@Test`, `@Nested`, `@DisplayName`, `@BeforeEach`)
- AssertJ (`assertThat`, `isEqualTo`, `isNotNull`, `isNull`, `isNotEmpty`)

---

## 5. 추가 수정 사항

### 5.1 testFixtures 수정

**문제**: `RequestContextFixture.java`가 api 모듈의 `RequestContext` 참조
- common 모듈의 testFixtures는 api 모듈을 의존할 수 없음

**해결**: `ServiceContextFixture.java`로 대체
```
common/src/testFixtures/java/.../fixture/
├── RequestContextFixture.java  (삭제)
└── ServiceContextFixture.java  (신규)
```

---

## 6. 테스트 실행

```bash
# 전체 Mock 서비스 테스트
./gradlew :api:test --tests "me.daejeong.andromeda.api.mock.*"

# 특정 도메인 테스트
./gradlew :api:test --tests "me.daejeong.andromeda.api.mock.inventory.*"
./gradlew :api:test --tests "me.daejeong.andromeda.api.mock.purchase.*"
./gradlew :api:test --tests "me.daejeong.andromeda.api.mock.sales.*"
./gradlew :api:test --tests "me.daejeong.andromeda.api.mock.inbound.*"
./gradlew :api:test --tests "me.daejeong.andromeda.api.mock.outbound.*"
```

---

## 7. 총계

| 항목 | 수량 |
|------|------|
| 테스트 파일 | 18개 |
| 테스트 케이스 | ~193개 |
| 대상 도메인 | 5개 |
| 대상 서비스 | 18개 |

---

## 8. TDD 테스트 시나리오 문서

비즈니스 로직 구현을 위한 TDD 시나리오 문서 작성 완료

### 8.1 시나리오 문서 위치

```
plans/test-scenarios/
├── inventory-scenarios.md  - 재고 관리 시나리오
├── purchase-scenarios.md   - 발주 관리 시나리오
├── sales-scenarios.md      - 판매 주문 시나리오
├── inbound-scenarios.md    - 입고 관리 시나리오
└── outbound-scenarios.md   - 출고 관리 시나리오
```

### 8.2 시나리오 문서 구조

각 도메인 시나리오 문서는 다음 구조로 작성됨:

```markdown
## {Service}Service

### {메서드명}

**의도**: 이 메서드가 무엇을 보장하는지

| 시나리오 | Given | When | Then |
|---------|-------|------|------|
| 성공 케이스 | 사전 조건 | 동작 | 예상 결과 |
| 예외 케이스 | 사전 조건 | 동작 | 예상 예외 |
```

### 8.3 주요 비즈니스 규칙

| 도메인 | 핵심 규칙 |
|--------|----------|
| inventory | 가용재고 = 총재고 - 예약재고, 음수 재고 불가 |
| purchase | DRAFT에서만 수정 가능, 입고 진행 중 취소 불가 |
| sales | 확정 후 수정 불가, 피킹 시작 후 취소 불가 |
| inbound | 검수 전까지만 수정 가능, 완료 시 재고 반영 |
| outbound | 피킹→패킹→발송 순서 필수, FIFO 피킹 |

---

## 9. 향후 작업

1. **TDD 진행**: 시나리오 문서 기반 테스트 작성 → 구현 → 리팩터링
2. **실제 Service 구현 시**: Mock 테스트를 참조하여 동일 시나리오 검증
3. **Integration Test 추가**: `@DataJpaTest`, `@WebMvcTest` 활용
4. **E2E Test 추가**: Testcontainers로 실제 DB 연동 테스트
