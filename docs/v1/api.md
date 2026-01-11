# ANDROMEDA REST API 설계 v1

> **연관 문서**: [spec.md](./spec.md), [policy.md](./policy.md), [convention.md](../convention.md)

## 문서 목적

- **대상**: 백엔드 개발자, 프론트엔드 개발자
- **범위**: REST API 엔드포인트 설계 (High Level)
- **특징**: ERD 기반이 아닌 비즈니스 로직 중심 API 설계

## API 공통 정책

> **상세 정책**: [policy.md § 15. API 공통 정책](./policy.md) 참조
> **Response/에러/로그 표준**: [convention.md](../convention.md) 참조

- **스타일**: REST API (HTTP + JSON)
- **페이지네이션**: Cursor 기반 (무한 스크롤)
- **인증**: JWT (Access Token 30분, Refresh Token 1일)
- **창고 컨텍스트**: `X-Warehouse-Id` 헤더 필수 (인증 API 제외)
- **검색**: LIKE 검색 (추후 Elasticsearch 마이그레이션)
- **정렬**: 최대 3개 필드 복합 정렬
- **필터링**: 최대 10개 필터 조합
- **Rate Limiting**: 역할 기반 (ADMIN: 10000/h, USER: 1000/h, GUEST: 100/h)

### 창고 컨텍스트 헤더

모든 API 요청에 `X-Warehouse-Id` 헤더 필수 (예외: 인증 API)

```
GET /api/v1/inventory HTTP/1.1
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
X-Warehouse-Id: 1
```

**예외 (헤더 불필요)**:
- `/api/v1/auth/*` - 인증 관련 API

**에러 응답**:
- 헤더 없음: `400 Bad Request`
- 권한 없는 창고: `403 Forbidden`

### HTTP 메서드 컨벤션

> **참고**: 업계 표준 (GitHub API, Google Cloud API, Stripe API, Azure API)을 따름

#### PATCH - 부분 수정 (Partial Update)
리소스의 일부 필드만 수정할 때 사용. 가장 일반적인 수정 작업.

**사용 사례**:
- 사용자 정보 수정: `PATCH /api/v1/users/{userId}`
- 제품 정보 수정: `PATCH /api/v1/products/{productId}`
- 주문 수정: `PATCH /api/v1/sales-orders/{soId}` (PENDING 상태만)
- 입고 품목 수정: `PATCH /api/v1/inbound-receipts/{receiptId}/items/{itemId}`

**특징**:
- Request Body에 변경할 필드만 포함
- 명시하지 않은 필드는 변경되지 않음
- 멱등성(idempotent): 동일 요청 반복 시 동일 결과

**예시**:
```json
PATCH /api/v1/users/123
{
  "email": "newemail@example.com",
  "phone": "010-1234-5678"
}
```

#### PUT - 전체 교체 (Full Replacement)
리소스 전체를 교체하거나, 컬렉션을 통째로 교체할 때 사용.

**사용 사례**:
- 역할 권한 전체 교체: `PUT /api/v1/roles/{roleId}/permissions`
- 알림 설정 전체 교체: `PUT /api/v1/notification-settings`

**특징**:
- Request Body에 리소스 전체 또는 컬렉션 전체 포함
- 기존 데이터를 완전히 대체
- 멱등성(idempotent): 동일 요청 반복 시 동일 결과

**예시**:
```json
PUT /api/v1/roles/5/permissions
{
  "permissions": ["USER_READ", "USER_CREATE", "PRODUCT_READ"]
}
```

#### POST - 생성 및 액션 (Create & Actions)
리소스 생성, 상태 변경, 특정 액션 실행 시 사용.

**사용 사례 1: 리소스 생성**
- 사용자 생성: `POST /api/v1/users`
- 제품 생성: `POST /api/v1/products`
- 주문 생성: `POST /api/v1/sales-orders`

**사용 사례 2: 상태 변경 및 액션**
- 주문 확정: `POST /api/v1/sales-orders/{soId}/confirm`
- 발주 승인: `POST /api/v1/purchase-orders/{poId}/approve`
- 피커 할당: `POST /api/v1/picking-tasks/{taskId}/assign`
- 주 바코드 설정: `POST /api/v1/products/{productId}/barcodes/{barcodeId}/set-primary`
- 전체 알림 읽음: `POST /api/v1/notifications/read-all`
- 입고 검수: `POST /api/v1/inbound-receipts/{receiptId}/inspect`
- 출고 처리: `POST /api/v1/outbound-shipments/{shipmentId}/ship`

**특징**:
- 비멱등성(non-idempotent): 동일 요청 반복 시 다른 결과 가능 (생성의 경우)
- 멱등성(idempotent): 액션의 경우 설계에 따라 멱등성 보장 가능
- 서버가 리소스 식별자(ID) 생성 (생성의 경우)

**예시**:
```json
POST /api/v1/sales-orders/123/confirm
{
  "confirmed_by": 456,
  "notes": "재고 확인 완료"
}
```

#### GET - 조회 (Read)
리소스 조회, 목록 조회 시 사용.

**사용 사례**:
- 목록 조회: `GET /api/v1/products`
- 상세 조회: `GET /api/v1/products/{productId}`
- 필터링 조회: `GET /api/v1/inventory?location_id=1&product_id=5`

#### DELETE - 삭제 (Delete)
리소스 삭제 시 사용 (대부분 soft delete).

**사용 사례**:
- 사용자 삭제: `DELETE /api/v1/users/{userId}`
- 제품 삭제: `DELETE /api/v1/products/{productId}`
- 알림 삭제: `DELETE /api/v1/notifications/{notificationId}`

### 단위 변환 처리

> **상세**: [spec.md § 3. 단위 변환](./spec.md), [policy.md § 1.2, 1.3](./policy.md)

**Request**:
- 프론트엔드: 사용 단위만 전달 (예: `unit: "BOX"`, `quantity: 5`)
- `conversion_rate`는 전달하지 않음

**Backend 처리**:
- `product_unit` 테이블에서 변환 비율 조회
- `base_quantity = quantity × conversion_rate` 자동 계산
- 거래 항목에 스냅샷 저장: `unit_snapshot`, `conversion_rate_snapshot`, `quantity`

**Response**:
- 거래 항목 조회 시 `unit_snapshot`, `quantity`, `base_quantity`, `conversion_rate_snapshot` 모두 반환
- 클라이언트가 표시 단위 선택 가능

**복수 LOT 할당**:
- 출고 시 복수 LOT에서 할당될 경우 `unit_of_measure.allow_decimal` 기준 판단
- `allow_decimal = false` (BOX, PALLET): `outbound_shipment_item`에 EA 단위로 분할 기록
- `allow_decimal = true` (LITER, KG): 원 단위 유지 가능

## API 설계 순서

Level 0 → Level 1 → Level 2 → Level 3 (의존성 순서)

> **근거**: [spec.md § 도메인 의존성 및 API 설계 순서](./spec.md) 참조

---

## Level 0 - Foundation

### 1. User & Auth Domain

**목적**: 사용자 인증/인가, 사용자 관리, 부서 계층 관리

#### 1.1 Authentication

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| POST | `/api/v1/auth/login` | 로그인 (Access + Refresh Token 발급) | Public |
| POST | `/api/v1/auth/logout` | 로그아웃 (토큰 무효화) | Authenticated |
| POST | `/api/v1/auth/refresh` | Access Token 갱신 | Refresh Token |
| GET | `/api/v1/auth/me` | 현재 로그인 사용자 정보 조회 | Authenticated |

##### POST /api/v1/auth/login

**Request**:
```json
{
  "username": "admin",
  "password": "password123",
  "forceLogout": false
}
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `username` | string | O | 사용자 아이디 |
| `password` | string | O | 비밀번호 |
| `forceLogout` | boolean | X | 기존 세션 강제 종료 여부 (기본값: false) |

**Response (200 OK)**:
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "expiresIn": 1800
  }
}
```

**Response (409 Conflict)** - 기존 세션 존재 시:
```json
{
  "success": false,
  "error": {
    "code": "AUTH_004",
    "type": "SESSION_EXISTS",
    "message": "다른 기기에서 로그인 중입니다. 기존 세션을 종료하고 로그인하시겠습니까?"
  }
}
```

**Response (401 Unauthorized)** - 인증 실패:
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

##### GET /api/v1/auth/me

**Response (200 OK)**:
```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "admin",
    "name": "홍길동",
    "email": "admin@example.com",
    "phone": "010-1234-5678",
    "role": {
      "id": 1,
      "name": "ADMIN",
      "description": "시스템 관리자",
      "permissions": {
        "user": ["*"],
        "product": ["*"],
        "inventory": ["READ", "UPDATE"],
        "purchaseOrder": ["READ", "CREATE", "UPDATE"]
      }
    },
    "department": {
      "id": 1,
      "name": "경영지원팀"
    },
    "warehouses": [
      {
        "id": 1,
        "code": "WH-SEOUL",
        "name": "서울 물류센터"
      },
      {
        "id": 2,
        "code": "WH-BUSAN",
        "name": "부산 물류센터"
      }
    ],
    "lastLoginAt": "2024-12-21T10:30:00Z"
  }
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| `id` | number | 사용자 ID |
| `username` | string | 사용자 아이디 |
| `name` | string | 사용자 이름 |
| `email` | string | 이메일 |
| `phone` | string | 전화번호 |
| `role` | object | 역할 정보 (permissions 포함) |
| `role.permissions` | object | 도메인별 권한 배열 (Hierarchical) |
| `department` | object | 소속 부서 |
| `warehouses` | array | 접근 가능한 창고 목록 |
| `lastLoginAt` | string | 마지막 로그인 시각 (ISO 8601) |

**권한 체크 (프론트엔드)**:
```javascript
function can(permissions, domain, action) {
  const actions = permissions[domain];
  if (!actions) return false;
  return actions.includes('*') || actions.includes(action);
}

// 사용 예시
if (can(user.role.permissions, 'purchaseOrder', 'UPDATE')) {
  // 발주 수정 버튼 표시
}
```

#### 1.2 Users

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/users` | 사용자 목록 조회 (cursor, filter, sort) | USER_READ |
| GET | `/api/v1/users/{userId}` | 사용자 상세 조회 | USER_READ |
| POST | `/api/v1/users` | 사용자 생성 | USER_CREATE |
| PATCH | `/api/v1/users/{userId}` | 사용자 수정 (부분 수정) | USER_UPDATE |
| DELETE | `/api/v1/users/{userId}` | 사용자 삭제 (soft delete) | USER_DELETE |
| PATCH | `/api/v1/users/{userId}/password` | 비밀번호 변경 | USER_UPDATE or SELF |
| PATCH | `/api/v1/users/{userId}/role` | 역할 변경 | ADMIN |
| GET | `/api/v1/users/{userId}/audit-logs` | 사용자 활동 이력 조회 | ADMIN |

#### 1.3 Departments

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/departments` | 부서 목록 조회 (계층 구조) | DEPT_READ |
| GET | `/api/v1/departments/{deptId}` | 부서 상세 조회 | DEPT_READ |
| POST | `/api/v1/departments` | 부서 생성 | DEPT_CREATE |
| PATCH | `/api/v1/departments/{deptId}` | 부서 수정 (부분 수정) | DEPT_UPDATE |
| DELETE | `/api/v1/departments/{deptId}` | 부서 삭제 | DEPT_DELETE |
| GET | `/api/v1/departments/{deptId}/children` | 하위 부서 조회 | DEPT_READ |
| GET | `/api/v1/departments/{deptId}/users` | 부서 소속 사용자 조회 | DEPT_READ |

#### 1.4 Roles & Permissions

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/roles` | 역할 목록 조회 | ROLE_READ |
| GET | `/api/v1/roles/{roleId}` | 역할 상세 조회 | ROLE_READ |
| POST | `/api/v1/roles` | 역할 생성 | ROLE_CREATE |
| PATCH | `/api/v1/roles/{roleId}` | 역할 수정 (부분 수정) | ROLE_UPDATE |
| DELETE | `/api/v1/roles/{roleId}` | 역할 삭제 | ROLE_DELETE |
| GET | `/api/v1/roles/{roleId}/permissions` | 역할별 권한 조회 | ROLE_READ |
| PUT | `/api/v1/roles/{roleId}/permissions` | 역할별 권한 전체 교체 | ROLE_UPDATE |
| GET | `/api/v1/permissions` | 전체 권한 목록 조회 | ROLE_READ |

---

### 2. Product Domain

**목적**: 제품 마스터 관리, 카테고리 계층, 단위 변환, 바코드 관리

#### 2.1 Products

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/products` | 제품 목록 조회 (cursor, filter, sort, search) | PRODUCT_READ |
| GET | `/api/v1/products/{productId}` | 제품 상세 조회 | PRODUCT_READ |
| POST | `/api/v1/products` | 제품 생성 | PRODUCT_CREATE |
| PATCH | `/api/v1/products/{productId}` | 제품 수정 (부분 수정, history 생성) | PRODUCT_UPDATE |
| DELETE | `/api/v1/products/{productId}` | 제품 삭제 (soft delete) | PRODUCT_DELETE |
| GET | `/api/v1/products/{productId}/history` | 제품 변경 이력 조회 | PRODUCT_READ |
| GET | `/api/v1/products/search` | 제품 검색 (바코드, 이름, 코드) | PRODUCT_READ |
| GET | `/api/v1/products/{productId}/inventory-summary` | 제품별 재고 요약 (전체 로케이션) | PRODUCT_READ |

#### 2.2 Categories

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/categories` | 카테고리 목록 조회 (계층 구조) | CATEGORY_READ |
| GET | `/api/v1/categories/{categoryId}` | 카테고리 상세 조회 | CATEGORY_READ |
| POST | `/api/v1/categories` | 카테고리 생성 | CATEGORY_CREATE |
| PATCH | `/api/v1/categories/{categoryId}` | 카테고리 수정 (부분 수정) | CATEGORY_UPDATE |
| DELETE | `/api/v1/categories/{categoryId}` | 카테고리 삭제 | CATEGORY_DELETE |
| GET | `/api/v1/categories/{categoryId}/children` | 하위 카테고리 조회 | CATEGORY_READ |
| GET | `/api/v1/categories/{categoryId}/products` | 카테고리별 제품 조회 | CATEGORY_READ |

#### 2.3 Units

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/units` | 단위 목록 조회 | UNIT_READ |
| GET | `/api/v1/units/{unitCode}` | 단위 상세 조회 | UNIT_READ |
| POST | `/api/v1/units` | 단위 생성 | UNIT_CREATE |
| PATCH | `/api/v1/units/{unitCode}` | 단위 수정 (부분 수정) | UNIT_UPDATE |
| DELETE | `/api/v1/units/{unitCode}` | 단위 삭제 | UNIT_DELETE |

#### 2.4 Product Units (단위 변환)

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/products/{productId}/units` | 제품별 사용 가능 단위 조회 | PRODUCT_READ |
| POST | `/api/v1/products/{productId}/units` | 제품 단위 추가 | PRODUCT_UPDATE |
| PATCH | `/api/v1/products/{productId}/units/{unitCode}` | 단위 변환 비율 수정 (부분 수정, history 생성) | PRODUCT_UPDATE |
| DELETE | `/api/v1/products/{productId}/units/{unitCode}` | 제품 단위 삭제 | PRODUCT_UPDATE |
| GET | `/api/v1/products/{productId}/units/history` | 단위 변환 이력 조회 | PRODUCT_READ |

#### 2.5 Barcodes

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/products/{productId}/barcodes` | 제품별 바코드 목록 | PRODUCT_READ |
| POST | `/api/v1/products/{productId}/barcodes` | 바코드 등록 | PRODUCT_UPDATE |
| PATCH | `/api/v1/products/{productId}/barcodes/{barcodeId}` | 바코드 수정 (부분 수정) | PRODUCT_UPDATE |
| DELETE | `/api/v1/products/{productId}/barcodes/{barcodeId}` | 바코드 삭제 | PRODUCT_UPDATE |
| POST | `/api/v1/products/{productId}/barcodes/{barcodeId}/set-primary` | 주 바코드 설정 (액션) | PRODUCT_UPDATE |
| GET | `/api/v1/barcodes/{barcode}/product` | 바코드로 제품 조회 | PRODUCT_READ |

---

### 3. Partner Domain

**목적**: 공급사 및 고객 마스터 관리, 변경 이력 추적

#### 3.1 Suppliers

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/suppliers` | 공급사 목록 조회 (cursor, filter, sort, search) | SUPPLIER_READ |
| GET | `/api/v1/suppliers/{supplierId}` | 공급사 상세 조회 | SUPPLIER_READ |
| POST | `/api/v1/suppliers` | 공급사 생성 | SUPPLIER_CREATE |
| PATCH | `/api/v1/suppliers/{supplierId}` | 공급사 수정 (부분 수정, history 생성) | SUPPLIER_UPDATE |
| DELETE | `/api/v1/suppliers/{supplierId}` | 공급사 삭제 (soft delete) | SUPPLIER_DELETE |
| GET | `/api/v1/suppliers/{supplierId}/history` | 공급사 변경 이력 조회 | SUPPLIER_READ |
| GET | `/api/v1/suppliers/{supplierId}/products` | 공급사별 공급 제품 목록 | SUPPLIER_READ |
| POST | `/api/v1/suppliers/{supplierId}/products` | 공급 제품 매핑 | SUPPLIER_UPDATE |
| DELETE | `/api/v1/suppliers/{supplierId}/products/{productId}` | 공급 제품 매핑 해제 | SUPPLIER_UPDATE |

#### 3.2 Customers

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/customers` | 고객 목록 조회 (cursor, filter, sort, search) | CUSTOMER_READ |
| GET | `/api/v1/customers/{customerId}` | 고객 상세 조회 | CUSTOMER_READ |
| POST | `/api/v1/customers` | 고객 생성 | CUSTOMER_CREATE |
| PATCH | `/api/v1/customers/{customerId}` | 고객 수정 (부분 수정, history 생성) | CUSTOMER_UPDATE |
| DELETE | `/api/v1/customers/{customerId}` | 고객 삭제 (soft delete) | CUSTOMER_DELETE |
| GET | `/api/v1/customers/{customerId}/history` | 고객 변경 이력 조회 | CUSTOMER_READ |
| GET | `/api/v1/customers/{customerId}/sales-summary` | 고객별 판매 요약 | CUSTOMER_READ |

---

## Level 1 - Core

### 4. Inventory Domain

**목적**: LOT 기반 재고 관리, 로케이션별 재고, 3단계 수량 관리, 재고 거래 추적

**의존성**: Product, User

#### 4.1 Warehouses

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/warehouses` | 창고 목록 조회 | WAREHOUSE_READ |
| GET | `/api/v1/warehouses/{warehouseId}` | 창고 상세 조회 | WAREHOUSE_READ |
| POST | `/api/v1/warehouses` | 창고 생성 | WAREHOUSE_CREATE |
| PATCH | `/api/v1/warehouses/{warehouseId}` | 창고 수정 (부분 수정) | WAREHOUSE_UPDATE |
| DELETE | `/api/v1/warehouses/{warehouseId}` | 창고 삭제 | WAREHOUSE_DELETE |
| GET | `/api/v1/warehouses/{warehouseId}/locations` | 창고별 로케이션 목록 | WAREHOUSE_READ |

#### 4.2 Locations

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/locations` | 로케이션 목록 조회 (filter by warehouse) | LOCATION_READ |
| GET | `/api/v1/locations/{locationId}` | 로케이션 상세 조회 | LOCATION_READ |
| POST | `/api/v1/locations` | 로케이션 생성 | LOCATION_CREATE |
| PATCH | `/api/v1/locations/{locationId}` | 로케이션 수정 (부분 수정) | LOCATION_UPDATE |
| DELETE | `/api/v1/locations/{locationId}` | 로케이션 삭제 | LOCATION_DELETE |
| GET | `/api/v1/locations/{locationId}/inventory` | 로케이션별 재고 조회 | INVENTORY_READ |

#### 4.3 LOTs

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/lots` | LOT 목록 조회 (cursor, filter) | LOT_READ |
| GET | `/api/v1/lots/{lotId}` | LOT 상세 조회 | LOT_READ |
| POST | `/api/v1/lots` | LOT 생성 (입고 검수 시) | LOT_CREATE |
| PATCH | `/api/v1/lots/{lotId}` | LOT 수정 (부분 수정) | LOT_UPDATE |
| DELETE | `/api/v1/lots/{lotId}` | LOT 삭제 | LOT_DELETE |
| GET | `/api/v1/lots/{lotId}/inventory` | LOT별 재고 조회 (전체 로케이션) | LOT_READ |
| GET | `/api/v1/lots/{lotId}/transactions` | LOT별 거래 이력 조회 | LOT_READ |
| GET | `/api/v1/lots/expiring-soon` | 유통기한 임박 LOT 목록 | LOT_READ |

#### 4.4 Inventory

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/inventory` | 재고 목록 조회 (cursor, filter: product, location, lot) | INVENTORY_READ |
| GET | `/api/v1/inventory/{inventoryId}` | 재고 상세 조회 | INVENTORY_READ |
| POST | `/api/v1/inventory/adjust` | 재고 조정 (수량 보정) | INVENTORY_ADJUST |
| POST | `/api/v1/inventory/move` | 재고 이동 (로케이션 간 이동) | INVENTORY_MOVE |
| POST | `/api/v1/inventory/reserve` | 재고 예약 (피킹 전) | INVENTORY_RESERVE |
| POST | `/api/v1/inventory/release-reserve` | 재고 예약 해제 | INVENTORY_RESERVE |
| GET | `/api/v1/inventory/available` | 가용 재고 조회 (available_quantity > 0) | INVENTORY_READ |
| GET | `/api/v1/inventory/low-stock` | 재고 부족 목록 (available <= reorder_point) | INVENTORY_READ |

#### 4.5 Stock Levels (로케이션별 재고 수준)

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/stock-levels` | 재고 수준 목록 조회 (filter: product, location) | STOCK_LEVEL_READ |
| GET | `/api/v1/stock-levels/{stockLevelId}` | 재고 수준 상세 조회 | STOCK_LEVEL_READ |
| POST | `/api/v1/stock-levels` | 재고 수준 설정 | STOCK_LEVEL_CREATE |
| PATCH | `/api/v1/stock-levels/{stockLevelId}` | 재고 수준 수정 (부분 수정, history 생성) | STOCK_LEVEL_UPDATE |
| DELETE | `/api/v1/stock-levels/{stockLevelId}` | 재고 수준 삭제 | STOCK_LEVEL_DELETE |
| GET | `/api/v1/stock-levels/{stockLevelId}/history` | 재고 수준 변경 이력 조회 | STOCK_LEVEL_READ |
| GET | `/api/v1/stock-levels/reorder-needed` | 발주 필요 재고 목록 (strategy별) | STOCK_LEVEL_READ |

#### 4.6 Inventory Transactions

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/inventory-transactions` | 재고 거래 이력 조회 (cursor, filter) | TRANSACTION_READ |
| GET | `/api/v1/inventory-transactions/{transactionId}` | 거래 상세 조회 | TRANSACTION_READ |
| GET | `/api/v1/inventory-transactions/by-reference` | 참조 문서별 거래 조회 (referenceType + referenceId) | TRANSACTION_READ |
| GET | `/api/v1/inventory-transactions/by-product/{productId}` | 제품별 거래 이력 | TRANSACTION_READ |
| GET | `/api/v1/inventory-transactions/by-lot/{lotId}` | LOT별 거래 이력 | TRANSACTION_READ |
| GET | `/api/v1/inventory-transactions/by-location/{locationId}` | 로케이션별 거래 이력 | TRANSACTION_READ |

---

## Level 2 - Business Flow

### 5. Purchase & Inbound Domain

**목적**: 발주 관리, 입고 검수, LOT 생성, 재고 증가

**의존성**: Inventory, Partner (Supplier), Product

#### 5.1 Purchase Orders

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/purchase-orders` | 발주서 목록 조회 (cursor, filter, sort) | PO_READ |
| GET | `/api/v1/purchase-orders/{poId}` | 발주서 상세 조회 | PO_READ |
| POST | `/api/v1/purchase-orders` | 발주서 생성 (status: PENDING) | PO_CREATE |
| PATCH | `/api/v1/purchase-orders/{poId}` | 발주서 수정 (부분 수정, PENDING만 가능) | PO_UPDATE |
| DELETE | `/api/v1/purchase-orders/{poId}` | 발주서 삭제 (PENDING만 가능) | PO_DELETE |
| POST | `/api/v1/purchase-orders/{poId}/approve` | 발주서 승인 (→ APPROVED, 액션) | PO_APPROVE |
| POST | `/api/v1/purchase-orders/{poId}/reject` | 발주서 반려 (→ REJECTED, 액션) | PO_APPROVE |
| POST | `/api/v1/purchase-orders/{poId}/cancel` | 발주서 취소 (→ CANCELLED, 액션) | PO_CANCEL |
| GET | `/api/v1/purchase-orders/{poId}/inbound-receipts` | 발주서별 입고 내역 조회 | PO_READ |

#### 5.2 Purchase Order Items

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/purchase-orders/{poId}/items` | 발주서 품목 목록 | PO_READ |
| POST | `/api/v1/purchase-orders/{poId}/items` | 발주서 품목 추가 | PO_UPDATE |
| PATCH | `/api/v1/purchase-orders/{poId}/items/{itemId}` | 발주서 품목 수정 (부분 수정) | PO_UPDATE |
| DELETE | `/api/v1/purchase-orders/{poId}/items/{itemId}` | 발주서 품목 삭제 | PO_UPDATE |

#### 5.3 Purchase Suggestions (발주 제안)

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/purchase-suggestions` | 발주 제안 목록 조회 (배치 실행 결과) | PO_READ |
| POST | `/api/v1/purchase-suggestions/generate` | 발주 제안 생성 (수동 트리거) | PO_CREATE |
| POST | `/api/v1/purchase-suggestions/{suggestionId}/approve` | 발주 제안 승인 (→ PO 자동 생성) | PO_APPROVE |
| POST | `/api/v1/purchase-suggestions/{suggestionId}/reject` | 발주 제안 거부 | PO_APPROVE |
| POST | `/api/v1/purchase-suggestions/bulk-approve` | 발주 제안 일괄 승인 | PO_APPROVE |

#### 5.4 Inbound Receipts

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/inbound-receipts` | 입고 목록 조회 (cursor, filter, sort) | INBOUND_READ |
| GET | `/api/v1/inbound-receipts/{receiptId}` | 입고 상세 조회 | INBOUND_READ |
| POST | `/api/v1/inbound-receipts` | 입고 등록 (status: PENDING) | INBOUND_CREATE |
| PATCH | `/api/v1/inbound-receipts/{receiptId}` | 입고 수정 (부분 수정, PENDING만 가능) | INBOUND_UPDATE |
| DELETE | `/api/v1/inbound-receipts/{receiptId}` | 입고 삭제 (PENDING만 가능) | INBOUND_DELETE |
| POST | `/api/v1/inbound-receipts/{receiptId}/inspect` | 입고 검수 (LOT 생성, 재고 증가, 액션) | INBOUND_INSPECT |
| POST | `/api/v1/inbound-receipts/{receiptId}/complete` | 입고 완료 (→ COMPLETED, 액션) | INBOUND_COMPLETE |
| GET | `/api/v1/inbound-receipts/pending-inspection` | 검수 대기 입고 목록 | INBOUND_READ |

#### 5.5 Inbound Receipt Items

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/inbound-receipts/{receiptId}/items` | 입고 품목 목록 | INBOUND_READ |
| POST | `/api/v1/inbound-receipts/{receiptId}/items` | 입고 품목 추가 | INBOUND_UPDATE |
| PATCH | `/api/v1/inbound-receipts/{receiptId}/items/{itemId}` | 입고 품목 수정 (부분 수정, 검수 정보 입력) | INBOUND_UPDATE |
| DELETE | `/api/v1/inbound-receipts/{receiptId}/items/{itemId}` | 입고 품목 삭제 | INBOUND_UPDATE |

**단위 변환 처리**:

> **상세**: [policy.md § 1.2 입고 프로세스 - 단위 변환 처리](./policy.md) 참조

- Request: `unit` (사용 단위, 예: `BOX`), `accepted_quantity` (양품 수량), `rejected_quantity` (불량 수량)
- Backend: `product_unit`에서 `conversion_rate` 조회 → `base_quantity` 계산
- 예: `23 BOX × 20 EA = 460 EA` → `inventory.quantity += 460`
- Response: `unit_snapshot`, `accepted_quantity`, `base_quantity`, `conversion_rate_snapshot`

**거래 항목 연결**:
- `inbound_receipt.purchase_order_id` → `purchase_order`: 어떤 발주의 입고인지
- `inbound_receipt_item.purchase_order_item_id` → `purchase_order_item`: 발주 품목과 입고 품목 매핑
- `inbound_receipt_item.lot_id` → `lot`: 입고 검수 시 생성된 LOT

**Response 예시**:
```json
{
  "id": 1,
  "purchase_order_item_id": 456,
  "lot_id": 102,
  "lot_number": "LOT-2024-1214",
  "unit_snapshot": "BOX",
  "ordered_quantity": 25,
  "received_quantity": 24,
  "accepted_quantity": 23,
  "rejected_quantity": 1,
  "base_quantity": 460,
  "conversion_rate_snapshot": 20.0
}
```

---

### 6. Sales & Outbound Domain

**목적**: 판매 주문 관리, FIFO 피킹, 패킹, 출고, 배송 추적

**의존성**: Inventory, Partner (Customer), Product

#### 6.1 Sales Orders

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/sales-orders` | 판매 주문 목록 조회 (cursor, filter, sort) | SO_READ |
| GET | `/api/v1/sales-orders/{soId}` | 판매 주문 상세 조회 | SO_READ |
| POST | `/api/v1/sales-orders` | 판매 주문 생성 (status: PENDING) | SO_CREATE |
| PATCH | `/api/v1/sales-orders/{soId}` | 판매 주문 수정 (부분 수정, PENDING만 가능) | SO_UPDATE |
| DELETE | `/api/v1/sales-orders/{soId}` | 판매 주문 삭제 (PENDING만 가능) | SO_DELETE |
| POST | `/api/v1/sales-orders/{soId}/confirm` | 판매 주문 확정 (→ CONFIRMED, FIFO LOT 할당, 재고 예약, 액션) | SO_CONFIRM |
| POST | `/api/v1/sales-orders/{soId}/cancel` | 판매 주문 취소 (→ CANCELLED, 예약 해제, 액션) | SO_CANCEL |
| GET | `/api/v1/sales-orders/{soId}/outbound-shipments` | 판매 주문별 출고 내역 조회 | SO_READ |
| GET | `/api/v1/sales-orders/{soId}/stock-check` | 주문별 재고 확인 (주문 가능 여부) | SO_READ |

#### 6.2 Sales Order Items

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/sales-orders/{soId}/items` | 판매 주문 품목 목록 | SO_READ |
| POST | `/api/v1/sales-orders/{soId}/items` | 판매 주문 품목 추가 | SO_UPDATE |
| PATCH | `/api/v1/sales-orders/{soId}/items/{itemId}` | 판매 주문 품목 수정 (부분 수정) | SO_UPDATE |
| DELETE | `/api/v1/sales-orders/{soId}/items/{itemId}` | 판매 주문 품목 삭제 | SO_UPDATE |

**단위 변환 처리**:
- Request: `unit` (사용 단위), `quantity` (수량)
- Response: `unit_snapshot`, `quantity`, `base_quantity`, `conversion_rate_snapshot`
- Backend: 주문 생성 시 `product_unit`에서 `conversion_rate` 조회 → 스냅샷 저장

#### 6.3 Sales Order Allocations

> **정책**: [policy.md § 1.3 재고 예약 및 LOT 할당 시점](./policy.md) 참조

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/sales-orders/{soId}/allocations` | 주문별 LOT 할당 내역 조회 | SO_READ |
| GET | `/api/v1/sales-order-items/{itemId}/allocations` | 주문 품목별 LOT 할당 내역 조회 | SO_READ |
| POST | `/api/v1/sales-order-items/{itemId}/reallocate` | LOT 재할당 (재고 실사 불일치 시) | SO_UPDATE |

**생성 시점**: 주문 확정(`POST /sales-orders/{soId}/confirm`) 시 자동 생성
- FIFO 순서로 LOT 할당 계산
- `sales_order_allocation` 테이블에 기록
- 각 LOT별 `inventory.reserved_quantity` 증가

**Response 예시**:
```json
{
  "allocations": [
    {
      "lot_id": 101,
      "lot_number": "LOT-2024-1201",
      "allocated_quantity": 70,
      "location_id": 1,
      "location_code": "A-01"
    },
    {
      "lot_id": 102,
      "lot_number": "LOT-2024-1214",
      "allocated_quantity": 30,
      "location_id": 1,
      "location_code": "A-01"
    }
  ]
}
```

#### 6.4 Picking Tasks

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/picking-tasks` | 피킹 작업 목록 조회 (filter: status, picker) | PICKING_READ |
| GET | `/api/v1/picking-tasks/{taskId}` | 피킹 작업 상세 조회 | PICKING_READ |
| POST | `/api/v1/picking-tasks` | 피킹 작업 생성 (FIFO LOT 자동 할당) | PICKING_CREATE |
| POST | `/api/v1/picking-tasks/{taskId}/assign` | 피커 할당 (액션) | PICKING_ASSIGN |
| POST | `/api/v1/picking-tasks/{taskId}/start` | 피킹 시작 (→ IN_PROGRESS, 액션) | PICKING_EXECUTE |
| POST | `/api/v1/picking-tasks/{taskId}/complete` | 피킹 완료 (→ COMPLETED, 액션) | PICKING_EXECUTE |
| GET | `/api/v1/picking-tasks/my-tasks` | 내 피킹 작업 조회 | PICKING_READ |
| GET | `/api/v1/picking-tasks/{taskId}/lots` | 피킹할 LOT 목록 (FIFO 순서) | PICKING_READ |

#### 6.5 Packing Tasks

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/packing-tasks` | 패킹 작업 목록 조회 (filter: status, packer) | PACKING_READ |
| GET | `/api/v1/packing-tasks/{taskId}` | 패킹 작업 상세 조회 | PACKING_READ |
| POST | `/api/v1/packing-tasks` | 패킹 작업 생성 (피킹 완료 후) | PACKING_CREATE |
| POST | `/api/v1/packing-tasks/{taskId}/assign` | 패커 할당 (액션) | PACKING_ASSIGN |
| POST | `/api/v1/packing-tasks/{taskId}/start` | 패킹 시작 (→ IN_PROGRESS, 액션) | PACKING_EXECUTE |
| POST | `/api/v1/packing-tasks/{taskId}/complete` | 패킹 완료 (→ COMPLETED, 액션) | PACKING_EXECUTE |
| GET | `/api/v1/packing-tasks/my-tasks` | 내 패킹 작업 조회 | PACKING_READ |

#### 6.6 Outbound Shipments

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/outbound-shipments` | 출고 목록 조회 (cursor, filter, sort) | OUTBOUND_READ |
| GET | `/api/v1/outbound-shipments/{shipmentId}` | 출고 상세 조회 | OUTBOUND_READ |
| POST | `/api/v1/outbound-shipments` | 출고 등록 (패킹 완료 후) | OUTBOUND_CREATE |
| POST | `/api/v1/outbound-shipments/{shipmentId}/ship` | 출고 처리 (재고 차감, 배송 시작, 액션) | OUTBOUND_SHIP |
| POST | `/api/v1/outbound-shipments/{shipmentId}/complete` | 출고 완료 (→ DELIVERED, 액션) | OUTBOUND_COMPLETE |
| GET | `/api/v1/outbound-shipments/{shipmentId}/tracking` | 배송 추적 정보 조회 (외부 API 연동) | OUTBOUND_READ |

#### 6.7 Outbound Shipment Items

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/outbound-shipments/{shipmentId}/items` | 출고 품목 목록 | OUTBOUND_READ |
| POST | `/api/v1/outbound-shipments/{shipmentId}/items` | 출고 품목 추가 | OUTBOUND_UPDATE |
| PATCH | `/api/v1/outbound-shipments/{shipmentId}/items/{itemId}` | 출고 품목 수정 (부분 수정) | OUTBOUND_UPDATE |
| DELETE | `/api/v1/outbound-shipments/{shipmentId}/items/{itemId}` | 출고 품목 삭제 | OUTBOUND_UPDATE |

**거래 항목 연결**:

> **상세**: [spec.md § 8. 재고 거래 추적 - 거래 항목 간 연결](./spec.md) 참조

주문과 출고 간 추적성 확보를 위한 FK 관계:
- `outbound_shipment.sales_order_id` → `sales_order`: 어떤 주문의 출고인지
- `outbound_shipment_item.sales_order_item_id` → `sales_order_item`: 주문 품목과 출고 품목 매핑
- `outbound_shipment_item.lot_id` → `lot`: 어떤 LOT에서 출고했는지

**복수 LOT 할당 시 기록**:
- 주문: `sales_order_item` (1건) - `unit_snapshot='BOX'`, `quantity=5`
- 출고: `outbound_shipment_item` (2건 이상) - LOT별 분할
  - `allow_decimal = false` (BOX): `unit='EA'`, `quantity=70/30` (기본 단위로 분할)
  - `allow_decimal = true` (LITER): `unit='LITER'`, `quantity=7.5/2.5` (원 단위 유지)

**Response 예시**:
```json
{
  "items": [
    {
      "id": 1,
      "sales_order_item_id": 123,
      "lot_id": 101,
      "lot_number": "LOT-2024-1201",
      "unit": "EA",
      "quantity": 70,
      "base_quantity": 70
    },
    {
      "id": 2,
      "sales_order_item_id": 123,
      "lot_id": 102,
      "lot_number": "LOT-2024-1214",
      "unit": "EA",
      "quantity": 30,
      "base_quantity": 30
    }
  ]
}
```

---

## Level 3 - Analytics

### 7. Dashboard Domain

**목적**: 매출 분석, 재고 현황, KPI 대시보드

**의존성**: 모든 하위 도메인 (Sales, Inventory, Purchase 등)

#### 7.1 Sales Analytics

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/analytics/sales/summary` | 매출 요약 (일별, 월별, 기간별) | ANALYTICS_READ |
| GET | `/api/v1/analytics/sales/by-product` | 제품별 매출 분석 | ANALYTICS_READ |
| GET | `/api/v1/analytics/sales/by-customer` | 고객별 매출 분석 | ANALYTICS_READ |
| GET | `/api/v1/analytics/sales/by-category` | 카테고리별 매출 분석 | ANALYTICS_READ |
| GET | `/api/v1/analytics/sales/trend` | 매출 추이 (시계열 데이터) | ANALYTICS_READ |
| GET | `/api/v1/analytics/sales/revenue-recognition` | 수익 인식 보고서 (입고 완료 기준) | ANALYTICS_READ |

#### 7.2 Inventory Analytics

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/analytics/inventory/summary` | 재고 현황 요약 (전체, 로케이션별) | ANALYTICS_READ |
| GET | `/api/v1/analytics/inventory/turnover` | 재고 회전율 분석 | ANALYTICS_READ |
| GET | `/api/v1/analytics/inventory/aging` | 재고 aging 분석 (LOT별 체류 기간) | ANALYTICS_READ |
| GET | `/api/v1/analytics/inventory/low-stock-report` | 재고 부족 보고서 | ANALYTICS_READ |
| GET | `/api/v1/analytics/inventory/dead-stock` | 장기 재고 (Dead Stock) 분석 | ANALYTICS_READ |

#### 7.3 Purchase Analytics

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/analytics/purchase/summary` | 발주 요약 (기간별) | ANALYTICS_READ |
| GET | `/api/v1/analytics/purchase/by-supplier` | 공급사별 발주 분석 | ANALYTICS_READ |
| GET | `/api/v1/analytics/purchase/lead-time` | 발주 리드타임 분석 | ANALYTICS_READ |

#### 7.4 KPI Dashboard

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/dashboard/kpi` | 주요 KPI 조회 (매출, 재고, 발주) | ANALYTICS_READ |
| GET | `/api/v1/dashboard/recent-activities` | 최근 활동 목록 조회 (주문, 입고, 출고) | ANALYTICS_READ |
| GET | `/api/v1/dashboard/alerts` | 알림 목록 조회 (재고 부족, 승인 대기 등) | ANALYTICS_READ |

---

### 8. Notification Domain

**목적**: 시스템 알림, 이메일, SMS 등 알림 전송

**의존성**: 모든 하위 도메인 (이벤트 기반)

#### 8.1 Notifications

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/notifications` | 알림 목록 조회 (cursor, filter: read/unread) | Authenticated |
| GET | `/api/v1/notifications/{notificationId}` | 알림 상세 조회 | Authenticated |
| POST | `/api/v1/notifications/{notificationId}/read` | 알림 읽음 처리 (액션) | Authenticated |
| POST | `/api/v1/notifications/read-all` | 전체 알림 읽음 처리 (액션) | Authenticated |
| DELETE | `/api/v1/notifications/{notificationId}` | 알림 삭제 | Authenticated |
| GET | `/api/v1/notifications/unread-count` | 읽지 않은 알림 개수 | Authenticated |
| WS | `/ws/notifications` | 실시간 알림 수신 (WebSocket) | Authenticated |

#### 8.2 Notification Settings

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/notification-settings` | 내 알림 설정 조회 | Authenticated |
| PUT | `/api/v1/notification-settings` | 알림 설정 전체 교체 (채널별, 유형별) | Authenticated |
| GET | `/api/v1/notification-settings/types` | 알림 유형 목록 조회 | Authenticated |

#### 8.3 Notification Templates

| Method | Endpoint | 설명 | 권한 |
|--------|----------|------|------|
| GET | `/api/v1/notification-settings/templates` | 알림 템플릿 목록 조회 | ADMIN |
| GET | `/api/v1/notification-settings/templates/{templateId}` | 알림 템플릿 상세 조회 | ADMIN |
| POST | `/api/v1/notification-settings/templates` | 알림 템플릿 생성 | ADMIN |
| PATCH | `/api/v1/notification-settings/templates/{templateId}` | 알림 템플릿 수정 (부분 수정) | ADMIN |
| DELETE | `/api/v1/notification-settings/templates/{templateId}` | 알림 템플릿 삭제 | ADMIN |

---

## 버전 정보
- 버전: 1.1
- 상태: High Level API 설계 + Auth API 상세 스키마
- 최종 수정: 2025-01-10
- 변경 이력:
  - **v1.1: Auth API 상세 스키마 추가**
    - `POST /auth/login`: Request/Response 스키마, forceLogout 옵션
    - `GET /auth/me`: Response 스키마 (RBAC + Hierarchical Permission)
    - `X-Warehouse-Id` 헤더 정책 추가
  - **v1.0: HTTP 메서드 컨벤션 표준화** (업계 표준 적용)
    - PATCH: 부분 수정 (사용자, 제품, 주문 등 일반적인 수정)
    - PUT: 전체 교체 (권한 목록, 설정 등 컬렉션 교체)
    - POST: 생성 및 액션 (approve, confirm, assign, inspect 등)
  - v1.0: HTTP 메서드 컨벤션 가이드 문서화 (API 공통 정책)
  - v1.0: 단위 변환 처리 정책 반영 (API 공통 정책, 입고/출고 품목 API)
  - v1.0: Sales Order Allocation API 추가 (주문 확정 시 FIFO LOT 할당)
  - v1.0: 거래 항목 간 FK 관계 명시 (추적성 강화)
  - v1.0: Request/Response 예시 추가
- 다음 단계: Detailed API 설계 (나머지 도메인 Request/Response Schema 정의)
