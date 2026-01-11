package me.daejeong.andromeda.api.docs.product;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 제품 단위 변환 API 문서 */
public final class ProductUnitDocs {

  private ProductUnitDocs() {}

  /** GET /api/v1/products/{productId}/units - 제품별 사용 가능 단위 조회 */
  public static class GetProductUnits implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품별 사용 가능 단위 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 단위 탭**

          ## 기능
          특정 제품에서 사용 가능한 단위 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "productId": 1,
                "unitCode": "EA",
                "unitName": "개",
                "allowDecimal": false,
                "conversionRate": 1.0,
                "isPrimary": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
                "updatedBy": 1
              },
              {
                "id": 2,
                "productId": 1,
                "unitCode": "BOX",
                "unitName": "박스",
                "allowDecimal": false,
                "conversionRate": 20.0,
                "isPrimary": false,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
                "updatedBy": 1
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - `conversionRate`: 해당 단위 1개 = 기본 단위 N개
          - 예: 1 BOX = 20 EA이면 BOX의 conversionRate는 20.0
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/products/{productId}/units - 제품 단위 추가 */
  public static class AddProductUnit implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 단위 추가";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 단위 탭 > 단위 추가**

          ## 기능
          제품에 사용 가능한 단위를 추가합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `unitCode` | string | O | 단위 코드 (최대 10자) |
          | `conversionRate` | decimal | O | 변환 비율 (0보다 커야 함) |
          | `isPrimary` | boolean | X | 주 단위 여부 (기본값: false) |

          ## 요청 예시
          ```json
          {
            "unitCode": "BOX",
            "conversionRate": 20.0,
            "isPrimary": false
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "productId": 1,
              "unitCode": "BOX",
              "unitName": "박스",
              "allowDecimal": false,
              "conversionRate": 20.0,
              "isPrimary": false,
              "createdAt": "2024-01-15T14:00:00",
              "createdBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 단위 코드가 시스템에 등록되어 있어야 함
          - 동일 제품에 같은 단위 중복 추가 불가
          - isPrimary가 true이면 기존 주 단위는 해제됨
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

  /** PATCH /api/v1/products/{productId}/units/{unitCode} - 단위 변환 비율 수정 */
  public static class UpdateProductUnit implements ApiDocsProvider {

    @Override
    public String summary() {
      return "단위 변환 비율 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 단위 탭 > 단위 수정**

          ## 기능
          제품의 단위 변환 비율을 수정합니다. 변경 이력이 생성됩니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |
          | `unitCode` | string | O | 단위 코드 |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `conversionRate` | decimal | X | 변환 비율 (0보다 커야 함) |
          | `isPrimary` | boolean | X | 주 단위 여부 |
          | `changeReason` | string | X | 변경 사유 |

          ## 요청 예시
          ```json
          {
            "conversionRate": 24.0,
            "changeReason": "포장 규격 변경"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "productId": 1,
              "unitCode": "BOX",
              "unitName": "박스",
              "allowDecimal": false,
              "conversionRate": 24.0,
              "isPrimary": false,
              "updatedAt": "2024-01-15T15:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 변환 비율 수정 시 변경 이력 생성
          - 재고 수량에는 영향 없음 (이력 조회용)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("제품 단위", "PRODUCT_UNIT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/products/{productId}/units/{unitCode} - 제품 단위 삭제 */
  public static class DeleteProductUnit implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품 단위 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 단위 탭 > 단위 삭제**

          ## 기능
          제품에서 사용 가능한 단위를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |
          | `unitCode` | string | O | 단위 코드 |

          ## 비즈니스 규칙
          - 기본 단위는 삭제 불가
          - 재고 기록에서 사용 중인 단위는 삭제 불가
          - 주 단위 삭제 시 다른 단위가 자동으로 주 단위로 설정됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("제품 단위", "PRODUCT_UNIT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/products/{productId}/units/history - 단위 변환 이력 조회 */
  public static class GetUnitHistory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "단위 변환 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 단위 탭 > 변환 이력**

          ## 기능
          제품의 단위 변환 비율 변경 이력을 조회합니다.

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
                "id": 1,
                "productId": 1,
                "productCode": "PRD-001",
                "productName": "노트북 A",
                "unitCode": "BOX",
                "unitName": "박스",
                "conversionRate": 20.0,
                "validFrom": "2024-01-01T00:00:00",
                "validTo": "2024-01-15T10:30:00",
                "changeReason": "초기 설정",
                "changedBy": 1,
                "changedByName": "관리자"
              },
              {
                "id": 2,
                "productId": 1,
                "productCode": "PRD-001",
                "productName": "노트북 A",
                "unitCode": "BOX",
                "unitName": "박스",
                "conversionRate": 24.0,
                "validFrom": "2024-01-15T10:30:00",
                "validTo": null,
                "changeReason": "포장 규격 변경",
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
}
