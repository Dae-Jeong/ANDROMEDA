# ANDROMEDA 재고 관리 시스템 명세서 v1

> **연관 문서**: [policy.md](./policy.md) - 운영 정책 (프로세스, 권한, 예외 처리)

## 문서 구성

- **spec.md (본 문서)**: 기능 중심 - 시스템이 무엇을 하는지 (What & How)
- **policy.md**: 정책 중심 - 어떻게 운영하는지 (When & Who & Exception)

## 도메인 개요

### Product Domain
- 계층형 카테고리 관리
- 다단위 변환 (버전 관리)
- 바코드 관리 (주/부)
- 제품 마스터 이력 추적

### Inventory Domain
- 3단계 수량 관리: `quantity`, `reserved_quantity`, `available_quantity`
- LOT 기반 추적 (필수)
- 로케이션 기반 재고 (창고 → 보관 위치)
- FIFO 구현
- 로케이션별 자동 발주

### Partner Domain
- 공급사 관리 (이력 추적)
- 고객 관리 (이력 추적)
- 거래 시점 스냅샷 보존

### User Domain
- 토큰 기반 인증 (Access Token 30분, Refresh Token 1일)
- 중복 로그인 금지 (`forceLogout` 옵션으로 기존 세션 강제 종료)
- 역할 기반 접근 제어 (RBAC)
- 계층형 권한 구조 (Hierarchical Permission)
- 부서 계층 구조
- 창고 기반 데이터 격리
- 포괄적 감사 추적

> **상세 정책**: [policy.md § 보안 정책](./policy.md) 참조

#### 권한 구조 (RBAC + Hierarchical Permission)

**구조**: Role이 Permission을 그룹으로 관리
```
Role ─── Permission 묶음
  │
User ─── Role (1개)
```

**Permission 형식**: 도메인별 액션 배열 (Hierarchical)
```json
{
  "permissions": {
    "user": ["READ", "CREATE", "UPDATE", "DELETE"],
    "product": ["READ", "CREATE"],
    "inventory": ["READ"]
  }
}
```

**와일드카드 지원**: 전체 액션 허용
```json
{
  "permissions": {
    "user": ["*"],
    "product": ["*"]
  }
}
```

**권한 체크 로직**:
```javascript
function can(permissions, domain, action) {
  const actions = permissions[domain];
  if (!actions) return false;
  return actions.includes('*') || actions.includes(action);
}
```

**도메인 목록**:

| 도메인 | 설명 |
|--------|------|
| `user` | 사용자 관리 |
| `department` | 부서 관리 |
| `role` | 역할 관리 |
| `product` | 제품 관리 |
| `category` | 카테고리 관리 |
| `unit` | 단위 관리 |
| `supplier` | 공급사 관리 |
| `customer` | 고객 관리 |
| `warehouse` | 창고 관리 |
| `location` | 로케이션 관리 |
| `lot` | LOT 관리 |
| `inventory` | 재고 관리 |
| `stockLevel` | 재고 수준 관리 |
| `purchaseOrder` | 발주 관리 |
| `inboundReceipt` | 입고 관리 |
| `salesOrder` | 판매 주문 관리 |
| `outboundShipment` | 출고 관리 |
| `pickingTask` | 피킹 작업 |
| `packingTask` | 패킹 작업 |
| `analytics` | 분석/대시보드 |
| `notification` | 알림 |

**액션 목록**:

| Phase | 액션 | 설명 |
|-------|------|------|
| Phase 1 | `READ` | 조회 |
| Phase 1 | `CREATE` | 생성 |
| Phase 1 | `UPDATE` | 수정 (APPROVE, REJECT 등 상태 변경 포함) |
| Phase 1 | `DELETE` | 삭제 |
| Phase 2 | `APPROVE` | 승인 (고도화 시 분리) |
| Phase 2 | `REJECT` | 반려 (고도화 시 분리) |
| Phase 2 | `CANCEL` | 취소 (고도화 시 분리) |

**창고 기반 데이터 격리**:
- 모든 API 요청은 `X-Warehouse-Id` 헤더 필수
- 사용자는 항상 1개 창고 컨텍스트에서만 작업
- 전체 창고 조회는 별도 어드민 시스템으로 분리

### Purchase & Inbound Domain
- 발주 생명주기: PENDING → APPROVED → 입고
- 입고 검수 및 품질 관리
- 수량 세분화: 발주/입고/양품/불량
- 입고 시 LOT 생성
- 발주 제안 배치 처리

### Sales & Outbound Domain
- 판매 주문 관리
- FIFO 기반 피킹 (LOT 추적)
- 다단계 프로세스: 피킹 → 패킹 → 출고
- 작업자 할당 (피커, 패커)
- 배송 추적

## 도메인 의존성 및 API 설계 순서

**목적**: API 설계 시 의존성 없는 기초 도메인부터 순차적으로 구축하여 ERD 중심 설계를 방지하고 비즈니스 로직 중심 API 설계 보장

**근거**: 상위 레벨은 하위 레벨에 의존하므로, 하위 레벨 API가 먼저 정의되어야 상위 레벨 API 설계 가능

### Level 0 - Foundation (독립 도메인)
**도메인**: User & Auth, Product, Partner

**특징**: 다른 도메인에 의존하지 않는 마스터 데이터 관리
- User & Auth: 인증/인가, 사용자 관리, 부서 계층
- Product: 제품 마스터, 카테고리, 단위 변환
- Partner: 공급사, 고객 마스터

### Level 1 - Core (재고 중심)
**도메인**: Inventory

**특징**: Product와 User에 의존
- LOT 관리, 로케이션 기반 재고, 3단계 수량 관리
- Stock Level (로케이션별 재고 수준)
- Inventory Transaction (거래 추적)

### Level 2 - Business Flow (거래 프로세스)
**도메인**: Purchase & Inbound, Sales & Outbound

**특징**: Inventory + Partner + Product에 의존
- Purchase & Inbound: 발주 → 입고 → 검수 → 재고 증가
- Sales & Outbound: 주문 → 피킹 → 패킹 → 출고 → 재고 감소

### Level 3 - Analytics (분석 및 지원)
**도메인**: Dashboard, Notification

**특징**: 모든 하위 도메인의 데이터를 활용
- Dashboard: 매출 분석, 재고 현황 대시보드
- Notification: 재고 부족, 승인 필요 등 알림

**API 설계 순서**: Level 0 → Level 1 → Level 2 → Level 3

## 비즈니스 룰

### 1. 재고 관리
- **기본 단위 저장**: 모든 재고 수량은 제품의 기본 단위로 저장
- **수량 공식**: `available_quantity = quantity - reserved_quantity`
- **업데이트 제약**: Inventory PK = `(product_id, location_id, lot_id)` - UPDATE/DELETE 시 3가지 조건 모두 필수
- **예약 흐름**: 피킹 시 예약 → 출고 시 차감

### 2. LOT 관리
- **필수**: 모든 재고는 LOT 필수 (`lot_id NOT NULL`)
- **LOT 출처**:
  - `VENDOR`: 공급사 제공 LOT 번호 (입고 검수 시 스캔)
  - `INTERNAL`: 시스템 생성 LOT 번호 (자체 생산)
- **생성 시점**: 입고 검수 시 실물 도착 후 LOT 생성
- **FIFO 정렬**: `ORDER BY lot.manufacture_date ASC, lot.id ASC`
- **추적성**: LOT 번호, 제조일, 유통기한 필수

### 3. 단위 변환
- **이중 기록**: 거래 시 사용 단위와 기본 수량 모두 기록
  - 거래 항목: `unit_snapshot` (사용 단위) + `quantity` (사용 단위 수량)
  - 재고: `base_quantity` (기본 단위로 환산된 수량)
  - 재고 거래: `unit_code` + `quantity` (사용) + `base_quantity` (기본)
  - 예: 입고 `23 BOX` → 재고 거래 (`23 BOX` + `460 EA`) → 재고 증가 `460 EA`
- **변환 계산**: 백엔드에서 자동 계산 (프론트엔드는 사용 단위만 전달)
  - `base_quantity = quantity × conversion_rate`
  - 변환 비율은 거래 생성 시점의 `product_unit` 테이블에서 조회
- **버전 관리**: 단위 변환 비율 변경 시 `product_unit_history`에 추적
- **스냅샷**: 거래 항목에 저장
  - 제품/파트너: `*_code_snapshot`, `*_name_snapshot`
  - 단위/가격: `unit_snapshot`, `unit_price_snapshot`
  - **변환 비율**: `conversion_rate_snapshot` (거래 시점의 단위 변환 비율)
- **변환 비율 변경 불변성**: 거래 생성 후 `product_unit.conversion_rate`가 변경되어도 기존 거래는 `conversion_rate_snapshot`으로 보존

**복수 LOT 할당 시 단위 처리**:

복수 LOT에서 출고 시 단위 분할 기준은 `unit_of_measure.allow_decimal` 필드로 판단:
- `allow_decimal = false`: BOX, PALLET 등 → 기본 단위(EA)로 변환하여 분할 기록
- `allow_decimal = true`: LITER, KG 등 → 원 단위 유지 가능 (소수점 허용)

예시 A: `5 BOX` (100 EA) 주문 시 재고 부족으로 2개 LOT에서 출고 (BOX: allow_decimal = false)
- 재고: LOT-101 (70 EA), LOT-102 (60 EA)
- FIFO 할당: LOT-101 전부(70 EA) + LOT-102 일부(30 EA)

| 테이블 | 기록 방식 | 이유 |
|--------|----------|------|
| `sales_order_item` | `unit_snapshot='BOX'`, `quantity=5` | 고객 주문 원본 유지 |
| `outbound_shipment_item` | LOT-101: `unit='EA'`, `quantity=70`<br>LOT-102: `unit='EA'`, `quantity=30` | LOT별 실제 출고량 (쪼갤 수 없는 단위는 기본 단위로) |
| `inventory_transaction` | LOT-101: `unit_code='EA'`, `quantity=70`, `base_quantity=70`<br>LOT-102: `unit_code='EA'`, `quantity=30`, `base_quantity=30` | 재고 거래 추적 (기본 단위) |
| `inventory` | LOT-101: `quantity -= 70`<br>LOT-102: `quantity -= 30` | 기본 단위로 차감 |

**근거**: 3.5 BOX, 1.5 BOX 같은 물리적으로 불가능한 기록 방지

예시 B: `10 LITER` 주문 시 2개 LOT에서 출고 (LITER: allow_decimal = true)
- 재고: LOT-201 (7.5 LITER), LOT-202 (5 LITER)
- FIFO 할당: LOT-201 전부(7.5 LITER) + LOT-202 일부(2.5 LITER)
- 기록: `outbound_shipment_item` - LOT-201 (`7.5 LITER`), LOT-202 (`2.5 LITER`)
- 소수점 허용 단위는 원 단위 유지 가능

### 4. 스냅샷 패턴
**목적**: 마스터 데이터 변경되어도 거래 시점 상태 보존

**거래 항목의 스냅샷 필드**:
- 제품: `product_code_snapshot`, `product_name_snapshot`
- 단위: `unit_snapshot`, `unit_price_snapshot`, `conversion_rate_snapshot`
- 파트너: `supplier_code_snapshot`, `supplier_name_snapshot` / `customer_code_snapshot`, `customer_name_snapshot`
- LOT: `lot_number_snapshot`
- 로케이션: `location_code_snapshot`

**적용 대상**:
- `purchase_order_item`, `inbound_receipt_item`
- `sales_order_item`, `outbound_shipment_item`
- `inventory_transaction`

### 5. History 패턴
**목적**: 마스터 데이터 변경 이력 추적

**History 테이블**:
- `product_history`, `product_unit_history`, `stock_level_history`
- `supplier_history`, `customer_history`

**시간 범위 추적**:
- `valid_from`, `valid_to`: 해당 버전이 유효한 기간
- `changed_by`: 변경한 사용자
- `change_reason`: 변경 사유

**조회 패턴**: 특정 시점 상태 조회
```sql
WHERE transaction_date BETWEEN history.valid_from AND COALESCE(history.valid_to, '9999-12-31')
```

### 6. Audit 추적
**기본 감사 필드** (모든 엔티티):
- `created_at`, `created_by`
- `updated_at`, `updated_by`

**워크플로 감사 필드**:
- `approved_at`, `approved_by` (발주서)
- `confirmed_at`, `confirmed_by` (판매 주문)
- `inspected_at`, `inspected_by` (입고 검수)
- `picked_at`, `packed_at`, `shipped_at` (출고)

**시스템 작업**: 자동 생성 거래는 `created_by = 0` 사용 (예: 자동 발주)

### 7. 로케이션 기반 발주
- **재고 수준 관리**: `stock_level`은 제품 × 로케이션별 관리
- **발주 트리거**: 로케이션별 `available_quantity <= reorder_point` 체크
- **독립 운영**: 각 창고는 독립적인 발주 로직 운영
- **발주 전략**: FIXED_QUANTITY, FIXED_PERIOD, EOQ, MIN_MAX
- **배치 처리**: 발주 제안을 스케줄별로 그룹화하여 검토

### 8. 재고 거래 추적
**완전한 추적성**: 모든 재고 이동은 `inventory_transaction`에 기록

**필수 필드**:
- 거래 유형: `IN` (입고) / `OUT` (출고) / `ADJUST` (조정) / `MOVE` (로케이션 이동)
- 수량: 사용 단위와 기본 수량 모두
- 참조: `reference_type` + `reference_id` (원천 문서 연결)
- LOT & 로케이션: FK (`lot_id`, `location_id`)와 스냅샷 (`lot_number_snapshot`, `location_code_snapshot`) 모두

**근거**: FK는 현재 데이터 조인용, 스냅샷은 LOT/로케이션 삭제 후에도 이력 정확성 유지

**거래 항목 간 연결**:

주문과 출고 간 추적성 확보를 위한 FK 관계

| 출고 테이블 | FK | 대상 테이블 | 목적 |
|-----------|-----|-----------|------|
| `outbound_shipment` | `sales_order_id` | `sales_order` | 어떤 주문의 출고인지 |
| `outbound_shipment_item` | `sales_order_item_id` | `sales_order_item` | 주문 품목과 출고 품목 매핑 |
| `outbound_shipment_item` | `lot_id` | `lot` | 어떤 LOT에서 출고했는지 |

**검증 쿼리** (주문 수량 = 출고 수량):
```sql
SELECT
  soi.id,
  soi.quantity * soi.conversion_rate_snapshot AS order_base_qty,
  SUM(osi.quantity) AS shipped_base_qty
FROM sales_order_item soi
LEFT JOIN outbound_shipment_item osi ON osi.sales_order_item_id = soi.id
GROUP BY soi.id
HAVING order_base_qty != COALESCE(shipped_base_qty, 0);
```

**입고도 동일 패턴**:
- `inbound_receipt.purchase_order_id` → `purchase_order`
- `inbound_receipt_item.purchase_order_item_id` → `purchase_order_item`
- `inbound_receipt_item.lot_id` → `lot`

### 9. 알림 시스템
**기능**: 재고 부족, 승인 필요, 검수 대기 등 주요 이벤트를 담당자에게 통지

**구현 방식**:
- 시스템 내 알림 기본 제공
- 인터페이스 기반으로 이메일, SMS 등 확장 가능
- 실시간 알림과 배치 알림 모두 지원

> **상세 정책**: [policy.md § 알림 정책](./policy.md) 참조 (발송 시점, 우선순위, 중복 정책 등)

### 10. 외부 시스템 연동
**기능**: 공급사, 배송사 등 외부 시스템 연동

**연동 대상**:
- 공급사 시스템: 자동 발주 전송
- 배송사 API: 배송 추적 연동

**구현 방식**:
- 인터페이스 기반: 실제 연동과 Mock 교체 가능
- 개발 단계에서는 Mock으로 시뮬레이션

> **상세 정책**: [policy.md § 외부 연동 정책](./policy.md) 참조 (재시도, 실패 처리 등)

## 설계 패턴 요약

| 패턴 | 목적 | 구현 |
|------|------|------|
| Snapshot | 거래 시점 데이터 보존 | 거래 항목의 `*_snapshot` 필드 |
| History | 마스터 데이터 변경 추적 | `*_history` 테이블 + `valid_from/to` |
| Audit | 누가 언제 무엇을 했는지 추적 | `created_by`, `*_at`, `*_by` 필드 |
| Optimistic Locking | 동시 업데이트 충돌 방지 | `version` 컬럼 + 업데이트 시 증가 |
| Three-tier Quantity | 예약 지원 | `quantity`, `reserved_quantity`, `available_quantity` |

## 핵심 제약사항

1. **재고 유일성**: `UNIQUE(product_id, location_id, lot_id)`
2. **LOT 필수**: inventory에서 `lot_id NOT NULL`
3. **로케이션 필수**: 모든 입출고 작업은 `location_id` 지정
4. **기본 단위 일관성**: 모든 재고는 `product.base_unit_code`로 저장
5. **FIFO 강제**: 피킹 로직은 `manufacture_date ASC`로 LOT 조회 필수
6. **창고 컨텍스트 필수**: 모든 API 요청은 `X-Warehouse-Id` 헤더 필수

## 버전 정보
- 버전: 1.1
- 상태: 초기 설계
- 최종 수정: 2025-01-10
- 변경 이력:
  - v1.1: RBAC + Hierarchical Permission 구조 추가, 창고 기반 데이터 격리 정책 추가, forceLogout 옵션 추가
  - v1.0: 단위 처리 논리 검증 완료 (allow_decimal 기준, conversion_rate_snapshot, 거래 항목 연결)
  - v1.0: 복수 LOT 할당 시 소수점 허용/불가 단위 분리
  - v1.0: 거래 항목 간 FK 관계 명시 (추적성 강화)
