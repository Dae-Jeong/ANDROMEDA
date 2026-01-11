package me.daejeong.andromeda.api.docs.product;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 제품 관리 API 문서 */
public final class ProductDocs {

  private ProductDocs() {}

  /** GET /api/v1/products - 제품 목록 조회 */
  public static class GetProducts implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 목록** - 제품 목록 테이블

          ## 기능
          검색 조건에 맞는 제품 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `name` | string | X | 제품명 (LIKE 검색) |
          | `code` | string | X | 제품 코드 (LIKE 검색) |
          | `barcode` | string | X | 바코드 (완전 일치) |
          | `categoryId` | long | X | 카테고리 ID |
          | `supplierId` | long | X | 공급사 ID |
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
                "code": "PRD-001",
                "name": "노트북 A",
                "category": {
                  "id": 1,
                  "code": "CAT-001",
                  "name": "전자제품"
                },
                "baseUnitCode": "EA",
                "baseUnitName": "개",
                "description": "고성능 노트북",
                "manufacturer": "삼성전자",
                "origin": "한국",
                "sku": "SKU-001",
                "active": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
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

  /** GET /api/v1/products/{id} - 제품 상세 조회 */
  public static class GetProduct implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세**

          ## 기능
          특정 제품의 상세 정보를 조회합니다. 단위, 바코드 목록 포함.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 제품 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "PRD-001",
              "name": "노트북 A",
              "category": {
                "id": 1,
                "code": "CAT-001",
                "name": "전자제품"
              },
              "baseUnitCode": "EA",
              "baseUnitName": "개",
              "description": "고성능 노트북",
              "manufacturer": "삼성전자",
              "origin": "한국",
              "sku": "SKU-001",
              "units": [
                {
                  "id": 1,
                  "productId": 1,
                  "unitCode": "EA",
                  "unitName": "개",
                  "allowDecimal": false,
                  "conversionRate": 1.0,
                  "isPrimary": true
                },
                {
                  "id": 2,
                  "productId": 1,
                  "unitCode": "BOX",
                  "unitName": "박스",
                  "allowDecimal": false,
                  "conversionRate": 20.0,
                  "isPrimary": false
                }
              ],
              "barcodes": [
                {
                  "id": 1,
                  "productId": 1,
                  "barcode": "8801234567890",
                  "barcodeType": "EAN13",
                  "isPrimary": true,
                  "description": "주 바코드",
                  "active": true
                }
              ],
              "active": true,
              "createdAt": "2024-01-01T00:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T10:30:00",
              "updatedBy": 1
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/products - 제품 생성 */
  public static class CreateProduct implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 등록**

          ## 기능
          새로운 제품을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | O | 제품 코드 (유일값) |
          | `name` | string | O | 제품 이름 (최대 200자) |
          | `categoryId` | long | O | 카테고리 ID |
          | `baseUnitCode` | string | O | 기본 단위 코드 (예: EA, KG) |
          | `description` | string | X | 제품 설명 (최대 1000자) |
          | `manufacturer` | string | X | 제조사 (최대 200자) |
          | `origin` | string | X | 원산지 (최대 100자) |
          | `sku` | string | X | SKU (최대 100자) |

          ## 요청 예시
          ```json
          {
            "code": "PRD-001",
            "name": "노트북 A",
            "categoryId": 1,
            "baseUnitCode": "EA",
            "description": "고성능 노트북",
            "manufacturer": "삼성전자",
            "origin": "한국",
            "sku": "SKU-001"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "PRD-001",
              "name": "노트북 A",
              "category": {
                "id": 1,
                "code": "CAT-001",
                "name": "전자제품"
              },
              "baseUnitCode": "EA",
              "baseUnitName": "개",
              "units": [],
              "barcodes": [],
              "active": true,
              "createdAt": "2024-01-15T14:00:00",
              "createdBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 제품 코드는 시스템 내 유일해야 함
          - 카테고리가 존재해야 함
          - 기본 단위 코드가 유효해야 함
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/products/{id} - 제품 수정 */
  public static class UpdateProduct implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 수정**

          ## 기능
          기존 제품의 정보를 수정합니다. 변경 이력이 생성됩니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 제품 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `name` | string | X | 제품 이름 (최대 200자) |
          | `categoryId` | long | X | 카테고리 ID |
          | `description` | string | X | 제품 설명 (최대 1000자) |
          | `manufacturer` | string | X | 제조사 (최대 200자) |
          | `origin` | string | X | 원산지 (최대 100자) |
          | `sku` | string | X | SKU (최대 100자) |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - 제품 코드는 수정 불가
          - 기본 단위 코드는 수정 불가
          - 수정 시 변경 이력이 자동 생성됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/products/{id} - 제품 삭제 */
  public static class DeleteProduct implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 삭제**

          ## 기능
          제품을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 제품 ID |

          ## 비즈니스 규칙
          - Soft Delete로 처리됨 (실제 삭제 아님)
          - 삭제된 제품은 목록에서 조회되지 않음
          - 재고가 있는 제품은 삭제 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/products/{id}/history - 제품 변경 이력 조회 */
  public static class GetProductHistory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 변경 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 변경 이력**

          ## 기능
          특정 제품의 변경 이력을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 제품 ID |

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
                "productId": 1,
                "productCode": "PRD-001",
                "productName": "노트북 A (구버전)",
                "categoryId": 1,
                "categoryName": "전자제품",
                "description": "이전 설명",
                "manufacturer": "삼성전자",
                "origin": "한국",
                "sku": "SKU-001",
                "validFrom": "2024-01-01T00:00:00",
                "validTo": "2024-01-15T10:30:00",
                "changeReason": "제품명 변경",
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
          - `validFrom` DESC (최신 변경 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/products/search - 제품 검색 */
  public static class SearchProducts implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 검색";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **POS/모바일 > 제품 검색** - 바코드, 이름, 코드 통합 검색

          ## 기능
          바코드, 이름, 코드로 제품을 검색합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `query` | string | O | 검색어 (바코드/이름/코드) |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "code": "PRD-001",
                "name": "노트북 A",
                "category": {
                  "id": 1,
                  "code": "CAT-001",
                  "name": "전자제품"
                },
                "baseUnitCode": "EA",
                "baseUnitName": "개",
                "active": true
              }
            ],
            "pagination": {
              "nextCursor": null,
              "hasMore": false,
              "limit": 20
            }
          }
          ```

          ## 검색 우선순위
          1. 바코드 완전 일치
          2. 제품 코드 LIKE 검색
          3. 제품명 LIKE 검색
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/products/{id}/inventory-summary - 제품별 재고 요약 조회 */
  public static class GetInventorySummary implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품별 재고 요약 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 재고 현황**

          ## 기능
          특정 제품의 전체 창고/로케이션에 걸친 재고 현황을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 제품 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "productId": 1,
              "productCode": "PRD-001",
              "productName": "노트북 A",
              "baseUnitCode": "EA",
              "totalQuantity": 100.0,
              "totalReservedQuantity": 20.0,
              "totalAvailableQuantity": 80.0,
              "totalInventoryValue": 50000000.0,
              "lotCount": 5,
              "expiringLotCount": 1,
              "locationDetails": [
                {
                  "warehouseId": 1,
                  "warehouseCode": "WH-001",
                  "warehouseName": "본사 창고",
                  "locationId": 10,
                  "locationCode": "A-01-01",
                  "quantity": 50.0,
                  "reservedQuantity": 10.0,
                  "availableQuantity": 40.0,
                  "lotCount": 3
                }
              ]
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
