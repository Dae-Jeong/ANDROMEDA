package me.daejeong.andromeda.api.docs.purchase;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 발주서 관리 API 문서 */
public final class PurchaseOrderDocs {

  private PurchaseOrderDocs() {}

  /** GET /api/v1/purchase-orders - 발주서 목록 조회 */
  public static class GetPurchaseOrders implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리** - 발주서 목록 테이블

          ## 기능
          검색 조건에 맞는 발주서 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `keyword` | string | X | 발주번호/공급업체명 검색 |
          | `supplierId` | long | X | 공급업체 ID로 필터링 |
          | `status` | string | X | 발주 상태 (PENDING, APPROVED, REJECTED, CANCELLED, COMPLETED) |
          | `orderDateFrom` | date | X | 발주일 시작일 |
          | `orderDateTo` | date | X | 발주일 종료일 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "orderNumber": "PO-2024-0001",
                "supplierId": 1,
                "supplierName": "삼성전자",
                "status": "PENDING",
                "orderDate": "2024-01-15",
                "expectedDeliveryDate": "2024-01-20",
                "totalAmount": 1500000,
                "itemCount": 5,
                "createdAt": "2024-01-15T09:00:00"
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
          - `orderDate` DESC (최신 발주일 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/purchase-orders/{id} - 발주서 상세 조회 */
  public static class GetPurchaseOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 상세**

          ## 기능
          특정 발주서의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주서 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "orderNumber": "PO-2024-0001",
              "supplierId": 1,
              "supplierName": "삼성전자",
              "status": "PENDING",
              "orderDate": "2024-01-15",
              "expectedDeliveryDate": "2024-01-20",
              "totalAmount": 1500000,
              "itemCount": 5,
              "remarks": "긴급 발주",
              "approvedBy": null,
              "approvedAt": null,
              "rejectionReason": null,
              "createdBy": 1,
              "createdByName": "홍길동",
              "createdAt": "2024-01-15T09:00:00",
              "updatedAt": "2024-01-15T09:00:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("발주서", "PURCHASE_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/purchase-orders - 발주서 생성 */
  public static class CreatePurchaseOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 신규 등록**

          ## 기능
          새로운 발주서를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `supplierId` | long | O | 공급업체 ID |
          | `orderDate` | date | O | 발주일 |
          | `expectedDeliveryDate` | date | X | 예상 납품일 |
          | `remarks` | string | X | 비고 |
          | `items` | array | O | 발주 품목 목록 |
          | `items[].productId` | long | O | 상품 ID |
          | `items[].quantity` | int | O | 수량 |
          | `items[].unitPrice` | decimal | O | 단가 |

          ## 요청 예시
          ```json
          {
            "supplierId": 1,
            "orderDate": "2024-01-15",
            "expectedDeliveryDate": "2024-01-20",
            "remarks": "긴급 발주",
            "items": [
              {
                "productId": 101,
                "quantity": 100,
                "unitPrice": 15000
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
              "orderNumber": "PO-2024-0001",
              "supplierId": 1,
              "supplierName": "삼성전자",
              "status": "PENDING",
              "orderDate": "2024-01-15",
              "expectedDeliveryDate": "2024-01-20",
              "totalAmount": 1500000,
              "itemCount": 1,
              "createdAt": "2024-01-15T09:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 발주번호는 자동 생성됨 (PO-YYYY-NNNN)
          - 생성 시 상태는 PENDING
          - 최소 1개 이상의 품목이 포함되어야 함
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/purchase-orders/{id} - 발주서 수정 */
  public static class UpdatePurchaseOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 수정**

          ## 기능
          기존 발주서의 정보를 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주서 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `expectedDeliveryDate` | date | X | 예상 납품일 |
          | `remarks` | string | X | 비고 |

          ## 비즈니스 규칙
          - PENDING 상태에서만 수정 가능
          - 공급업체, 발주일은 수정 불가
          - 품목 수정은 별도 API 사용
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

  /** DELETE /api/v1/purchase-orders/{id} - 발주서 삭제 */
  public static class DeletePurchaseOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 삭제**

          ## 기능
          발주서를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주서 ID |

          ## 비즈니스 규칙
          - PENDING 상태에서만 삭제 가능
          - Soft Delete로 처리됨 (실제 삭제 아님)
          - 삭제된 발주서는 목록에서 조회되지 않음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("발주서", "PURCHASE_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/purchase-orders/{id}/approve - 발주서 승인 */
  public static class ApprovePurchaseOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 승인";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 승인**

          ## 기능
          발주서를 승인합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주서 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `approvalNote` | string | X | 승인 메모 |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "orderNumber": "PO-2024-0001",
              "status": "APPROVED",
              "approvedBy": 1,
              "approvedByName": "관리자",
              "approvedAt": "2024-01-15T10:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 승인 가능
          - 승인 시 상태가 APPROVED로 변경
          - 승인자 정보 및 승인 일시 기록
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

  /** POST /api/v1/purchase-orders/{id}/reject - 발주서 반려 */
  public static class RejectPurchaseOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 반려";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 반려**

          ## 기능
          발주서를 반려합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주서 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `rejectionReason` | string | O | 반려 사유 |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "orderNumber": "PO-2024-0001",
              "status": "REJECTED",
              "rejectionReason": "예산 초과",
              "rejectedBy": 1,
              "rejectedAt": "2024-01-15T10:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 반려 가능
          - 반려 사유는 필수 입력
          - 반려 시 상태가 REJECTED로 변경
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

  /** POST /api/v1/purchase-orders/{id}/cancel - 발주서 취소 */
  public static class CancelPurchaseOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서 취소";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 취소**

          ## 기능
          승인된 발주서를 취소합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주서 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `cancellationReason` | string | O | 취소 사유 |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "orderNumber": "PO-2024-0001",
              "status": "CANCELLED",
              "cancellationReason": "공급업체 사정",
              "cancelledBy": 1,
              "cancelledAt": "2024-01-15T10:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - APPROVED 상태에서만 취소 가능
          - 이미 입고가 시작된 발주서는 취소 불가
          - 취소 사유는 필수 입력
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

  /** GET /api/v1/purchase-orders/{id}/inbound-receipts - 발주서별 입고 목록 조회 */
  public static class GetInboundReceipts implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주서별 입고 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 관리 > 상세 > 입고 내역**

          ## 기능
          특정 발주서와 연관된 입고 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주서 ID |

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
                "status": "COMPLETED",
                "receivedDate": "2024-01-20",
                "totalQuantity": 100,
                "itemCount": 5,
                "createdAt": "2024-01-20T09:00:00"
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": false,
              "limit": 20
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("발주서", "PURCHASE_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
