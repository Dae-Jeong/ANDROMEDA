package me.daejeong.andromeda.api.docs.sales;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 주문 품목 관리 API 문서 */
public final class SalesOrderItemDocs {

  private SalesOrderItemDocs() {}

  /** GET /api/v1/sales-orders/{soId}/items - 주문 품목 목록 조회 */
  public static class GetSalesOrderItems implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 품목 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 품목 목록**

          ## 기능
          특정 주문의 품목 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `soId` | long | O | 주문 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "salesOrderId": 1,
                "productId": 100,
                "productCode": "PRD-001",
                "productName": "상품A",
                "quantity": 10,
                "unitPrice": 15000,
                "totalPrice": 150000,
                "allocatedQuantity": 10,
                "allocationStatus": "FULLY_ALLOCATED"
              }
            ]
          }
          ```

          ## 할당 상태
          - `NOT_ALLOCATED`: 미할당
          - `PARTIALLY_ALLOCATED`: 부분 할당
          - `FULLY_ALLOCATED`: 완전 할당
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/sales-orders/{soId}/items - 주문 품목 추가 */
  public static class AddSalesOrderItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 품목 추가";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 품목 추가**

          ## 기능
          주문에 새로운 품목을 추가합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `soId` | long | O | 주문 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `productId` | long | O | 상품 ID |
          | `quantity` | int | O | 수량 (1 이상) |
          | `unitPrice` | decimal | O | 단가 |

          ## 요청 예시
          ```json
          {
            "productId": 100,
            "quantity": 10,
            "unitPrice": 15000
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "salesOrderId": 1,
              "productId": 100,
              "productName": "상품A",
              "quantity": 10,
              "unitPrice": 15000,
              "totalPrice": 150000,
              "allocatedQuantity": 0,
              "allocationStatus": "NOT_ALLOCATED"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 품목 추가 가능
          - 동일 상품 중복 추가 가능 (별도 라인으로 관리)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/sales-orders/{soId}/items/{itemId} - 주문 품목 수정 */
  public static class UpdateSalesOrderItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 품목 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 품목 수정**

          ## 기능
          주문 품목의 수량 또는 단가를 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `soId` | long | O | 주문 ID |
          | `itemId` | long | O | 품목 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `quantity` | int | X | 수량 |
          | `unitPrice` | decimal | X | 단가 |

          ## 비즈니스 규칙
          - PENDING 상태에서만 수정 가능
          - 상품 변경은 불가 (삭제 후 재등록 필요)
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

  /** DELETE /api/v1/sales-orders/{soId}/items/{itemId} - 주문 품목 삭제 */
  public static class DeleteSalesOrderItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 품목 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 품목 삭제**

          ## 기능
          주문에서 품목을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `soId` | long | O | 주문 ID |
          | `itemId` | long | O | 품목 ID |

          ## 비즈니스 규칙
          - PENDING 상태에서만 삭제 가능
          - 마지막 품목은 삭제 불가 (주문에 최소 1개 품목 필수)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문 품목", "SALES_ORDER_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/sales-orders/{soId}/items/{itemId}/allocations - 주문 품목별 LOT 할당 조회 */
  public static class GetSalesOrderItemAllocations implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 품목별 LOT 할당 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 품목 > LOT 할당**

          ## 기능
          특정 품목에 할당된 LOT 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `soId` | long | O | 주문 ID |
          | `itemId` | long | O | 품목 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "salesOrderItemId": 1,
                "lotId": 10,
                "lotNumber": "LOT-20240101-001",
                "quantity": 5,
                "expiryDate": "2024-12-31",
                "locationCode": "A-01-01"
              },
              {
                "id": 2,
                "salesOrderItemId": 1,
                "lotId": 11,
                "lotNumber": "LOT-20240102-001",
                "quantity": 5,
                "expiryDate": "2025-01-15",
                "locationCode": "A-01-02"
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - 주문 확정 시 FIFO 순서로 자동 할당
          - 여러 LOT에 분할 할당 가능
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문 품목", "SALES_ORDER_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/sales-orders/{soId}/items/{itemId}/reallocate - 주문 품목 재할당 */
  public static class ReallocateSalesOrderItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 품목 재할당";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 품목 > 재할당**

          ## 기능
          품목의 LOT 할당을 해제하고 수동으로 지정한 LOT으로 재할당합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `soId` | long | O | 주문 ID |
          | `itemId` | long | O | 품목 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `reason` | string | O | 재할당 사유 |
          | `allocations` | array | O | 할당 정보 목록 |
          | `allocations[].lotId` | long | O | LOT ID |
          | `allocations[].quantity` | int | O | 할당 수량 |

          ## 요청 예시
          ```json
          {
            "reason": "재고 실사 불일치",
            "allocations": [
              { "lotId": 15, "quantity": 10 }
            ]
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "salesOrderId": 1,
              "productId": 100,
              "quantity": 10,
              "allocatedQuantity": 10,
              "allocationStatus": "FULLY_ALLOCATED"
            }
          }
          ```

          ## 비즈니스 규칙
          - CONFIRMED 상태에서만 재할당 가능
          - 기존 할당 전체 해제 후 새로 할당
          - 할당 수량 합계가 주문 수량과 일치해야 함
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
