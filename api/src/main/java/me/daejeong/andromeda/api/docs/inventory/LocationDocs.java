package me.daejeong.andromeda.api.docs.inventory;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 로케이션 관리 API 문서 */
public final class LocationDocs {

  private LocationDocs() {}

  /** GET /api/v1/locations - 로케이션 목록 조회 */
  public static class GetLocations implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로케이션 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 로케이션 관리** - 로케이션 목록 테이블

          ## 기능
          검색 조건에 맞는 로케이션 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `warehouseId` | long | X | 창고 ID로 필터링 |
          | `keyword` | string | X | 로케이션명/코드 검색 |
          | `locationType` | string | X | 로케이션 타입 (STORAGE, PICKING, RECEIVING, SHIPPING) |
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
                "warehouseId": 1,
                "warehouseName": "본사 창고",
                "code": "A-01-01",
                "name": "A구역 1열 1층",
                "zone": "A",
                "aisle": "01",
                "rack": "01",
                "level": "1",
                "locationType": "STORAGE",
                "description": null,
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
          - `code` ASC (코드 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/locations/{id} - 로케이션 상세 조회 */
  public static class GetLocation implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로케이션 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 로케이션 관리 > 상세**

          ## 기능
          특정 로케이션의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 로케이션 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "warehouseId": 1,
              "warehouseName": "본사 창고",
              "code": "A-01-01",
              "name": "A구역 1열 1층",
              "zone": "A",
              "aisle": "01",
              "rack": "01",
              "level": "1",
              "locationType": "STORAGE",
              "description": "일반 보관 구역",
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
          .addApiResponse("404", notFoundResponse("로케이션", "LOCATION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/locations - 로케이션 생성 */
  public static class CreateLocation implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로케이션 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 로케이션 관리 > 신규 등록**

          ## 기능
          새로운 로케이션을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `warehouseId` | long | O | 창고 ID |
          | `code` | string | O | 로케이션 코드 (예: A-01-01, 최대 50자) |
          | `name` | string | X | 로케이션 이름 (최대 100자) |
          | `zone` | string | X | Zone (영역, 최대 20자) |
          | `aisle` | string | X | Aisle (통로, 최대 20자) |
          | `rack` | string | X | Rack (선반, 최대 20자) |
          | `level` | string | X | Level (층, 최대 20자) |
          | `locationType` | string | X | 로케이션 타입 (STORAGE, PICKING, RECEIVING, SHIPPING) |
          | `description` | string | X | 설명 (최대 500자) |

          ## 요청 예시
          ```json
          {
            "warehouseId": 1,
            "code": "A-02-01",
            "name": "A구역 2열 1층",
            "zone": "A",
            "aisle": "02",
            "rack": "01",
            "level": "1",
            "locationType": "STORAGE",
            "description": "일반 보관 구역"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 10,
              "warehouseId": 1,
              "warehouseName": "본사 창고",
              "code": "A-02-01",
              "name": "A구역 2열 1층",
              "zone": "A",
              "aisle": "02",
              "rack": "01",
              "level": "1",
              "locationType": "STORAGE",
              "description": "일반 보관 구역",
              "active": true,
              "createdAt": "2024-01-15T10:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T10:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - code는 창고 내에서 유일해야 함
          - 생성 시 active는 자동으로 true
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("창고", "WAREHOUSE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/locations/{id} - 로케이션 수정 */
  public static class UpdateLocation implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로케이션 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 로케이션 관리 > 수정**

          ## 기능
          기존 로케이션의 정보를 부분 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 로케이션 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | X | 로케이션 코드 |
          | `name` | string | X | 로케이션 이름 |
          | `zone` | string | X | Zone |
          | `aisle` | string | X | Aisle |
          | `rack` | string | X | Rack |
          | `level` | string | X | Level |
          | `locationType` | string | X | 로케이션 타입 |
          | `description` | string | X | 설명 |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - warehouseId는 수정 불가
          - 수정된 필드만 전송 (부분 수정 지원)
          - 비활성화 시 재고가 있으면 경고
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("로케이션", "LOCATION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/locations/{id} - 로케이션 삭제 */
  public static class DeleteLocation implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로케이션 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 로케이션 관리 > 삭제**

          ## 기능
          로케이션을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 로케이션 ID |

          ## 비즈니스 규칙
          - 재고가 있는 로케이션은 삭제 불가
          - Soft Delete로 처리됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("로케이션", "LOCATION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/locations/{id}/inventory - 로케이션별 재고 조회 */
  public static class GetLocationInventory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로케이션별 재고 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 로케이션 관리 > 상세 > 재고 현황 탭**

          ## 기능
          특정 로케이션에 있는 재고를 조회합니다.
          FIFO 정렬(제조일 기준)으로 반환됩니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 로케이션 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "locationId": 1,
              "locationCode": "A-01-01",
              "locationName": "A구역 1열 1층",
              "warehouseId": 1,
              "warehouseCode": "WH-001",
              "warehouseName": "본사 창고",
              "totalQuantity": 1500.00,
              "totalReservedQuantity": 200.00,
              "totalAvailableQuantity": 1300.00,
              "inventories": [
                {
                  "inventoryId": 1,
                  "productId": 101,
                  "productCode": "PROD-001",
                  "productName": "제품A",
                  "baseUnitCode": "EA",
                  "lotId": 1,
                  "lotNumber": "LOT-2024-001",
                  "manufactureDate": "2024-01-01",
                  "expirationDate": "2025-01-01",
                  "daysUntilExpiration": 351,
                  "quantity": 500.00,
                  "reservedQuantity": 100.00,
                  "availableQuantity": 400.00
                }
              ]
            }
          }
          ```

          ## 용도
          - 피킹 작업 시 FIFO 순서 확인
          - 재고 실사 수행
          - 로케이션 재고 현황 파악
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
