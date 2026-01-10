# ANDROMEDA 운영 정책 v1

## 1. 프로세스 흐름 정책

### 1.1 발주 프로세스
**상태 전이**: DRAFT → PENDING → APPROVED → SENT → RECEIVING → COMPLETED / CANCELLED

| 상태 | 설명 | 다음 가능 상태 | 실행자 | 조건 |
|------|------|---------------|--------|------|
| DRAFT | 작성 중 | PENDING, CANCELLED | PURCHASER | - |
| PENDING | 승인 대기 | APPROVED, CANCELLED | - | 품목 1개 이상 |
| APPROVED | 승인 완료 | SENT, CANCELLED | MANAGER 이상 | 승인자 지정 필수 |
| SENT | 공급사 발송 | RECEIVING | SYSTEM | 외부 발주 성공 |
| RECEIVING | 입고 진행 중 | COMPLETED | - | 입고 등록 시 자동 |
| COMPLETED | 완료 | - | - | 전체 수량 입고 |
| CANCELLED | 취소 | - | PURCHASER (승인 전), MANAGER (승인 후) | - |

**비고**:
- 부분 입고 시 RECEIVING 상태 유지, 전체 입고 시 COMPLETED
- SENT 실패 시 APPROVED로 복귀, 재시도 가능

### 1.2 입고 프로세스
**상태 전이**: SCHEDULED → ARRIVED → INSPECTING → COMPLETED / REJECTED

| 상태 | 설명 | 다음 가능 상태 | 실행자 | 조건 |
|------|------|---------------|--------|------|
| SCHEDULED | 입고 예정 | ARRIVED, CANCELLED | - | 발주서 기반 자동 생성 |
| ARRIVED | 도착 확인 | INSPECTING | WAREHOUSE_MANAGER | - |
| INSPECTING | 검수 중 | COMPLETED, REJECTED | INSPECTOR | LOT 번호 필수 입력 |
| COMPLETED | 검수 완료 | - | INSPECTOR | 재고 증가 처리 |
| REJECTED | 전체 반려 | - | INSPECTOR | 불량 사유 필수 |

**비고**:
- 부분 불량: accepted_quantity + rejected_quantity = received_quantity
- 검수 완료 시 재고 자동 증가 (accepted_quantity만)

**단위 변환 처리**:
- 입고 항목 입력: 사용 단위로 입력 (예: `23 BOX`)
- 재고 증가: 백엔드에서 기본 단위로 자동 변환 (`23 BOX × 20 EA = 460 EA`)
- 변환 비율: 입고 시점의 `product_unit` 테이블에서 조회
- 기록:
  - `inbound_receipt_item`: `unit_snapshot = 'BOX'`, `accepted_quantity = 23`
  - `inventory_transaction`: `unit_code = 'BOX'`, `quantity = 23`, `base_quantity = 460`
  - `inventory`: `quantity += 460` (기본 단위만 저장)

### 1.3 판매 주문 프로세스
**상태 전이**: DRAFT → CONFIRMED → PICKING → PACKING → SHIPPED → DELIVERED / CANCELLED

| 상태 | 설명 | 다음 가능 상태 | 실행자 | 조건 |
|------|------|---------------|--------|------|
| DRAFT | 작성 중 | CONFIRMED, CANCELLED | 영업 담당자 | - |
| CONFIRMED | 주문 확정 | PICKING, CANCELLED | MANAGER | 재고 확인 완료 |
| PICKING | 피킹 중 | PACKING | PICKER | 재고 예약 완료 |
| PACKING | 포장 중 | SHIPPED | PICKER/PACKER | 피킹 완료 |
| SHIPPED | 출고 완료 | DELIVERED | - | 재고 차감 완료 |
| DELIVERED | 배송 완료 | - | - | 택배사 연동 |
| CANCELLED | 취소 | - | 조건별 상이 | 아래 취소 정책 참조 |

**단위 변환 처리**:
- 판매 주문 입력: 사용 단위로 입력 (예: `100 EA` 또는 `5 BOX`)
- 재고 예약/차감: 백엔드에서 기본 단위로 자동 변환
  - 예: `5 BOX × 20 EA = 100 EA` 예약/차감
- 변환 비율: 주문 시점의 `product_unit` 테이블에서 조회
- 기록 (단일 LOT):
  - `sales_order_item`: `unit_snapshot = 'BOX'`, `quantity = 5`
  - `inventory_transaction`: `unit_code = 'BOX'`, `quantity = 5`, `base_quantity = 100`
  - `inventory`: `quantity -= 100`, `reserved_quantity -= 100` (기본 단위)

**복수 LOT 할당 처리**:
- FIFO로 복수 LOT 할당 시 쪼갤 수 없는 단위(BOX, PALLET)는 기본 단위(EA)로 분할 기록
- 예: `5 BOX` 주문 → LOT-101 (70 EA) + LOT-102 (30 EA) 출고
- 기록:
  - `sales_order_item`: `unit_snapshot = 'BOX'`, `quantity = 5` (원 주문 유지)
  - `outbound_shipment_item`: LOT별 2건, `unit = 'EA'`, `quantity = 70/30`
  - `inventory_transaction`: LOT별 2건, `unit_code = 'EA'`, `quantity = 70/30`, `base_quantity = 70/30`
- 근거: 3.5 BOX, 1.5 BOX 같은 물리적으로 불가능한 기록 방지

**재고 예약 및 LOT 할당 시점**:

주문 확정(CONFIRMED) 시 FIFO 기준으로 LOT 구체적 할당 및 예약 처리

1. **LOT 할당 계산**:
   - `SELECT * FROM inventory WHERE product_id = ? AND location_id = ? ORDER BY lot.manufacture_date ASC, lot.id ASC`
   - FIFO 순서로 필요 수량만큼 LOT 할당

2. **재고 예약**:
   - 각 LOT별 `reserved_quantity` 증가
   - 예: LOT-101 (`reserved_quantity += 70`), LOT-102 (`reserved_quantity += 30`)

3. **할당 정보 저장**:
   - `sales_order_allocation` 테이블에 기록 (주문 품목별 LOT 할당 내역)
   - 피킹 작업 생성 시 이 정보 활용

4. **재할당 조건** (예외):
   - 재고 실사 불일치로 실물 부족 발견 시
   - 유통기한 임박 등으로 피킹 불가 시
   - 재할당 시 기존 예약 취소 후 다른 LOT 재예약

**목적**:
- 동시 주문 시 재고 부족 방지 (명확한 예약)
- 피킹 작업자에게 정확한 LOT 정보 제공
- 재고 추적성 향상

---

## 2. 예외 처리 정책

### 2.1 부분 입고
**상황**: 발주 100개, 실제 입고 80개

**처리**:
- 입고 검수: received_quantity = 80, accepted_quantity = 80
- 발주서 상태: RECEIVING (부분 입고 상태 유지)
- 나머지 수량: 추가 입고 등록 가능 (동일 발주서)
- 자동 발주: 부족 수량(20개)에 대해 별도 발주 제안 생성하지 않음 (원 발주서로 처리)

### 2.2 과다 입고
**상황**: 발주 100개, 실제 입고 120개

**처리**:
- 입고 검수: received_quantity = 120 허용
- 알림: MANAGER에게 과다 입고 알림 (확인 필요)
- 재고 증가: 실제 입고 수량(120개) 그대로 반영
- 발주서 상태: COMPLETED
- 비고: 공급사와 협의 필요 (무상 증정 vs 반품 vs 추가 결제)

### 2.3 재고 부족 판매
**상황**: 재고 50개, 주문 100개

**처리**:
- 주문 생성: 허용 (DRAFT 상태)
- 주문 확정(CONFIRMED) 시:
  - Option A: 재고 부족 시 주문 거부 (현재 정책)
  - Option B: 부분 주문 확정 (50개만), 나머지는 백오더
  - Option C: 예상 입고일 기준 예약 판매 허용
- 현재 정책: **Option A (주문 거부)**
- 알림: 재고 부족으로 주문 거부 시 영업 담당자에게 알림

### 2.4 불량품 발생
**상황**: 입고 검수에서 불량 발견 (발주 100개, 양품 90개, 불량 10개)

**처리**:
- 입고 검수: accepted_quantity = 90, rejected_quantity = 10
- 재고 증가: 양품만 (90개)
- 불량 처리:
  - 불량 사유 필수 입력 (inbound_receipt_item.rejected_reason)
  - MANAGER에게 알림
  - 공급사 클레임: 수동 처리 (향후 자동화)
- 발주서 상태: COMPLETED (부분 입고 인정)

### 2.5 피킹 실패
**상황**: FIFO로 LOT-001 지정했으나 실물 재고 없음

**처리**:
- 시스템 재고 차감 롤백
- 다음 LOT 자동 조회 (FIFO 순서)
- LOT 변경 불가 시:
  - 피킹 상태: FAILED
  - 알림: WAREHOUSE_MANAGER에게 재고 불일치 알림
  - 수동 처리: 실사 후 재고 조정

### 2.6 유통기한 임박 출고
**상황**: 출고 시점에 유통기한 7일 남음

**정책**:
- 유통기한 임박 기준: 출고일 + 7일 이내 만료
- 처리: 출고 불가 (시스템 블록)
- 예외 승인: MANAGER 승인 시 출고 가능
- 알림: 유통기한 임박 제품 매일 아침 리포트

---

## 3. 승인 권한 정책

### 3.1 발주 승인 (금액 기준)
| 발주 총액 | 승인 권한 | 승인 단계 |
|-----------|----------|----------|
| 100만원 미만 | PURCHASER | 1단계 |
| 100만원 이상 ~ 1000만원 미만 | WAREHOUSE_MANAGER | 2단계 |
| 1000만원 이상 | ADMIN | 3단계 |

**비고**: 긴급 발주 시 사후 승인 가능 (MANAGER 승인 필요)

### 3.2 발주 취소
| 상태 | 취소 권한 | 조건 |
|------|----------|------|
| DRAFT, PENDING | PURCHASER (본인) | 자유 취소 |
| APPROVED (발송 전) | WAREHOUSE_MANAGER | 취소 사유 필수 |
| SENT (발송 후) | ADMIN | 공급사 협의 필요 |

### 3.3 재고 조정
| 조정 유형 | 승인 권한 | 조건 |
|-----------|----------|------|
| 실사 조정 (차이 10% 미만) | WAREHOUSE_MANAGER | 조정 사유 필수 |
| 실사 조정 (차이 10% 이상) | ADMIN | 조정 사유 + 실사 보고서 첨부 |
| 폐기 처리 | WAREHOUSE_MANAGER | 폐기 사유 + 사진 첨부 |
| 긴급 조정 | ADMIN | 시스템 오류 등 |

### 3.4 판매 주문 할인
| 할인율 | 승인 권한 |
|--------|----------|
| 10% 미만 | 영업 담당자 |
| 10% ~ 30% | MANAGER |
| 30% 이상 | ADMIN |

---

## 4. 재고 운영 정책

### 4.1 안전재고 산출
**공식**: `안전재고 = 평균 일일 판매량 × 리드타임 × 안전계수`

**예시**:
- 평균 일일 판매량: 50개
- 리드타임: 3일
- 안전계수: 1.5
- 안전재고 = 50 × 3 × 1.5 = 225개

### 4.2 발주점 산출
**공식**: `발주점 = 안전재고 + (평균 일일 판매량 × 리드타임)`

**예시**:
- 안전재고: 225개
- 평균 일일 판매량: 50개
- 리드타임: 3일
- 발주점 = 225 + (50 × 3) = 375개

### 4.3 발주 수량 결정
**전략별 수량**:

| 전략 | 수량 산출 | 사용 시기 |
|------|----------|----------|
| FIXED_QUANTITY | 고정 수량 (예: 항상 500개) | 수요 안정적, 단순 관리 |
| MIN_MAX | max_stock - current_stock | 창고 공간 제약 있음 |
| EOQ | √(2 × 연간수요 × 발주비용 / 재고유지비율) | 비용 최적화 |
| FIXED_PERIOD | 예상 소비량 × 발주 주기 | 정기 발주 |

**현재 기본 정책**: FIXED_QUANTITY

### 4.4 긴급 발주
**트리거**: `available_quantity <= emergency_reorder_point`

**처리**:
- 우선순위: HIGH → CRITICAL 승격
- 알림: MANAGER, PURCHASER에게 즉시 SMS 발송
- 자동 발주: 즉시 생성 (사후 승인)
- 공급사: 긴급 공급 가능 업체 우선 선택

### 4.5 재고 할당 우선순위
**여러 창고에 재고 존재 시**:

1. 배송 거리 기준: 고객 주소와 가장 가까운 창고
2. FIFO: 동일 거리면 제조일 빠른 LOT
3. 재고 균형: 특정 창고 집중 방지 (옵션)

**현재 정책**: 배송 거리 우선

---

## 5. 취소/변경/반품 정책

### 5.1 발주 취소
| 시점 | 취소 가능 여부 | 처리 |
|------|---------------|------|
| 승인 전 (DRAFT, PENDING) | 가능 | 즉시 취소 |
| 승인 후 발송 전 (APPROVED) | 가능 (MANAGER 승인) | 공급사 통보, 외부 발주 취소 API 호출 |
| 발송 후 (SENT, RECEIVING) | 불가 | 입고 후 반품 처리 |

### 5.2 발주 수량 변경
| 시점 | 변경 가능 여부 | 처리 |
|------|---------------|------|
| 승인 전 | 가능 | 자유 수정 |
| 승인 후 발송 전 | 가능 | 재승인 필요 (APPROVED → PENDING) |
| 발송 후 | 불가 | 신규 발주 생성 |

### 5.3 판매 주문 취소
| 시점 | 취소 가능 여부 | 처리 |
|------|---------------|------|
| 확정 전 (DRAFT) | 가능 | 즉시 취소 |
| 확정 후 피킹 전 (CONFIRMED) | 가능 | 즉시 취소 |
| 피킹 중 (PICKING) | 불가 | 출고 후 반품 |
| 출고 후 (SHIPPED~) | 불가 | 반품 프로세스 |

**예약 재고 해제**: 취소 시 `reserved_quantity` 즉시 감소, `available_quantity` 증가

### 5.4 입고 반품
**조건**: 검수 완료 후 7일 이내

**처리**:
1. 반품 요청 생성 (사유 필수)
2. MANAGER 승인
3. 재고 차감 (반품 수량)
4. 공급사 반품 요청 발송 (외부 연동)
5. 발주서에 반품 이력 기록

### 5.5 출고 반품 (고객 반품)
**조건**: 출고 후 14일 이내

**처리**:
1. 반품 접수 (고객 요청)
2. 반품 승인 (영업 담당자)
3. 반품 입고 (검수 필요)
4. 재고 증가 (양품만)
5. 판매 주문 취소 처리 (환불)

---

## 6. 마감/정산 정책

### 6.1 일마감
**시점**: 매일 자정 (00:00)

**처리**:
- 재고 스냅샷 저장 (일별 재고 현황)
- 당일 입출고 집계
- 재고 정합성 체크 (시스템 계산 vs 실제 값)
- 불일치 발생 시 MANAGER 알림

### 6.2 재고 실사
**주기**: 월 1회 (매월 말일)

**처리**:
1. 실사 계획 수립 (제품, 창고 선정)
2. 시스템 재고 조회 (기준일 시점)
3. 실물 재고 카운트
4. 차이 분석:
   - 차이 10% 미만: WAREHOUSE_MANAGER 승인
   - 차이 10% 이상: ADMIN 승인 + 실사 보고서
5. 재고 조정 (inventory_transaction에 ADJUST 기록)

### 6.3 장기 미출고 재고
**기준**: 6개월 이상 출고 이력 없음

**처리**:
- 매월 1일 장기 재고 리포트 생성
- MANAGER에게 알림
- 조치: 할인 판매, 폐기, 반품 등 검토

### 6.4 폐기 처리
**트리거**:
- 유통기한 경과
- 파손/훼손
- 장기 재고 폐기 결정

**처리**:
1. 폐기 요청 생성 (사유, 사진 첨부)
2. WAREHOUSE_MANAGER 승인
3. 재고 차감 (inventory_transaction에 DISPOSE 기록)
4. 폐기 증빙 서류 보관

---

## 7. 권한 매트릭스

### 7.1 기능별 권한

| 기능 | ADMIN | WAREHOUSE_MANAGER | PURCHASER | PICKER | INSPECTOR |
|------|-------|-------------------|-----------|--------|-----------|
| **제품 관리** |
| 제품 조회 | ✓ | ✓ | ✓ | ✓ | ✓ |
| 제품 등록/수정 | ✓ | ✓ | ✗ | ✗ | ✗ |
| 제품 삭제 | ✓ | ✗ | ✗ | ✗ | ✗ |
| **발주 관리** |
| 발주 조회 | ✓ | ✓ | ✓ | ✗ | ✗ |
| 발주 생성 | ✓ | ✓ | ✓ | ✗ | ✗ |
| 발주 승인 | ✓ | ✓ (조건부) | ✗ | ✗ | ✗ |
| 발주 취소 | ✓ | ✓ (조건부) | ✓ (조건부) | ✗ | ✗ |
| **입고 관리** |
| 입고 조회 | ✓ | ✓ | ✓ | ✓ | ✓ |
| 입고 검수 | ✓ | ✓ | ✗ | ✗ | ✓ |
| 입고 승인 | ✓ | ✓ | ✗ | ✗ | ✗ |
| **재고 관리** |
| 재고 조회 | ✓ | ✓ | ✓ | ✓ | ✓ |
| 재고 조정 | ✓ | ✓ | ✗ | ✗ | ✗ |
| 재고 이동 | ✓ | ✓ | ✗ | ✓ | ✗ |
| **판매/출고** |
| 주문 조회 | ✓ | ✓ | ✓ | ✓ | ✗ |
| 주문 생성 | ✓ | ✓ | ✓ | ✗ | ✗ |
| 주문 확정 | ✓ | ✓ | ✗ | ✗ | ✗ |
| 피킹 작업 | ✓ | ✓ | ✗ | ✓ | ✗ |
| 출고 확정 | ✓ | ✓ | ✗ | ✓ | ✗ |
| **시스템 관리** |
| 사용자 관리 | ✓ | ✗ | ✗ | ✗ | ✗ |
| 권한 관리 | ✓ | ✗ | ✗ | ✗ | ✗ |
| 시스템 설정 | ✓ | ✗ | ✗ | ✗ | ✗ |

### 7.2 데이터 접근 권한

**창고별 데이터 격리**:
- PICKER, INSPECTOR: 본인이 속한 창고 데이터만 조회
- WAREHOUSE_MANAGER: 담당 창고 데이터만 조회/수정
- ADMIN: 전체 창고 접근

---

## 8. 데이터 보관 정책

### 8.1 보관 기간

| 데이터 유형 | 보관 기간 | 삭제 방식 | 근거 |
|------------|----------|----------|------|
| 거래 이력 (발주, 판매, 입출고) | 영구 | 삭제 불가 | 법적 요구사항 (세무, 감사) |
| 재고 거래 (inventory_transaction) | 영구 | 삭제 불가 | 추적성 보장 |
| History 테이블 | 영구 | 삭제 불가 | 이력 추적 |
| 알림 이력 | 1년 | Hard delete | 운영 편의 |
| 로그 데이터 | 3개월 | Hard delete | 디버깅 용도 |
| 첨부 파일 (사진 등) | 3년 | Hard delete | 저장 공간 절약 |

### 8.2 삭제 정책

**Soft Delete 대상** (deleted_at 사용):
- 제품 (product)
- 공급사/고객 (supplier, customer)
- 사용자 (user)

**Hard Delete 불가**:
- 모든 거래 문서 (purchase_order, sales_order, inbound_receipt, outbound_shipment)
- 재고 거래 (inventory_transaction)
- History 테이블

**Hard Delete 허용**:
- 알림 이력 (1년 경과)
- 로그 (3개월 경과)

---

## 9. SLA/성능 정책

### 9.1 응답 시간 기준

| 기능 | 목표 응답 시간 | 비고 |
|------|---------------|------|
| 재고 조회 | 1초 이내 | 실시간 조회 |
| 발주 생성/수정 | 2초 이내 | 트랜잭션 처리 |
| 피킹 작업 (FIFO 조회) | 3초 이내 | 복잡 쿼리 |
| 대시보드 (집계) | 5초 이내 | 캐싱 활용 |
| 리포트 생성 | 30초 이내 | 배치 처리 |

### 9.2 배치 실행 주기

| 배치 작업 | 실행 주기 | 실행 시각 |
|----------|----------|----------|
| 발주점 체크 | 1시간마다 | 매시 정각 |
| 유통기한 임박 체크 | 매일 | 오전 8시 |
| 일마감 | 매일 | 자정 (00:00) |
| 재고 현황 리포트 | 매일 | 오전 9시 |
| 주간 리포트 | 매주 월요일 | 오전 9시 |
| 장기 재고 리포트 | 매월 1일 | 오전 9시 |

### 9.3 동시성 제어

**재고 예약**:
- 트랜잭션 격리 수준: READ_COMMITTED
- 낙관적 락 (Optimistic Locking) 사용
- 재시도: 3회까지

**발주 승인**:
- 비관적 락 (Pessimistic Locking) 사용
- 동시 승인 방지

### 9.4 시스템 가용성

- **목표 가용성**: 99.9% (월 43분 다운타임 허용)
- **백업**: 일 1회 (새벽 4시)
- **복구 목표 시간 (RTO)**: 4시간
- **복구 목표 시점 (RPO)**: 1시간 (최대 1시간 데이터 손실 허용)

---

## 10. 가격 정책

### 10.1 제품 단가 결정
**원칙**: 판매가는 입고가와 독립적으로 설정

**단가 설정 방식**:
- 제품별 판매 단가를 직접 입력
- 입고 단가와 무관 (마진율 자유 설정)
- 단위별 단가 설정 가능 (EA 단가, BOX 단가 등)

**수입 제품**:
- 환율과 무관하게 원화 환산 금액으로 입력
- 환율 변동은 판매가에 직접 반영하지 않음 (수동 조정)

### 10.2 프로모션 정책
**지원 프로모션**:
- ✅ 기간 한정 할인: 시작일/종료일 지정, 할인율 또는 할인 금액
- ❌ 증정 프로모션: 1+1, 2+1 등은 미지원

**프로모션 적용**:
- 판매 주문 생성 시 자동 적용
- 프로모션 기간 종료 후에도 해당 주문의 할인가 유지 (스냅샷)

### 10.3 가격 변경 이력
**이력 관리**: 제품 단가 변경 시 `product_price_history` 테이블에 기록

**History 구조**:
- `valid_from`, `valid_to`: 가격 유효 기간
- `unit_code`: 단위별 단가
- `price`: 단가
- `changed_by`: 변경자
- `change_reason`: 변경 사유

**기존 거래에 영향 없음**:
- 발주서/판매 주문은 스냅샷(`unit_price_snapshot`)으로 보존
- 가격 변경 후에도 기존 거래의 금액은 변경되지 않음

---

## 11. 세금/정산 정책

### 11.1 부가가치세(VAT)
**한국 세법 기준**: VAT 10% 별도

**계산 방식**:
- 공급가액 = 판매 금액 / 1.1
- 부가세 = 판매 금액 - 공급가액

**예시**:
- 판매 금액: 10,000원
- 공급가액: 9,091원
- 부가세: 909원

**적용**:
- 판매 주문: VAT 포함 금액 표시
- 발주서: VAT 포함 금액 표시
- 세금계산서 발행: 공급가액과 VAT 분리 표시

### 11.2 매출 인식 시점
**기준**: 입고 완료 시

**근거**:
- 재고로 등록되어야 판매 가능
- 입고 검수 완료 = 소유권 이전 완료

**예외**:
- 반품: 반품 입고 시 매출 차감
- 불량: 불량 처리 시 매출 인식 안 함

### 11.3 마감 정산
**외부 시스템 역할**: 회계/정산은 ERP 등 외부 시스템에서 처리

**ANDROMEDA 역할**:
- 일별/월별 매출 집계 데이터 제공
- 입출고 내역 제공
- 세금계산서 발행 데이터 제공 (선택)

**대시보드 제공**:
- 일별 매출 현황 (금일/전일/전주 동일 요일)
- 월별 매출 현황 (금월/전월/전년 동월)
- 상위 판매 제품 Top 10

---

## 12. 외부 연동 정책

### 12.1 알림 정책

**발송 트리거**:
- **실시간 알림**: 즉시 발송
  - 재고 부족: `available_quantity <= reorder_point`
  - 긴급 재고 부족: `available_quantity <= emergency_reorder_point`
  - 발주 승인 요청: `purchase_order.status = PENDING`
  - 입고 검수 대기: `inbound_receipt.status = PENDING`

- **배치 알림**: 스케줄 기반 발송
  - 매일 오전 9시: 유통기한 임박 제품 리스트 (7일 이내)
  - 매일 오전 9시: 재고 현황 요약
  - 매주 월요일: 주간 입출고 리포트

**우선순위**:
- **CRITICAL**: 긴급 재고 부족 (재고 0)
- **HIGH**: 일반 재고 부족, 발주 승인 필요
- **MEDIUM**: 입고 검수 대기, 유통기한 임박
- **LOW**: 정보성 알림 (리포트, 요약)

**중복 정책**:
- 중복 방지하지 않음
- 동일 상황이 반복되면 알림도 반복 발송

**채널**:
- 기본: 시스템 내 알림 (In-app notification)
- 확장: 이메일, SMS (인터페이스 기반 추가 가능)

### 12.2 공급사 시스템 연동

**연동 목적**: 자동 발주 전송

**개발 단계**: Mock으로 시뮬레이션
- 성공: 80% (외부 발주 번호 반환)
- 실패: 10% (공급사 시스템 오류)
- 타임아웃: 10% (응답 지연)

**재시도 정책**:
- 실패 시 최대 3회 재시도
- 재시도 간격: Exponential backoff (1초 → 2초 → 4초)
- 최종 실패 시: PURCHASER에게 알림, 수동 처리

**발주 이력**:
- 모든 외부 발주 요청/응답 기록 (`external_order_log`)
- 실패 원인 저장 (디버깅용)
- 외부 발주 번호 매핑 (내부 발주서 ↔ 외부 발주 번호)

**운영 단계**: 실제 공급사 API로 교체
- EDI, REST API, SOAP 등 공급사별 프로토콜 지원
- 인터페이스 기반으로 Mock과 동일한 방식으로 교체

### 12.3 배송사 연동

**연동 목적**: 배송 추적

**제공 기능**:
- 출고 확정 시 배송사 API로 배송 정보 전송
- 송장 번호 자동 생성 (또는 배송사 제공)
- 배송 상태 실시간 조회 (접수/집하/배송중/완료)

**지원 배송사**:
- CJ대한통운, 우체국택배, 로젠택배 등 (우선순위 추후 결정)

**배송 상태 업데이트**:
- 방식 A: Polling (1시간마다 배송사 API 조회)
- 방식 B: Webhook (배송사가 상태 변경 시 통보)
- 현재 정책: **Polling** (단순, 안정적)

**실패 처리**:
- API 호출 실패 시 3회 재시도
- 최종 실패 시 수동 송장 입력 허용

---

## 13. 대시보드/리포트 정책

### 13.1 일별 매출 대시보드
**표시 항목**:
- 금일 매출: 오늘 출고 완료된 주문 합계 (VAT 포함)
- 전일 매출: 어제 매출
- 전주 동일 요일 매출: 7일 전 동일 요일
- 증감률: 전일 대비, 전주 대비

**갱신 주기**: 실시간 (출고 확정 시 즉시 반영)

### 13.2 월별 매출 대시보드
**표시 항목**:
- 금월 매출: 당월 1일 ~ 현재
- 전월 매출: 지난 달 전체
- 전년 동월 매출: 작년 동일 월
- 증감률: 전월 대비, 전년 대비

**갱신 주기**: 일 1회 (매일 자정 마감 후)

### 13.3 상위 판매 제품
**표시 항목**:
- Top 10 제품 (판매 수량 기준)
- 제품명, 판매 수량, 판매 금액
- 기간: 최근 30일

**갱신 주기**: 일 1회 (오전 9시)

### 13.4 접근 권한
**대시보드 조회**:
- ADMIN, WAREHOUSE_MANAGER, PURCHASER: 전체 조회
- 영업 담당자: 본인 매출만 조회
- PICKER, INSPECTOR: 조회 불가

---

## 14. 보안 정책

### 14.1 인증/세션 관리

**중복 로그인 금지**:
- 동일 계정의 중복 로그인 불가
- 새로운 로그인 시도 시 처리 (`forceLogout` 옵션 사용):
  1. 기존 활성 세션 감지
  2. `forceLogout: false` (기본값): 409 Conflict 응답 (기존 세션 존재 알림)
  3. `forceLogout: true`: 기존 세션 강제 종료 → 새 세션 생성
- 프론트엔드 흐름:
  1. 로그인 요청 (`forceLogout: false`)
  2. 409 응답 시 사용자에게 확인 메시지 표시
  3. 사용자 승인 시 재로그인 (`forceLogout: true`)

**토큰 기반 인증**:
- **Access Token**: 유효 기간 30분
  - API 요청 시 Authorization 헤더에 포함
  - 만료 시 Refresh Token으로 갱신
- **Refresh Token**: 유효 기간 1일
  - Access Token 갱신 전용
  - 만료 시 재로그인 필요

**세션 관리**:
- 세션 저장소: Redis 또는 Database
- 로그아웃 시: Access Token, Refresh Token 모두 무효화
- 강제 종료 시: 기존 사용자에게 "다른 기기에서 로그인되었습니다" 알림

### 14.2 비밀번호 정책

**저장 방식**:
- 평문 저장 금지
- 해싱 알고리즘: bcrypt (cost factor 10 이상)
- Salt 자동 생성 (bcrypt 내장 기능)

**비밀번호 규칙**:
- 최소 길이: 8자 이상
- 복잡도: 영문 대소문자, 숫자, 특수문자 중 3종 이상 조합
- 연속/반복 문자 제한: 3자 이상 금지 (예: "aaa", "123")

**비밀번호 변경**:
- 이전 비밀번호와 동일하게 변경 불가
- 비밀번호 변경 시 모든 기존 세션 강제 종료

### 14.3 계정 보안

**로그인 실패 처리**:
- 5회 연속 실패 시: 계정 잠금 (15분)
- 잠금 해제: 15분 경과 후 자동 또는 ADMIN이 수동 해제
- 실패 횟수 초기화: 성공 로그인 시

**비밀번호 초기화**:
- 본인 인증 필요 (이메일 또는 관리자 승인)
- 임시 비밀번호 발급: 1회용, 24시간 유효
- 임시 비밀번호 로그인 시: 비밀번호 변경 강제

### 14.4 감사 로그

**로그인 이력**:
- 성공/실패 모두 기록
- 기록 항목: 사용자 ID, IP 주소, 로그인 시각, 성공/실패 여부
- 보관 기간: 1년

**데이터 접근 로그**:
- 중요 데이터 조회/수정 시 기록
- 대상: 재고 조정, 발주 승인, 가격 변경
- 기록 항목: 사용자 ID, 작업 유형, 대상 데이터, 변경 전/후 값, 시각
- 보관 기간: 3년 (법적 요구사항)

**로그 조회 권한**:
- ADMIN만 조회 가능
- 본인의 로그인 이력은 모든 사용자 조회 가능

---

## 15. API 공통 정책

### 15.1 페이지네이션 정책

**방식**: Cursor 기반 페이지네이션

**Request Parameters**:
- `cursor`: 마지막 항목의 커서 (첫 요청 시 생략)
- `limit`: 조회 개수 (기본값: 20, 최댓값: 100)

**Response Format**:
```json
{
  "data": [...],
  "pagination": {
    "nextCursor": "eyJpZCI6MTIzLCJjcmVhdGVkQXQiOiIyMDI0LTEyLTIxVDEwOjAwOjAwIn0=",
    "hasMore": true,
    "limit": 20
  }
}
```

**Cursor 구성**:
- Primary Key 기반: `{"id": 123}`
- 정렬 필드 포함 시: `{"createdAt": "2024-12-21T10:00:00Z", "id": 123}`
- Base64 인코딩하여 전송
- 서버에서 디코딩 후 `WHERE (createdAt, id) > (?, ?)` 조건으로 조회

**장점**:
- 무한 스크롤 지원
- 데이터 추가/삭제 시 중복/누락 없음
- 성능 우수 (복합 인덱스 활용)

**근거**: Offset 기반은 데이터 변경 시 일관성 문제 발생, Cursor 기반은 무한 스크롤에 최적

### 15.2 필터링 정책

**Query Parameters**:
- **단일 값**: `?status=ACTIVE&categoryId=1`
- **범위 조건**: `?minPrice=1000&maxPrice=5000`
- **날짜 범위**: `?startDate=2024-01-01&endDate=2024-12-31`
- **IN 조건**: `?status=ACTIVE,PENDING` (쉼표로 구분)

**제약사항**:
- 최대 10개 필터 동시 사용
- 잘못된 필터명: 400 Bad Request (명시적 거부)
- NULL 값 필터: `?fieldName=null`

**예시**:
```
GET /api/v1/products?categoryId=1&status=ACTIVE&minPrice=1000
GET /api/v1/purchase-orders?status=PENDING,APPROVED&startDate=2024-01-01
```

### 15.3 검색 정책

**Query Parameter**: `?query={검색어}`

**검색 대상**:
- Product: `name`, `code`
- Supplier/Customer: `name`, `code`
- Purchase Order: `orderNumber`
- Sales Order: `orderNumber`

**현재 구현 (Phase 1)**:
- LIKE 검색: `%검색어%` (부분 일치)
- 대소문자 무시
- 성능: 소규모 데이터 적합

**향후 구현 (Phase 2)**:
- 검색 엔진 분리 (Elasticsearch, OpenSearch 등)
- 전문 검색 (Full-text search)
- 한글 형태소 분석
- 검색 부하 분산

**제약사항**:
- 최소 2자 이상 입력
- 특수문자 이스케이프 처리
- 최대 50자

**예시**:
```
GET /api/v1/products?query=코카콜라
GET /api/v1/suppliers?query=ABC
```

**근거**: 초기에는 간단한 LIKE 검색, 데이터 증가 시 검색 엔진으로 마이그레이션하여 성능 확보

### 15.4 정렬 정책

**Query Parameter**: `?sort={필드명},{방향}`

**방향**:
- `asc`: 오름차순
- `desc`: 내림차순

**다중 정렬**:
```
?sort=price,desc&sort=name,asc
```
- 첫 번째 정렬 기준 우선
- 최대 3개까지 지원

**기본값**:
- 대부분 API: `createdAt,desc` (최신순)
- 제품 조회: `name,asc` (이름순)

**예시**:
```
GET /api/v1/products?sort=createdAt,desc
GET /api/v1/inventory?sort=quantity,asc&sort=productName,asc
```

### 15.5 Rate Limiting 정책

**제한 기준**: IP 주소 + 사용자 ID

**제한 수준**:
- **인증 없음**: 100 requests/hour
- **일반 사용자**: 1,000 requests/hour
- **ADMIN**: 10,000 requests/hour

**응답**:
- **헤더**:
  ```
  X-RateLimit-Limit: 1000
  X-RateLimit-Remaining: 950
  X-RateLimit-Reset: 1640000000 (Unix timestamp)
  ```
- **초과 시**: 429 Too Many Requests
  ```json
  {
    "error": "RATE_LIMIT_EXCEEDED",
    "message": "Rate limit exceeded. Retry after 3600 seconds.",
    "retryAfter": 3600
  }
  ```

**근거**: API 남용 방지, 서버 부하 분산

### 15.6 API 버전 관리

**URL 버전**: `/api/v1/...`

**버전 정책**:
- Breaking Change 발생 시 메이저 버전 증가 (v1 → v2)
- 이전 버전은 최소 6개월 유지 (Deprecated)
- 클라이언트에게 3개월 전 공지

**Breaking Change 예시**:
- 필수 필드 추가
- Response 구조 변경
- 엔드포인트 URL 변경

**Non-Breaking Change** (버전 유지):
- 선택 필드 추가
- 새로운 엔드포인트 추가
- Response에 새 필드 추가

### 15.7 창고 컨텍스트 정책

**헤더**: `X-Warehouse-Id`

**정책**:
- 모든 API 요청에 `X-Warehouse-Id` 헤더 필수 (인증 API 제외)
- 사용자는 항상 1개 창고 컨텍스트에서만 작업
- 헤더 없이 요청 시: `400 Bad Request`
- 권한 없는 창고 ID로 요청 시: `403 Forbidden`

**예외 (헤더 불필요)**:
- `/api/v1/auth/*` - 인증 관련 API
- `/api/v1/users/me` - 내 정보 조회 (창고 목록 포함)

**프론트엔드 구현**:
```javascript
// axios interceptor 예시
axios.interceptors.request.use(config => {
  const warehouseId = store.getState().selectedWarehouseId;
  if (warehouseId) {
    config.headers['X-Warehouse-Id'] = warehouseId;
  }
  return config;
});
```

**창고 선택 흐름**:
1. 로그인 후 `GET /auth/me`로 사용자 정보 조회
2. `warehouses` 배열에서 창고 선택 (UI에서)
3. 선택된 `warehouseId`를 클라이언트 상태에 저장
4. 이후 모든 API 요청에 `X-Warehouse-Id` 헤더 포함

**전체 창고 조회**:
- 일반 시스템에서는 지원하지 않음
- 별도 어드민 시스템에서 전체 창고 총괄 기능 제공

---

## 버전 정보
- 버전: 1.1
- 상태: 초기 정책
- 최종 수정: 2025-01-10
- 변경 이력:
  - v1.1: forceLogout 옵션 기반 중복 로그인 처리 방식 변경, X-Warehouse-Id 헤더 정책 추가
  - v1.0: 재고 예약 및 LOT 할당 시점 정책 추가 (주문 확정 시 FIFO 할당)
  - v1.0: sales_order_allocation 테이블을 통한 예약 관리 명시
- 연관 문서: spec.md (비즈니스 룰)
