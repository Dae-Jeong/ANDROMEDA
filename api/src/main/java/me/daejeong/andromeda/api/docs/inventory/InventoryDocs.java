package me.daejeong.andromeda.api.docs.inventory;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 재고 관리 API 문서 */
public final class InventoryDocs {

  private InventoryDocs() {}

  /** GET /api/v1/inventory - 재고 목록 조회 */
  public static class GetInventory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 현황** - 재고 목록 테이블

          ## 기능
          검색 조건에 맞는 재고 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | X | 제품 ID로 필터링 |
          | `warehouseId` | long | X | 창고 ID로 필터링 |
          | `locationId` | long | X | 로케이션 ID로 필터링 |
          | `lotId` | long | X | LOT ID로 필터링 |
          | `keyword` | string | X | 제품명/코드 검색 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "lotId": 1,
                "lotNumber": "LOT-2024-001",
                "locationId": 1,
                "locationCode": "A-01-01",
                "warehouseId": 1,
                "warehouseName": "본사 창고",
                "quantity": 500.00,
                "reservedQuantity": 100.00,
                "availableQuantity": 400.00,
                "baseUnit": "EA",
                "updatedAt": "2024-01-15T10:00:00",
                "updatedBy": 1
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 정렬
          - `updatedAt` DESC (최신 업데이트 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inventory/{id} - 재고 상세 조회 */
  public static class GetInventoryById implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 현황 > 상세**

          ## 기능
          특정 재고 레코드의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 재고 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "lotId": 1,
              "lotNumber": "LOT-2024-001",
              "locationId": 1,
              "locationCode": "A-01-01",
              "warehouseId": 1,
              "warehouseName": "본사 창고",
              "quantity": 500.00,
              "reservedQuantity": 100.00,
              "availableQuantity": 400.00,
              "baseUnit": "EA",
              "updatedAt": "2024-01-15T10:00:00",
              "updatedBy": 1
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("재고", "INVENTORY_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/inventory/adjust - 재고 조정 */
  public static class AdjustInventory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 조정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 현황 > 재고 조정**
          **재고 관리 > 재고 실사 > 조정**

          ## 기능
          재고 수량을 조정합니다 (증가 또는 감소).
          재고 실사, 손상, 분실 등의 사유로 사용됩니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `inventoryId` | long | O | 재고 ID |
          | `adjustmentQuantity` | decimal | O | 조정 수량 (양수: 증가, 음수: 감소) |
          | `reason` | string | O | 조정 사유 (DAMAGE, LOSS, FOUND, CORRECTION, OTHER) |
          | `notes` | string | X | 상세 설명 (최대 1000자) |

          ## 요청 예시
          ```json
          {
            "inventoryId": 1,
            "adjustmentQuantity": -10.00,
            "reason": "DAMAGE",
            "notes": "운송 중 파손 10개"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 100,
              "transactionType": "ADJUST",
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "lotId": 1,
              "lotNumber": "LOT-2024-001",
              "locationId": 1,
              "locationCode": "A-01-01",
              "toLocationId": null,
              "toLocationCode": null,
              "quantity": -10.00,
              "beforeQuantity": 500.00,
              "afterQuantity": 490.00,
              "unit": "EA",
              "referenceType": null,
              "referenceId": null,
              "reason": "DAMAGE - 운송 중 파손 10개",
              "transactedAt": "2024-01-15T14:30:00",
              "transactedBy": 1,
              "transactedByName": "관리자"
            }
          }
          ```

          ## 비즈니스 규칙
          - 조정 후 수량은 0 이상이어야 함
          - 예약된 수량보다 적게 조정 불가
          - 모든 조정은 거래 이력에 기록됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("재고", "INVENTORY_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/inventory/move - 재고 이동 */
  public static class MoveInventory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 이동";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 현황 > 재고 이동**

          ## 기능
          재고를 다른 로케이션으로 이동합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `inventoryId` | long | O | 이동 대상 재고 ID |
          | `quantity` | decimal | O | 이동 수량 (양수) |
          | `toLocationId` | long | O | 이동 대상 로케이션 ID |
          | `reason` | string | X | 이동 사유 (최대 500자) |

          ## 요청 예시
          ```json
          {
            "inventoryId": 1,
            "quantity": 100.00,
            "toLocationId": 5,
            "reason": "피킹 구역으로 이동"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 101,
              "transactionType": "MOVE",
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "lotId": 1,
              "lotNumber": "LOT-2024-001",
              "locationId": 1,
              "locationCode": "A-01-01",
              "toLocationId": 5,
              "toLocationCode": "P-01-01",
              "quantity": 100.00,
              "beforeQuantity": 500.00,
              "afterQuantity": 400.00,
              "unit": "EA",
              "referenceType": null,
              "referenceId": null,
              "reason": "피킹 구역으로 이동",
              "transactedAt": "2024-01-15T14:45:00",
              "transactedBy": 1,
              "transactedByName": "관리자"
            }
          }
          ```

          ## 비즈니스 규칙
          - 이동 수량은 가용 수량 이하여야 함
          - 같은 창고 내 로케이션 간 이동만 가능
          - 이동 시 두 개의 거래 이력 생성 (출고/입고)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("재고/로케이션", "NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/inventory/reserve - 재고 예약 */
  public static class ReserveInventory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 예약";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 관리 > 피킹 > 자동 예약**
          **판매 주문 확정 시 자동 예약**

          ## 기능
          재고를 예약하여 다른 주문에서 사용하지 못하도록 합니다.
          피킹 전 재고를 확보할 때 사용됩니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `inventoryId` | long | O | 재고 ID |
          | `quantity` | decimal | O | 예약 수량 (양수) |
          | `referenceType` | string | O | 참조 타입 (SALES_ORDER, PICKING_TASK 등) |
          | `referenceId` | long | O | 참조 ID |

          ## 요청 예시
          ```json
          {
            "inventoryId": 1,
            "quantity": 50.00,
            "referenceType": "SALES_ORDER",
            "referenceId": 100
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "lotId": 1,
              "lotNumber": "LOT-2024-001",
              "locationId": 1,
              "locationCode": "A-01-01",
              "warehouseId": 1,
              "warehouseName": "본사 창고",
              "quantity": 500.00,
              "reservedQuantity": 150.00,
              "availableQuantity": 350.00,
              "baseUnit": "EA",
              "updatedAt": "2024-01-15T15:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 예약 수량은 가용 수량 이하여야 함
          - 동일 참조로 중복 예약 불가
          - 예약된 수량은 availableQuantity에서 제외됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("재고", "INVENTORY_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/inventory/release-reserve - 재고 예약 해제 */
  public static class ReleaseReserve implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 예약 해제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 관리 > 피킹 > 예약 해제**
          **판매 주문 취소 시 자동 해제**

          ## 기능
          예약된 재고를 해제하여 가용 재고로 복구합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `inventoryId` | long | O | 재고 ID |
          | `quantity` | decimal | O | 해제 수량 (양수) |
          | `referenceType` | string | O | 참조 타입 |
          | `referenceId` | long | O | 참조 ID |

          ## 요청 예시
          ```json
          {
            "inventoryId": 1,
            "quantity": 50.00,
            "referenceType": "SALES_ORDER",
            "referenceId": 100
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "lotId": 1,
              "lotNumber": "LOT-2024-001",
              "locationId": 1,
              "locationCode": "A-01-01",
              "warehouseId": 1,
              "warehouseName": "본사 창고",
              "quantity": 500.00,
              "reservedQuantity": 100.00,
              "availableQuantity": 400.00,
              "baseUnit": "EA",
              "updatedAt": "2024-01-15T15:10:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 해제 수량은 해당 참조의 예약 수량 이하여야 함
          - 해제 후 reservedQuantity 감소, availableQuantity 증가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("재고/예약", "NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inventory/available - 가용 재고 조회 */
  public static class GetAvailableInventory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "가용 재고 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 관리 > 피킹 > 재고 선택**
          **판매 주문 > 재고 확인**

          ## 기능
          가용 수량이 있는 재고만 조회합니다 (availableQuantity > 0).

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | X | 제품 ID로 필터링 |
          | `warehouseId` | long | X | 창고 ID로 필터링 |
          | `locationId` | long | X | 로케이션 ID로 필터링 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "lotId": 1,
                "lotNumber": "LOT-2024-001",
                "locationId": 1,
                "locationCode": "A-01-01",
                "warehouseId": 1,
                "warehouseName": "본사 창고",
                "quantity": 500.00,
                "reservedQuantity": 100.00,
                "availableQuantity": 400.00,
                "baseUnit": "EA",
                "updatedAt": "2024-01-15T10:00:00",
                "updatedBy": 1
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 정렬
          - FIFO 순서 (manufactureDate ASC)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inventory/low-stock - 재고 부족 목록 */
  public static class GetLowStockInventory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 부족 목록";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 알림 > 재고 부족**
          **대시보드 > 재고 부족 위젯**

          ## 기능
          가용 재고가 발주점 이하인 재고 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 5,
                "productId": 105,
                "productCode": "PROD-005",
                "productName": "제품E",
                "lotId": 10,
                "lotNumber": "LOT-2024-010",
                "locationId": 3,
                "locationCode": "A-03-01",
                "warehouseId": 1,
                "warehouseName": "본사 창고",
                "quantity": 20.00,
                "reservedQuantity": 5.00,
                "availableQuantity": 15.00,
                "baseUnit": "EA",
                "updatedAt": "2024-01-15T10:00:00",
                "updatedBy": 1
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 비즈니스 규칙
          - StockLevel 설정의 reorderPoint 기준
          - 발주 제안에 활용
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
