package me.daejeong.andromeda.api.docs.inventory;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 창고 관리 API 문서 */
public final class WarehouseDocs {

  private WarehouseDocs() {}

  /** GET /api/v1/warehouses - 창고 목록 조회 */
  public static class GetWarehouses implements ApiDocsProvider {

    @Override
    public String summary() {
      return "창고 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 창고 관리** - 창고 목록 테이블

          ## 기능
          검색 조건에 맞는 창고 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `keyword` | string | X | 창고명/코드 검색 |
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
                "code": "WH-001",
                "name": "본사 창고",
                "address": "서울시 강남구 테헤란로 123",
                "description": "본사 물류센터",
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
          - `createdAt` DESC (최신 생성 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/warehouses/{id} - 창고 상세 조회 */
  public static class GetWarehouse implements ApiDocsProvider {

    @Override
    public String summary() {
      return "창고 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 창고 관리 > 상세**

          ## 기능
          특정 창고의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 창고 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "WH-001",
              "name": "본사 창고",
              "address": "서울시 강남구 테헤란로 123",
              "description": "본사 물류센터 - 주요 제품 보관",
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
          .addApiResponse("404", notFoundResponse("창고", "WAREHOUSE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/warehouses - 창고 생성 */
  public static class CreateWarehouse implements ApiDocsProvider {

    @Override
    public String summary() {
      return "창고 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 창고 관리 > 신규 등록**

          ## 기능
          새로운 창고를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | O | 창고 코드 (유일값, 최대 50자) |
          | `name` | string | O | 창고 이름 (최대 100자) |
          | `address` | string | X | 창고 주소 (최대 500자) |
          | `description` | string | X | 창고 설명 (최대 1000자) |

          ## 요청 예시
          ```json
          {
            "code": "WH-002",
            "name": "분당 물류센터",
            "address": "경기도 성남시 분당구 판교로 456",
            "description": "분당 지역 배송 거점"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "code": "WH-002",
              "name": "분당 물류센터",
              "address": "경기도 성남시 분당구 판교로 456",
              "description": "분당 지역 배송 거점",
              "active": true,
              "createdAt": "2024-01-15T10:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T10:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - code는 시스템 내 유일해야 함
          - 생성 시 active는 자동으로 true
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/warehouses/{id} - 창고 수정 */
  public static class UpdateWarehouse implements ApiDocsProvider {

    @Override
    public String summary() {
      return "창고 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 창고 관리 > 수정**

          ## 기능
          기존 창고의 정보를 부분 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 창고 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | X | 창고 코드 |
          | `name` | string | X | 창고 이름 |
          | `address` | string | X | 창고 주소 |
          | `description` | string | X | 창고 설명 |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - 수정된 필드만 전송 (부분 수정 지원)
          - 비활성화 시 해당 창고의 로케이션도 비활성화됨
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

  /** DELETE /api/v1/warehouses/{id} - 창고 삭제 */
  public static class DeleteWarehouse implements ApiDocsProvider {

    @Override
    public String summary() {
      return "창고 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 창고 관리 > 삭제**

          ## 기능
          창고를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 창고 ID |

          ## 비즈니스 규칙
          - 재고가 있는 창고는 삭제 불가
          - Soft Delete로 처리됨
          - 삭제된 창고의 로케이션도 함께 비활성화
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("창고", "WAREHOUSE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/warehouses/{id}/locations - 창고별 로케이션 목록 */
  public static class GetWarehouseLocations implements ApiDocsProvider {

    @Override
    public String summary() {
      return "창고별 로케이션 목록";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 창고 관리 > 상세 > 로케이션 탭**

          ## 기능
          특정 창고에 속한 로케이션 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 창고 ID |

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
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("창고", "WAREHOUSE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
