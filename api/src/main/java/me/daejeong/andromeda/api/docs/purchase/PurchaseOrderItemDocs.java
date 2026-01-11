package me.daejeong.andromeda.api.docs.purchase;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 발주서 품목 관리 API 문서 */
public final class PurchaseOrderItemDocs {

  private PurchaseOrderItemDocs() {}

  /** GET /api/v1/purchase-orders/{poId}/items - 발주서 품목 목록 조회 */
  public static class GetPurchaseOrderItems implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 품목 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 상세 > 품목 목록**

          ## 기능
          특정 발주서에 포함된 품목 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `poId` | long | O | 발주서 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "purchaseOrderId": 1,
                "productId": 101,
                "productCode": "PRD-001",
                "productName": "노트북",
                "quantity": 100,
                "unitPrice": 1500000,
                "amount": 150000000,
                "receivedQuantity": 0,
                "remainingQuantity": 100,
                "remarks": null
              }
            ]
          }
          ```

          ## 정렬
          - `id` ASC (등록 순서)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("발주서", "PURCHASE_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/purchase-orders/{poId}/items - 발주서 품목 추가 */
  public static class AddPurchaseOrderItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 품목 추가";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 상세 > 품목 추가**

          ## 기능
          발주서에 새로운 품목을 추가합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `poId` | long | O | 발주서 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `productId` | long | O | 상품 ID |
          | `quantity` | int | O | 수량 (1 이상) |
          | `unitPrice` | decimal | O | 단가 |
          | `remarks` | string | X | 비고 |

          ## 요청 예시
          ```json
          {
            "productId": 101,
            "quantity": 100,
            "unitPrice": 1500000,
            "remarks": "긴급 추가"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "purchaseOrderId": 1,
              "productId": 101,
              "productCode": "PRD-001",
              "productName": "노트북",
              "quantity": 100,
              "unitPrice": 1500000,
              "amount": 150000000,
              "receivedQuantity": 0,
              "remainingQuantity": 100
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태의 발주서에만 품목 추가 가능
          - 동일 상품이 이미 존재하면 수량 누적 또는 별도 항목 추가 (정책에 따라)
          - 품목 추가 시 발주서 총액 자동 재계산
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("발주서", "PURCHASE_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/purchase-orders/{poId}/items/{itemId} - 발주서 품목 수정 */
  public static class UpdatePurchaseOrderItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 품목 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 상세 > 품목 수정**

          ## 기능
          발주서 품목의 수량, 단가 등을 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `poId` | long | O | 발주서 ID |
          | `itemId` | long | O | 품목 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `quantity` | int | X | 수량 (1 이상) |
          | `unitPrice` | decimal | X | 단가 |
          | `remarks` | string | X | 비고 |

          ## 요청 예시
          ```json
          {
            "quantity": 150,
            "unitPrice": 1400000
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태의 발주서에만 품목 수정 가능
          - 상품 변경은 불가 (삭제 후 재등록)
          - 품목 수정 시 발주서 총액 자동 재계산
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("발주서 품목", "PURCHASE_ORDER_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/purchase-orders/{poId}/items/{itemId} - 발주서 품목 삭제 */
  public static class DeletePurchaseOrderItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 품목 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 상세 > 품목 삭제**

          ## 기능
          발주서에서 품목을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `poId` | long | O | 발주서 ID |
          | `itemId` | long | O | 품목 ID |

          ## 비즈니스 규칙
          - PENDING 상태의 발주서에만 품목 삭제 가능
          - 마지막 품목은 삭제 불가 (최소 1개 품목 필수)
          - 품목 삭제 시 발주서 총액 자동 재계산
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("발주서 품목", "PURCHASE_ORDER_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
