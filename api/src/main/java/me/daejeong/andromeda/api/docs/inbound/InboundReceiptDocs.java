package me.daejeong.andromeda.api.docs.inbound;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 입고 관리 API 문서 */
public final class InboundReceiptDocs {

  private InboundReceiptDocs() {}

  /** GET /api/v1/inbound-receipts - 입고 목록 조회 */
  public static class GetInboundReceipts implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리** - 입고 목록 테이블

          ## 기능
          검색 조건에 맞는 입고 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `keyword` | string | X | 입고번호/발주번호 검색 |
          | `purchaseOrderId` | long | X | 발주서 ID로 필터링 |
          | `status` | string | X | 입고 상태 (PENDING, INSPECTING, COMPLETED) |
          | `receivedDateFrom` | date | X | 입고일 시작일 |
          | `receivedDateTo` | date | X | 입고일 종료일 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "receiptNumber": "IR-2024-0001",
                "purchaseOrderId": 1,
                "purchaseOrderNumber": "PO-2024-0001",
                "supplierId": 1,
                "supplierName": "삼성전자",
                "status": "PENDING",
                "receivedDate": "2024-01-20",
                "totalQuantity": 100,
                "inspectedQuantity": 0,
                "itemCount": 5,
                "createdAt": "2024-01-20T09:00:00"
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
          - `receivedDate` DESC (최신 입고일 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inbound-receipts/{id} - 입고 상세 조회 */
  public static class GetInboundReceipt implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 상세**

          ## 기능
          특정 입고의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 입고 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "receiptNumber": "IR-2024-0001",
              "purchaseOrderId": 1,
              "purchaseOrderNumber": "PO-2024-0001",
              "supplierId": 1,
              "supplierName": "삼성전자",
              "status": "PENDING",
              "receivedDate": "2024-01-20",
              "totalQuantity": 100,
              "inspectedQuantity": 0,
              "passedQuantity": 0,
              "failedQuantity": 0,
              "itemCount": 5,
              "remarks": null,
              "inspectedBy": null,
              "inspectedAt": null,
              "completedBy": null,
              "completedAt": null,
              "createdBy": 1,
              "createdByName": "홍길동",
              "createdAt": "2024-01-20T09:00:00",
              "updatedAt": "2024-01-20T09:00:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("입고", "INBOUND_RECEIPT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/inbound-receipts - 입고 생성 */
  public static class CreateInboundReceipt implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 신규 등록**

          ## 기능
          새로운 입고를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `purchaseOrderId` | long | O | 발주서 ID |
          | `receivedDate` | date | O | 입고일 |
          | `remarks` | string | X | 비고 |
          | `items` | array | O | 입고 품목 목록 |
          | `items[].purchaseOrderItemId` | long | O | 발주 품목 ID |
          | `items[].quantity` | int | O | 입고 수량 |

          ## 요청 예시
          ```json
          {
            "purchaseOrderId": 1,
            "receivedDate": "2024-01-20",
            "remarks": "1차 입고",
            "items": [
              {
                "purchaseOrderItemId": 1,
                "quantity": 50
              },
              {
                "purchaseOrderItemId": 2,
                "quantity": 30
              }
            ]
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "receiptNumber": "IR-2024-0001",
              "purchaseOrderId": 1,
              "purchaseOrderNumber": "PO-2024-0001",
              "status": "PENDING",
              "receivedDate": "2024-01-20",
              "totalQuantity": 80,
              "itemCount": 2,
              "createdAt": "2024-01-20T09:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 입고번호는 자동 생성됨 (IR-YYYY-NNNN)
          - 생성 시 상태는 PENDING
          - APPROVED 상태의 발주서에만 입고 가능
          - 분할 입고 지원 (발주 수량보다 적은 수량 입고 가능)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/inbound-receipts/{id} - 입고 수정 */
  public static class UpdateInboundReceipt implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 수정**

          ## 기능
          기존 입고의 정보를 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 입고 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `receivedDate` | date | X | 입고일 |
          | `remarks` | string | X | 비고 |

          ## 비즈니스 규칙
          - PENDING 상태에서만 수정 가능
          - 발주서 변경 불가
          - 품목 수정은 별도 API 사용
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

  /** DELETE /api/v1/inbound-receipts/{id} - 입고 삭제 */
  public static class DeleteInboundReceipt implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 삭제**

          ## 기능
          입고를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 입고 ID |

          ## 비즈니스 규칙
          - PENDING 상태에서만 삭제 가능
          - Soft Delete로 처리됨 (실제 삭제 아님)
          - 삭제된 입고는 목록에서 조회되지 않음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("입고", "INBOUND_RECEIPT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/inbound-receipts/{id}/inspect - 입고 검수 (LOT 생성) */
  public static class InspectInboundReceipt implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 검수 (LOT 생성)";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 검수**

          ## 기능
          입고된 품목을 검수하고 LOT을 생성합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 입고 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `inspectionNote` | string | X | 검수 메모 |
          | `items` | array | O | 품목별 검수 결과 |
          | `items[].itemId` | long | O | 입고 품목 ID |
          | `items[].passedQuantity` | int | O | 합격 수량 |
          | `items[].failedQuantity` | int | O | 불합격 수량 |
          | `items[].lotNumber` | string | X | LOT 번호 (미입력시 자동 생성) |
          | `items[].expiryDate` | date | X | 유통기한 |
          | `items[].failureReason` | string | X | 불합격 사유 |

          ## 요청 예시
          ```json
          {
            "inspectionNote": "전수 검사 완료",
            "items": [
              {
                "itemId": 1,
                "passedQuantity": 48,
                "failedQuantity": 2,
                "lotNumber": "LOT-2024-0001",
                "expiryDate": "2025-01-20",
                "failureReason": "외관 불량"
              }
            ]
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "receiptNumber": "IR-2024-0001",
              "status": "INSPECTING",
              "totalQuantity": 50,
              "inspectedQuantity": 50,
              "passedQuantity": 48,
              "failedQuantity": 2,
              "inspectedBy": 1,
              "inspectedByName": "검수담당자",
              "inspectedAt": "2024-01-20T14:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 또는 INSPECTING 상태에서 검수 가능
          - 부분 검수 지원 (일부 품목만 검수 가능)
          - 검수 시 LOT 자동 생성 (합격 수량에 대해)
          - 불합격 수량은 별도 처리 필요 (반품/폐기)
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

  /** POST /api/v1/inbound-receipts/{id}/complete - 입고 확정 (재고 반영) */
  public static class CompleteInboundReceipt implements ApiDocsProvider {

    @Override
    public String summary() {
      return "입고 확정 (재고 반영)";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 입고 관리 > 확정**

          ## 기능
          검수 완료된 입고를 확정하고 재고에 반영합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 입고 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `warehouseId` | long | O | 입고 창고 ID |
          | `locationId` | long | X | 입고 위치 ID |
          | `completionNote` | string | X | 확정 메모 |

          ## 요청 예시
          ```json
          {
            "warehouseId": 1,
            "locationId": 10,
            "completionNote": "A-1-1 위치에 적재 완료"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "receiptNumber": "IR-2024-0001",
              "status": "COMPLETED",
              "passedQuantity": 48,
              "completedBy": 1,
              "completedByName": "창고담당자",
              "completedAt": "2024-01-20T15:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - INSPECTING 상태에서만 확정 가능
          - 모든 품목이 검수 완료되어야 확정 가능
          - 확정 시 합격 수량만큼 재고 증가
          - 발주서의 모든 입고가 완료되면 발주서 상태 COMPLETED로 변경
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

  /** GET /api/v1/inbound-receipts/pending-inspection - 검수 대기 입고 목록 조회 */
  public static class GetPendingInspection implements ApiDocsProvider {

    @Override
    public String summary() {
      return "검수 대기 입고 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **입고 > 검수 대기** - 검수 대기 목록

          ## 기능
          검수가 필요한 입고 목록을 조회합니다.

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
                "id": 1,
                "receiptNumber": "IR-2024-0001",
                "purchaseOrderNumber": "PO-2024-0001",
                "supplierName": "삼성전자",
                "status": "PENDING",
                "receivedDate": "2024-01-20",
                "totalQuantity": 100,
                "inspectedQuantity": 0,
                "itemCount": 5,
                "waitingDays": 1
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
          - `receivedDate` ASC (오래된 입고 우선)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
