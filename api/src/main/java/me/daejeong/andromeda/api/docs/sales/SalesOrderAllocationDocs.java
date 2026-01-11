package me.daejeong.andromeda.api.docs.sales;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 판매 주문 LOT 할당 API 문서 */
public final class SalesOrderAllocationDocs {

  private SalesOrderAllocationDocs() {}

  /** GET /api/v1/sales-orders/{soId}/allocations - 주문별 LOT 할당 내역 조회 */
  public static class GetAllocationsBySalesOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문별 LOT 할당 내역 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > LOT 할당**

          ## 기능
          특정 주문에 할당된 모든 LOT 내역을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `soId` | long | O | 판매 주문 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "salesOrderItemId": 10,
                "productId": 100,
                "productCode": "PRD-001",
                "productName": "상품A",
                "lotId": 50,
                "lotNumber": "LOT-20240101-001",
                "quantity": 5,
                "expiryDate": "2024-12-31",
                "locationCode": "A-01-01",
                "allocatedAt": "2024-01-15T11:00:00"
              },
              {
                "id": 2,
                "salesOrderItemId": 10,
                "productId": 100,
                "productCode": "PRD-001",
                "productName": "상품A",
                "lotId": 51,
                "lotNumber": "LOT-20240102-001",
                "quantity": 5,
                "expiryDate": "2025-01-15",
                "locationCode": "A-01-02",
                "allocatedAt": "2024-01-15T11:00:00"
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - 주문 확정 시 FIFO 순서로 자동 생성
          - 품목별로 그룹화하여 표시
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/sales-order-items/{itemId}/allocations - 주문 품목별 LOT 할당 내역 조회 */
  public static class GetAllocationsBySalesOrderItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 품목별 LOT 할당 내역 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 품목 > LOT 할당**

          ## 기능
          특정 주문 품목에 할당된 LOT 내역을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `itemId` | long | O | 주문 품목 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "salesOrderItemId": 10,
                "productId": 100,
                "productCode": "PRD-001",
                "productName": "상품A",
                "lotId": 50,
                "lotNumber": "LOT-20240101-001",
                "quantity": 5,
                "expiryDate": "2024-12-31",
                "locationCode": "A-01-01",
                "allocatedAt": "2024-01-15T11:00:00"
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - 주문 확정 후 조회 가능
          - FIFO 순서로 할당됨 (입고일 기준)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문 품목", "SALES_ORDER_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/sales-order-items/{itemId}/reallocate - LOT 재할당 */
  public static class Reallocate implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT 재할당";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 품목 > 재할당**

          ## 기능
          재고 실사 후 불일치 발견 시 기존 할당을 해제하고 FIFO 순서로 재할당합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `itemId` | long | O | 주문 품목 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `reason` | string | O | 재할당 사유 |
          | `allocations` | array | X | 수동 할당 정보 (미입력 시 FIFO 자동 할당) |
          | `allocations[].lotId` | long | O | LOT ID |
          | `allocations[].quantity` | int | O | 할당 수량 |

          ## 요청 예시 (자동 재할당)
          ```json
          {
            "reason": "재고 실사 불일치"
          }
          ```

          ## 요청 예시 (수동 재할당)
          ```json
          {
            "reason": "특정 LOT 지정 필요",
            "allocations": [
              { "lotId": 60, "quantity": 5 },
              { "lotId": 61, "quantity": 5 }
            ]
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 10,
                "salesOrderItemId": 1,
                "lotId": 60,
                "lotNumber": "LOT-20240115-001",
                "quantity": 5,
                "expiryDate": "2025-01-31",
                "locationCode": "B-01-01",
                "allocatedAt": "2024-01-15T14:00:00"
              },
              {
                "id": 11,
                "salesOrderItemId": 1,
                "lotId": 61,
                "lotNumber": "LOT-20240115-002",
                "quantity": 5,
                "expiryDate": "2025-02-15",
                "locationCode": "B-01-02",
                "allocatedAt": "2024-01-15T14:00:00"
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - CONFIRMED 상태에서만 재할당 가능
          - 출고 시작 후에는 재할당 불가
          - 기존 할당 전체 해제 후 새로 할당
          - 수동 할당 시 총 수량이 주문 수량과 일치해야 함
          - 재할당 이력은 감사 로그에 기록
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("주문 품목", "SALES_ORDER_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
