package me.daejeong.andromeda.api.docs.purchase;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 발주 제안 관리 API 문서 */
public final class PurchaseSuggestionDocs {

  private PurchaseSuggestionDocs() {}

  /** GET /api/v1/purchase-suggestions - 발주 제안 목록 조회 */
  public static class GetPurchaseSuggestions implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주 제안 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 제안** - 발주 제안 목록 테이블

          ## 기능
          시스템이 생성한 발주 제안 목록을 조회합니다.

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
                "productId": 101,
                "productCode": "PRD-001",
                "productName": "노트북",
                "supplierId": 1,
                "supplierName": "삼성전자",
                "currentStock": 10,
                "safetyStock": 50,
                "suggestedQuantity": 100,
                "status": "PENDING",
                "reason": "안전재고 미달",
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
          - `createdAt` DESC (최신 생성 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/purchase-suggestions/{id} - 발주 제안 상세 조회 */
  public static class GetPurchaseSuggestion implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주 제안 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 제안 > 상세**

          ## 기능
          특정 발주 제안의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주 제안 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 101,
              "productCode": "PRD-001",
              "productName": "노트북",
              "supplierId": 1,
              "supplierName": "삼성전자",
              "currentStock": 10,
              "safetyStock": 50,
              "reorderPoint": 30,
              "suggestedQuantity": 100,
              "unitPrice": 1500000,
              "estimatedAmount": 150000000,
              "status": "PENDING",
              "reason": "안전재고 미달",
              "purchaseOrderId": null,
              "rejectionReason": null,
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
          .addApiResponse("404", notFoundResponse("발주 제안", "PURCHASE_SUGGESTION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/purchase-suggestions/generate - 발주 제안 수동 생성 */
  public static class GeneratePurchaseSuggestions implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주 제안 수동 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 제안 > 수동 생성**

          ## 기능
          재고 상태를 분석하여 발주 제안을 수동으로 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `categoryId` | long | X | 카테고리 ID (특정 카테고리만 분석) |
          | `supplierId` | long | X | 공급업체 ID (특정 공급업체만 분석) |
          | `includeZeroStock` | boolean | X | 재고 0인 상품 포함 (기본값: true) |

          ## 요청 예시
          ```json
          {
            "categoryId": 1,
            "supplierId": null,
            "includeZeroStock": true
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "productId": 101,
                "productCode": "PRD-001",
                "productName": "노트북",
                "suggestedQuantity": 100,
                "status": "PENDING",
                "reason": "안전재고 미달"
              },
              {
                "id": 2,
                "productId": 102,
                "productCode": "PRD-002",
                "productName": "마우스",
                "suggestedQuantity": 500,
                "status": "PENDING",
                "reason": "재주문점 도달"
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - 안전재고 미달 또는 재주문점 도달 상품 분석
          - 이미 PENDING 상태인 제안이 있는 상품은 제외
          - 배치 작업으로도 자동 생성됨 (매일 새벽)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/purchase-suggestions/{id}/approve - 발주 제안 승인 */
  public static class ApprovePurchaseSuggestion implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주 제안 승인 (발주서 생성)";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 제안 > 승인**

          ## 기능
          발주 제안을 승인하고 발주서를 생성합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주 제안 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `quantity` | int | X | 실제 발주 수량 (미입력시 제안 수량 사용) |
          | `unitPrice` | decimal | X | 실제 단가 (미입력시 기본 단가 사용) |
          | `expectedDeliveryDate` | date | X | 예상 납품일 |
          | `remarks` | string | X | 비고 |

          ## 요청 예시
          ```json
          {
            "quantity": 100,
            "unitPrice": 1500000,
            "expectedDeliveryDate": "2024-01-20"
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
              "totalAmount": 150000000,
              "itemCount": 1,
              "createdAt": "2024-01-15T10:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태의 제안만 승인 가능
          - 승인 시 발주서 자동 생성 (PENDING 상태)
          - 제안 상태가 APPROVED로 변경
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("발주 제안", "PURCHASE_SUGGESTION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/purchase-suggestions/{id}/reject - 발주 제안 반려 */
  public static class RejectPurchaseSuggestion implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주 제안 반려";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 제안 > 반려**

          ## 기능
          발주 제안을 반려합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 발주 제안 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `rejectionReason` | string | O | 반려 사유 |

          ## 요청 예시
          ```json
          {
            "rejectionReason": "재고 확인 결과 충분함"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 101,
              "productCode": "PRD-001",
              "productName": "노트북",
              "status": "REJECTED",
              "rejectionReason": "재고 확인 결과 충분함",
              "updatedAt": "2024-01-15T10:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태의 제안만 반려 가능
          - 반려 사유는 필수 입력
          - 반려된 제안은 다음 분석 시 다시 생성될 수 있음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("발주 제안", "PURCHASE_SUGGESTION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/purchase-suggestions/bulk-approve - 발주 제안 일괄 승인 */
  public static class BulkApprovePurchaseSuggestions implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주 제안 일괄 승인";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **구매 > 발주 제안 > 일괄 승인**

          ## 기능
          여러 발주 제안을 일괄 승인하고 발주서를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `suggestionIds` | array[long] | O | 발주 제안 ID 목록 |
          | `groupBySupplierId` | boolean | X | 공급업체별 그룹화 여부 (기본값: true) |
          | `expectedDeliveryDate` | date | X | 공통 예상 납품일 |

          ## 요청 예시
          ```json
          {
            "suggestionIds": [1, 2, 3],
            "groupBySupplierId": true,
            "expectedDeliveryDate": "2024-01-20"
          }
          ```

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
                "itemCount": 2,
                "totalAmount": 160000000
              },
              {
                "id": 2,
                "orderNumber": "PO-2024-0002",
                "supplierId": 2,
                "supplierName": "LG전자",
                "status": "PENDING",
                "itemCount": 1,
                "totalAmount": 50000000
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태의 제안만 일괄 승인 가능
          - groupBySupplierId=true: 동일 공급업체 제안을 하나의 발주서로 통합
          - groupBySupplierId=false: 제안별로 개별 발주서 생성
          - 일부 제안이 실패해도 나머지는 처리됨 (부분 성공)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
