package me.daejeong.andromeda.api.docs.inbound;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 입고 품목 관리 API 문서 */
public final class InboundReceiptItemDocs {

  private InboundReceiptItemDocs() {}

  /** GET /api/v1/inbound-receipts/{receiptId}/items - 입고 품목 목록 조회 */
  public static class GetInboundReceiptItems implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 품목 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 상세 > 품목 목록**

          ## 기능
          특정 입고에 포함된 품목 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `receiptId` | long | O | 입고 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "inboundReceiptId": 1,
                "purchaseOrderItemId": 1,
                "productId": 101,
                "productCode": "PRD-001",
                "productName": "노트북",
                "quantity": 50,
                "inspectedQuantity": 0,
                "passedQuantity": 0,
                "failedQuantity": 0,
                "lotNumber": null,
                "expiryDate": null,
                "inspectionStatus": "PENDING",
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
          .addApiResponse("404", notFoundResponse("입고", "INBOUND_RECEIPT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/inbound-receipts/{receiptId}/items - 입고 품목 추가 */
  public static class AddInboundReceiptItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 품목 추가";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 상세 > 품목 추가**

          ## 기능
          입고에 새로운 품목을 추가합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `receiptId` | long | O | 입고 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `purchaseOrderItemId` | long | O | 발주 품목 ID |
          | `quantity` | int | O | 입고 수량 (1 이상) |
          | `remarks` | string | X | 비고 |

          ## 요청 예시
          ```json
          {
            "purchaseOrderItemId": 1,
            "quantity": 50,
            "remarks": "추가 입고"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "inboundReceiptId": 1,
              "purchaseOrderItemId": 1,
              "productId": 101,
              "productCode": "PRD-001",
              "productName": "노트북",
              "quantity": 50,
              "inspectedQuantity": 0,
              "passedQuantity": 0,
              "failedQuantity": 0,
              "inspectionStatus": "PENDING"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태의 입고에만 품목 추가 가능
          - 발주서에 포함된 품목만 추가 가능
          - 발주 수량을 초과하는 입고 불가
          - 품목 추가 시 입고 총 수량 자동 재계산
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("입고", "INBOUND_RECEIPT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/inbound-receipts/{receiptId}/items/{itemId} - 입고 품목 수정 */
  public static class UpdateInboundReceiptItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 품목 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 상세 > 품목 수정**

          ## 기능
          입고 품목의 수량 등을 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `receiptId` | long | O | 입고 ID |
          | `itemId` | long | O | 품목 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `quantity` | int | X | 입고 수량 (1 이상) |
          | `remarks` | string | X | 비고 |

          ## 요청 예시
          ```json
          {
            "quantity": 60
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태의 입고에만 품목 수정 가능
          - 검수가 시작된 품목은 수정 불가
          - 발주 잔량을 초과하는 수량으로 수정 불가
          - 품목 수정 시 입고 총 수량 자동 재계산
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("입고 품목", "INBOUND_RECEIPT_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/inbound-receipts/{receiptId}/items/{itemId} - 입고 품목 삭제 */
  public static class DeleteInboundReceiptItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 품목 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 상세 > 품목 삭제**

          ## 기능
          입고에서 품목을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `receiptId` | long | O | 입고 ID |
          | `itemId` | long | O | 품목 ID |

          ## 비즈니스 규칙
          - PENDING 상태의 입고에만 품목 삭제 가능
          - 검수가 시작된 품목은 삭제 불가
          - 마지막 품목은 삭제 불가 (최소 1개 품목 필수)
          - 품목 삭제 시 입고 총 수량 자동 재계산
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("입고 품목", "INBOUND_RECEIPT_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/inbound-receipts/{receiptId}/items/{itemId}/inspect - 입고 품목별 검수 */
  public static class InspectInboundReceiptItem implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 품목별 검수";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 상세 > 품목 검수**

          ## 기능
          개별 입고 품목을 검수합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `receiptId` | long | O | 입고 ID |
          | `itemId` | long | O | 품목 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `passedQuantity` | int | O | 합격 수량 |
          | `failedQuantity` | int | O | 불합격 수량 |
          | `lotNumber` | string | X | LOT 번호 (미입력시 자동 생성) |
          | `expiryDate` | date | X | 유통기한 |
          | `failureReason` | string | X | 불합격 사유 (불합격 수량 있을 때 필수) |
          | `inspectionNote` | string | X | 검수 메모 |

          ## 요청 예시
          ```json
          {
            "passedQuantity": 48,
            "failedQuantity": 2,
            "lotNumber": "LOT-2024-0001",
            "expiryDate": "2025-01-20",
            "failureReason": "외관 불량 2개",
            "inspectionNote": "전수 검사 완료"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "inboundReceiptId": 1,
              "productId": 101,
              "productCode": "PRD-001",
              "productName": "노트북",
              "quantity": 50,
              "inspectedQuantity": 50,
              "passedQuantity": 48,
              "failedQuantity": 2,
              "lotNumber": "LOT-2024-0001",
              "expiryDate": "2025-01-20",
              "inspectionStatus": "COMPLETED",
              "failureReason": "외관 불량 2개"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 또는 INSPECTING 상태의 품목만 검수 가능
          - 합격 수량 + 불합격 수량 = 입고 수량이어야 함
          - 합격 수량에 대해 LOT 자동 생성
          - 불합격 수량 있을 시 불합격 사유 필수
          - 유통기한 관리 상품은 유통기한 필수
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("입고 품목", "INBOUND_RECEIPT_ITEM_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
