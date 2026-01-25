---
name: test-designer
description: |
  TDD 방식으로 테스트 스켈레톤을 설계합니다. 기획 요구사항을 테스트 케이스로 변환합니다.
  사용 시점: /test-design 명령 호출 시, 새 도메인 구현 시작 시
---

# Test Designer Skill

기획 요구사항을 테스트 케이스로 변환하고 스켈레톤을 생성합니다.

## 사용법

```
/test-design                          # 전체 설계 가이드
/test-design {domain}                 # 도메인별 테스트 설계
/test-design {domain} --e2e           # E2E 테스트 설계
```

---

## 설계 프로세스

### Phase 1: 요구사항 분석

```
┌─────────────────────────────────────────────────────────────┐
│  docs/v{N}/spec.md                                          │
│  ├─ 도메인 개요                                              │
│  ├─ 비즈니스 규칙                                            │
│  └─ 상태 전이                                                │
└─────────────────────────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────────────────────────┐
│  docs/v{N}/api.md                                           │
│  ├─ 엔드포인트 목록                                          │
│  ├─ Request/Response 스펙                                   │
│  └─ 에러 코드                                                │
└─────────────────────────────────────────────────────────────┘
```

### Phase 2: 테스트 유형 결정

```
┌─────────────────────────────────────────────────────────────┐
│  Unit Test (Service)                                        │
│  ├─ 비즈니스 로직 검증                                       │
│  ├─ Mock Repository 사용                                    │
│  └─ 빠른 피드백                                              │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  E2E Test (전체 플로우)                                     │
│  ├─ HTTP 요청 → DB 저장 검증                                │
│  ├─ Testcontainers (PostgreSQL)                            │
│  └─ 시나리오 기반                                            │
└─────────────────────────────────────────────────────────────┘
```

---

## Unit Test 설계 패턴

### 파일 구조

```
common/src/test/java/.../common/service/{domain}/impl/
└── {Domain}ServiceImplTest.java
```

### 클래스 구조

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("{Domain}Service")
class {Domain}ServiceImplTest {

    @InjectMocks
    private {Domain}ServiceImpl {domain}Service;

    @Mock
    private {Domain}Repository {domain}Repository;

    // 추가 의존성 Mock

    @Nested
    @DisplayName("create 메서드는")
    class Create {

        @Test
        @DisplayName("정상 입력이면 {Domain}을 생성한다")
        void success() {
            // given
            // when
            // then
        }

        @Test
        @DisplayName("중복 코드면 예외가 발생한다")
        void duplicateCode_throwsException() {
            // given
            // when & then
        }
    }

    @Nested
    @DisplayName("getById 메서드는")
    class GetById {

        @Test
        @DisplayName("존재하는 ID면 {Domain}을 반환한다")
        void success() { }

        @Test
        @DisplayName("존재하지 않는 ID면 예외가 발생한다")
        void notFound_throwsException() { }
    }
}
```

### 테스트 메서드 Docstring

```java
@Test
@DisplayName("정상 입력이면 제품을 생성한다")
void success() {
    // given - 테스트 준비
    var command = ProductFixture.createCommand();
    given(productRepository.existsByCode(command.code())).willReturn(false);
    given(productRepository.save(any(Product.class))).willReturn(createProduct(1L, command));

    // when - 테스트 실행
    var result = productService.create(command);

    // then - 결과 검증
    assertThat(result.code()).isEqualTo(command.code());
    then(productRepository).should().save(any(Product.class));
}
```

---

## E2E Test 설계 패턴

### 파일 구조

```
api/src/test/java/.../api/e2e/
├── config/
│   ├── E2ETest.java
│   └── TestcontainersConfig.java
├── support/
│   ├── TestDataManager.java
│   └── E2EFixture.java
├── purchase/
│   └── PurchaseInboundE2ETest.java
├── sales/
│   └── SalesOutboundE2ETest.java
└── scenario/
    └── FullSupplyChainE2ETest.java
```

### 클래스 구조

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
            // given: 마스터 데이터
            var master = fixture.createMasterData();

            // ========== 1단계: 발주 생성 ==========
            // when & then

            // ========== 2단계: 발주 승인 ==========
            // when & then

            // ========== 3단계: 입고 등록 ==========
            // when & then

            // ========== 최종 검증 ==========
            // 재고, LOT, 거래이력, 발주상태
        }
    }
}
```

---

## 시나리오 추출 체크리스트

### 기본 CRUD

| 작업 | 정상 케이스 | 예외 케이스 |
|------|-----------|-----------|
| Create | 정상 생성 | 중복, 필수값 누락, 참조 없음 |
| Read | 단건 조회, 목록 조회 | 존재하지 않음 |
| Update | 정상 수정 | 존재하지 않음, 중복 |
| Delete | 정상 삭제 | 존재하지 않음, 참조 존재 |

### 상태 전이

| 시나리오 | 검증 항목 |
|---------|----------|
| 정상 전이 | 상태 변경, 후속 처리 |
| 불가 전이 | 예외 발생, 상태 유지 |
| 조건부 전이 | 조건 충족/미충족 |

### 비즈니스 규칙

| 규칙 | 테스트 케이스 |
|------|-------------|
| 재고 부족 | 주문 거부, 재고 유지 |
| FIFO 할당 | 오래된 LOT 먼저 할당 |
| 권한 검증 | 권한 있음/없음 |

---

## 출력 형식

```markdown
## 테스트 설계 리포트

### 대상
- 도메인: {domain}
- 문서: `docs/v{N}/spec.md`, `docs/v{N}/api.md`

---

### Unit Test 설계

**파일**: `common/src/test/java/.../service/{domain}/impl/{Domain}ServiceImplTest.java`

| 메서드 | 테스트 케이스 | 검증 항목 |
|--------|-------------|----------|
| create | 정상 생성 | 저장 호출, 반환값 |
| create | 중복 코드 예외 | BusinessException |
| getById | 정상 조회 | 반환값 |
| getById | 존재하지 않음 예외 | BusinessException |

---

### E2E Test 설계 (해당 시)

**파일**: `api/src/test/java/.../e2e/{domain}/{Domain}E2ETest.java`

| 시나리오 | 단계 | 검증 항목 |
|---------|------|----------|
| 전체 플로우 | 생성 → 승인 → 완료 | 상태 전이, DB 반영 |
| 예외 처리 | 재고 부족 | 에러 응답, 상태 유지 |

---

### Fixture 필요 항목

| Fixture 메서드 | 용도 |
|---------------|------|
| create{Domain}Command() | 생성 Command |
| create{Domain}(Long id) | Entity with ID |
| create{Domain}Info() | 조회 결과 Info |

---

### 다음 단계

`/test-implement` 명령으로 TDD 구현을 시작하세요.
```

---

## 관련 문서

- `docs/test.md` - 테스트 컨벤션
- `docs/e2e-test.md` - E2E 테스트 가이드
- `CLAUDE.md` - 프로젝트 가이드라인
