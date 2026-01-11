package me.daejeong.andromeda.api.docs.inventory;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 재고 수준 관리 API 문서 */
public final class StockLevelDocs {

  private StockLevelDocs() {}

  /** GET /api/v1/stock-levels - 재고 수준 목록 조회 */
  public static class GetStockLevels implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 수준 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 수준 설정** - 재고 수준 목록 테이블

          ## 기능
          검색 조건에 맞는 재고 수준 설정 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | X | 제품 ID로 필터링 |
          | `locationId` | long | X | 로케이션 ID로 필터링 |
          | `keyword` | string | X | 제품명/코드 검색 |
          | `active` | boolean | X | 활성 상태 필터링 |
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
                "locationId": 1,
                "locationCode": "A-01-01",
                "minQuantity": 50.00,
                "maxQuantity": 500.00,
                "reorderPoint": 100.00,
                "reorderQuantity": 200.00,
                "replenishmentStrategy": "FIXED",
                "currentQuantity": 300.00,
                "currentAvailableQuantity": 250.00,
                "active": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-01T00:00:00",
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
          - `productCode` ASC (제품 코드 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/stock-levels/{id} - 재고 수준 상세 조회 */
  public static class GetStockLevel implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 수준 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 수준 설정 > 상세**

          ## 기능
          특정 재고 수준 설정의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 재고 수준 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "locationId": 1,
              "locationCode": "A-01-01",
              "minQuantity": 50.00,
              "maxQuantity": 500.00,
              "reorderPoint": 100.00,
              "reorderQuantity": 200.00,
              "replenishmentStrategy": "FIXED",
              "currentQuantity": 300.00,
              "currentAvailableQuantity": 250.00,
              "active": true,
              "createdAt": "2024-01-01T00:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-01T00:00:00",
              "updatedBy": 1
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("재고 수준", "STOCK_LEVEL_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/stock-levels - 재고 수준 생성 */
  public static class CreateStockLevel implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 수준 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 수준 설정 > 신규 등록**

          ## 기능
          로케이션별 제품의 재고 수준을 설정합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `productId` | long | O | 제품 ID |
          | `locationId` | long | O | 로케이션 ID |
          | `minQuantity` | decimal | O | 최소 재고 수준 (0 이상) |
          | `maxQuantity` | decimal | X | 최대 재고 수준 (0 이상) |
          | `reorderPoint` | decimal | O | 발주점 (0 이상) |
          | `reorderQuantity` | decimal | X | 발주 수량 (0 이상) |
          | `replenishmentStrategy` | string | X | 보충 전략 (FIXED, DEMAND_BASED, SAFETY_STOCK) |

          ## 요청 예시
          ```json
          {
            "productId": 102,
            "locationId": 2,
            "minQuantity": 30.00,
            "maxQuantity": 300.00,
            "reorderPoint": 80.00,
            "reorderQuantity": 150.00,
            "replenishmentStrategy": "FIXED"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 10,
              "productId": 102,
              "productCode": "PROD-002",
              "productName": "제품B",
              "locationId": 2,
              "locationCode": "A-01-02",
              "minQuantity": 30.00,
              "maxQuantity": 300.00,
              "reorderPoint": 80.00,
              "reorderQuantity": 150.00,
              "replenishmentStrategy": "FIXED",
              "currentQuantity": 0.00,
              "currentAvailableQuantity": 0.00,
              "active": true,
              "createdAt": "2024-01-15T10:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T10:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 동일 제품-로케이션 조합은 중복 불가
          - minQuantity <= reorderPoint <= maxQuantity 권장
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("제품/로케이션", "NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/stock-levels/{id} - 재고 수준 수정 */
  public static class UpdateStockLevel implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 수준 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 수준 설정 > 수정**

          ## 기능
          기존 재고 수준 설정을 부분 수정합니다.
          변경 이력이 자동으로 생성됩니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 재고 수준 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `minQuantity` | decimal | X | 최소 재고 수준 |
          | `maxQuantity` | decimal | X | 최대 재고 수준 |
          | `reorderPoint` | decimal | X | 발주점 |
          | `reorderQuantity` | decimal | X | 발주 수량 |
          | `replenishmentStrategy` | string | X | 보충 전략 |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - productId, locationId는 수정 불가
          - 수정된 필드만 전송 (부분 수정 지원)
          - 변경 이력이 StockLevelHistory에 자동 저장
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("재고 수준", "STOCK_LEVEL_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/stock-levels/{id} - 재고 수준 삭제 */
  public static class DeleteStockLevel implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 수준 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 수준 설정 > 삭제**

          ## 기능
          재고 수준 설정을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 재고 수준 ID |

          ## 비즈니스 규칙
          - 삭제 시 해당 제품-로케이션의 발주점 알림 중지
          - Soft Delete로 처리됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("재고 수준", "STOCK_LEVEL_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/stock-levels/{id}/history - 재고 수준 변경 이력 조회 */
  public static class GetStockLevelHistory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 수준 변경 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 재고 수준 설정 > 상세 > 변경 이력 탭**

          ## 기능
          특정 재고 수준 설정의 변경 이력을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 재고 수준 ID |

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
                "stockLevelId": 1,
                "changedField": "reorderPoint",
                "previousValue": 80.00,
                "newValue": 100.00,
                "reason": "수요 증가에 따른 발주점 상향",
                "changedAt": "2024-01-10T14:00:00",
                "changedBy": 1,
                "changedByName": "관리자"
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
          - `changedAt` DESC (최근 변경 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("재고 수준", "STOCK_LEVEL_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/stock-levels/reorder-needed - 발주 필요 재고 수준 목록 */
  public static class GetReorderNeededStockLevels implements ApiDocsProvider {

    @Override
    public String summary() {
      return "발주 필요 재고 수준 목록";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 알림 > 발주 필요**
          **대시보드 > 발주 필요 위젯**

          ## 기능
          현재 재고가 발주점 이하인 재고 수준 설정 목록을 조회합니다.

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
                "locationId": 3,
                "locationCode": "A-03-01",
                "minQuantity": 50.00,
                "maxQuantity": 500.00,
                "reorderPoint": 100.00,
                "reorderQuantity": 200.00,
                "replenishmentStrategy": "FIXED",
                "currentQuantity": 80.00,
                "currentAvailableQuantity": 60.00,
                "active": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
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

          ## 용도
          - 자동 발주 제안
          - 재고 보충 알림
          - 구매 담당자 업무 우선순위 결정
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
