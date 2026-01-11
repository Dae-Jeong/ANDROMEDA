package me.daejeong.andromeda.api.docs.outbound;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 출고 배송 품목 관리 API 문서 */
public final class OutboundShipmentItemDocs {

  private OutboundShipmentItemDocs() {}

  /** GET /api/v1/outbound-shipments/{shipmentId}/items - 출고 품목 목록 조회 */
  public static class GetOutboundShipmentItems implements ApiDocsProvider {

    @Override
    public String summary() {
      return "출고 품목 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 상세 > 품목 목록**

          ## 기능
          특정 출고 배송의 품목 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `shipmentId` | long | O | 출고 배송 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "outboundShipmentId": 1,
                "salesOrderItemId": 10,
                "productId": 100,
                "productCode": "PRD-001",
                "productName": "상품A",
                "quantity": 10,
                "lotId": 50,
                "lotNumber": "LOT-20240101-001",
                "expiryDate": "2024-12-31"
              }
            ]
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("출고 배송", "OUTBOUND_SHIPMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/outbound-shipments/{shipmentId}/items - 출고 품목 추가 */
  public static class AddOutboundShipmentItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "출고 품목 추가";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 상세 > 품목 추가**

          ## 기능
          출고 배송에 새로운 품목을 추가합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `shipmentId` | long | O | 출고 배송 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `salesOrderItemId` | long | O | 주문 품목 ID |
          | `quantity` | int | O | 출고 수량 |
          | `lotId` | long | X | LOT ID (미입력 시 자동 할당) |

          ## 요청 예시
          ```json
          {
            "salesOrderItemId": 10,
            "quantity": 5,
            "lotId": 50
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "outboundShipmentId": 1,
              "salesOrderItemId": 10,
              "productId": 100,
              "productName": "상품A",
              "quantity": 5,
              "lotId": 50,
              "lotNumber": "LOT-20240101-001"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 품목 추가 가능
          - 주문 품목의 할당된 수량 범위 내에서만 추가 가능
          - LOT 미지정 시 해당 품목에 할당된 LOT 중 FIFO 순서로 자동 선택
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("출고 배송", "OUTBOUND_SHIPMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/outbound-shipments/{shipmentId}/items/{itemId} - 출고 품목 수정 */
  public static class UpdateOutboundShipmentItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "출고 품목 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 상세 > 품목 수정**

          ## 기능
          출고 품목의 수량을 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `shipmentId` | long | O | 출고 배송 ID |
          | `itemId` | long | O | 출고 품목 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `quantity` | int | X | 출고 수량 |

          ## 요청 예시
          ```json
          {
            "quantity": 8
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 수정 가능
          - 할당된 LOT 수량 범위 내에서만 수정 가능
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("출고 품목", "OUTBOUND_SHIPMENT_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/outbound-shipments/{shipmentId}/items/{itemId} - 출고 품목 삭제 */
  public static class DeleteOutboundShipmentItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "출고 품목 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 상세 > 품목 삭제**

          ## 기능
          출고 배송에서 품목을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `shipmentId` | long | O | 출고 배송 ID |
          | `itemId` | long | O | 출고 품목 ID |

          ## 비즈니스 규칙
          - PENDING 상태에서만 삭제 가능
          - 마지막 품목은 삭제 불가 (출고에 최소 1개 품목 필수)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("출고 품목", "OUTBOUND_SHIPMENT_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
