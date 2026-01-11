package me.daejeong.andromeda.api.docs.inventory;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 재고 거래 이력 API 문서 */
public final class InventoryTransactionDocs {

  private InventoryTransactionDocs() {}

  /** GET /api/v1/inventory-transactions - 재고 거래 이력 목록 조회 */
  public static class GetTransactions implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 거래 이력 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 거래 이력** - 거래 이력 목록 테이블

          ## 기능
          검색 조건에 맞는 재고 거래 이력을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `transactionType` | string | X | 거래 타입 (INBOUND, OUTBOUND, ADJUST, MOVE, RESERVE, RELEASE) |
          | `productId` | long | X | 제품 ID로 필터링 |
          | `lotId` | long | X | LOT ID로 필터링 |
          | `locationId` | long | X | 로케이션 ID로 필터링 |
          | `referenceType` | string | X | 참조 타입 (PURCHASE_ORDER, SALES_ORDER 등) |
          | `startDate` | date | X | 조회 시작일 |
          | `endDate` | date | X | 조회 종료일 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "transactionType": "INBOUND",
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "lotId": 1,
                "lotNumber": "LOT-2024-001",
                "locationId": 1,
                "locationCode": "A-01-01",
                "toLocationId": null,
                "toLocationCode": null,
                "quantity": 500.00,
                "beforeQuantity": 0.00,
                "afterQuantity": 500.00,
                "unit": "EA",
                "referenceType": "INBOUND_RECEIPT",
                "referenceId": 1,
                "reason": "입고 검수 완료",
                "transactedAt": "2024-01-05T10:00:00",
                "transactedBy": 1,
                "transactedByName": "관리자"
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
          - `transactedAt` DESC (최신 거래 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inventory-transactions/{transactionId} - 거래 상세 조회 */
  public static class GetTransaction implements ApiDocsProvider {

    @Override
    public String summary() {
      return "거래 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 거래 이력 > 상세**

          ## 기능
          특정 거래의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `transactionId` | long | O | 거래 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "transactionType": "INBOUND",
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "lotId": 1,
              "lotNumber": "LOT-2024-001",
              "locationId": 1,
              "locationCode": "A-01-01",
              "toLocationId": null,
              "toLocationCode": null,
              "quantity": 500.00,
              "beforeQuantity": 0.00,
              "afterQuantity": 500.00,
              "unit": "EA",
              "referenceType": "INBOUND_RECEIPT",
              "referenceId": 1,
              "reason": "입고 검수 완료",
              "transactedAt": "2024-01-05T10:00:00",
              "transactedBy": 1,
              "transactedByName": "관리자"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("거래 이력", "TRANSACTION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inventory-transactions/by-reference - 참조 문서별 거래 조회 */
  public static class GetTransactionsByReference implements ApiDocsProvider {

    @Override
    public String summary() {
      return "참조 문서별 거래 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **발주 상세 > 거래 이력 탭**
          **판매 주문 상세 > 거래 이력 탭**
          **입고 접수 상세 > 거래 이력 탭**

          ## 기능
          특정 참조 문서와 연관된 모든 거래 이력을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `referenceType` | string | O | 참조 타입 (PURCHASE_ORDER, SALES_ORDER, INBOUND_RECEIPT 등) |
          | `referenceId` | long | O | 참조 ID |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "transactionType": "INBOUND",
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "lotId": 1,
                "lotNumber": "LOT-2024-001",
                "locationId": 1,
                "locationCode": "A-01-01",
                "toLocationId": null,
                "toLocationCode": null,
                "quantity": 500.00,
                "beforeQuantity": 0.00,
                "afterQuantity": 500.00,
                "unit": "EA",
                "referenceType": "INBOUND_RECEIPT",
                "referenceId": 1,
                "reason": "입고 검수 완료",
                "transactedAt": "2024-01-05T10:00:00",
                "transactedBy": 1,
                "transactedByName": "관리자"
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 참조 타입
          - `PURCHASE_ORDER`: 발주
          - `SALES_ORDER`: 판매 주문
          - `INBOUND_RECEIPT`: 입고 접수
          - `OUTBOUND_ORDER`: 출고 지시
          - `ADJUSTMENT`: 재고 조정
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inventory-transactions/by-product/{productId} - 제품별 거래 이력 조회 */
  public static class GetTransactionsByProduct implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품별 거래 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 상세 > 거래 이력 탭**

          ## 기능
          특정 제품의 모든 거래 이력을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |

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
                "id": 50,
                "transactionType": "OUTBOUND",
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "lotId": 1,
                "lotNumber": "LOT-2024-001",
                "locationId": 1,
                "locationCode": "A-01-01",
                "toLocationId": null,
                "toLocationCode": null,
                "quantity": 100.00,
                "beforeQuantity": 500.00,
                "afterQuantity": 400.00,
                "unit": "EA",
                "referenceType": "SALES_ORDER",
                "referenceId": 10,
                "reason": "출고 완료",
                "transactedAt": "2024-01-10T14:00:00",
                "transactedBy": 2,
                "transactedByName": "창고담당자"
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
          - `transactedAt` DESC (최신 거래 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inventory-transactions/by-lot/{lotId} - LOT별 거래 이력 조회 */
  public static class GetTransactionsByLot implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT별 거래 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **LOT 상세 > 거래 이력 탭**

          ## 기능
          특정 LOT의 모든 거래 이력을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `lotId` | long | O | LOT ID |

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
                "transactionType": "INBOUND",
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "lotId": 1,
                "lotNumber": "LOT-2024-001",
                "locationId": 1,
                "locationCode": "A-01-01",
                "toLocationId": null,
                "toLocationCode": null,
                "quantity": 500.00,
                "beforeQuantity": 0.00,
                "afterQuantity": 500.00,
                "unit": "EA",
                "referenceType": "INBOUND_RECEIPT",
                "referenceId": 1,
                "reason": "입고 검수 완료",
                "transactedAt": "2024-01-05T10:00:00",
                "transactedBy": 1,
                "transactedByName": "관리자"
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 용도
          - LOT 추적
          - 품질 이슈 발생 시 이력 확인
          - 리콜 대상 파악
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("LOT", "LOT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/inventory-transactions/by-location/{locationId} - 로케이션별 거래 이력 조회 */
  public static class GetTransactionsByLocation implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로케이션별 거래 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **로케이션 상세 > 거래 이력 탭**

          ## 기능
          특정 로케이션의 모든 거래 이력을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `locationId` | long | O | 로케이션 ID |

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
                "id": 75,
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
                "quantity": 50.00,
                "beforeQuantity": 400.00,
                "afterQuantity": 350.00,
                "unit": "EA",
                "referenceType": null,
                "referenceId": null,
                "reason": "피킹 구역으로 이동",
                "transactedAt": "2024-01-12T09:00:00",
                "transactedBy": 3,
                "transactedByName": "피킹담당자"
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 용도
          - 로케이션 활동 현황 파악
          - 재고 실사 검증
          - 로케이션별 처리량 분석
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("로케이션", "LOCATION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
